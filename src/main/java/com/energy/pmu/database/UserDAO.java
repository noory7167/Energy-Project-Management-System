package com.energy.pmu.database;

import com.energy.pmu.model.User;
import com.energy.pmu.security.UserSession;
import java.sql.*;
import java.util.*;

public class UserDAO {
    private static final String FIELDS = "userid,fullname,username,emailaddress,role";
    public static final List<String> ROLES = List.of("Director", "Manager", "Technical Team",
            "Procurement Team", "Monitoring and Evaluation");

    private static User read(ResultSet r) throws SQLException {
        return new User(r.getInt("userid"), r.getString("fullname"), r.getString("username"),
                r.getString("emailaddress"), r.getString("role"));
    }

    public User authenticate(String username, String password) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement p = c.prepareStatement("SELECT " + FIELDS +
                     ",passwordhash FROM public.app_user WHERE username=?")) {
            p.setString(1, username);
            try (ResultSet r = p.executeQuery()) {
                if (!r.next()) return null;
                String stored = r.getString("passwordhash");
                if (Passwords.matches(password, stored)) return read(r);
                if (stored == null || stored.startsWith("$epms$") || stored.isEmpty() || !stored.equals(password))
                    return null;
                // Migrate existing demo accounts on their first successful login.
                User user = read(r);
                return replace(c,user.getUserId(),stored,Passwords.hash(password)) ? user : null;
            }
        }
    }

    private boolean replace(Connection c,int id,String old,String hash) throws SQLException {
        try (PreparedStatement p = c.prepareStatement("UPDATE public.app_user SET passwordhash=? " +
                "WHERE userid=? AND passwordhash=?")) {
            p.setString(1,hash); p.setInt(2,id); p.setString(3,old);
            return p.executeUpdate()==1;
        }
    }

    private static int actor() {
        User u = UserSession.getCurrentUser();
        if (u == null) throw new SecurityException();
        return u.getUserId();
    }

    public boolean updateProfile(int id,String name,String email) throws SQLException {
        if (id!=actor()) return false;
        try (Connection c=DatabaseConnection.getConnection();
             PreparedStatement p=c.prepareStatement("UPDATE public.app_user SET fullname=?,emailaddress=nullif(?,'') WHERE userid=?")) {
            p.setString(1,name); p.setString(2,email); p.setInt(3,id);
            return p.executeUpdate()==1;
        }
    }

    public boolean changePassword(int id,String current,String next) throws SQLException {
        if (id!=actor() || next==null || next.isBlank() || next.length()<12) return false;
        try (Connection c=DatabaseConnection.getConnection();
             PreparedStatement p=c.prepareStatement("SELECT passwordhash FROM public.app_user WHERE userid=?")) {
            p.setInt(1,id);
            try (ResultSet r=p.executeQuery()) {
                if (!r.next()) return false;
                String old=r.getString(1);
                return Passwords.matches(current,old) && replace(c,id,old,Passwords.encode(next));
            }
        }
    }

    public static boolean canManage(User user) {
        return user!=null && "Monitoring and Evaluation".equals(user.getRole());
    }

    public static final class Account {
        public final User user;
        public final String revision;
        Account(ResultSet r) throws SQLException {
            user=read(r);
            revision=r.getString("revision");
        }
    }

    private interface Work<T> { T run(Connection c) throws SQLException; }

    private <T> T authorized(boolean write, Work<T> work) throws SQLException {
        if (!canManage(UserSession.getCurrentUser())) throw new SecurityException();
        try (Connection c=DatabaseConnection.getConnection()) {
            c.setAutoCommit(false);
            try {
                if (write) try (Statement s=c.createStatement()) {
                    s.execute("LOCK TABLE public.app_user IN SHARE ROW EXCLUSIVE MODE");
                }
                try (PreparedStatement p=c.prepareStatement("SELECT "+FIELDS+" FROM public.app_user WHERE userid=?")) {
                    p.setInt(1,actor());
                    try (ResultSet r=p.executeQuery()) {
                        if (!r.next() || !canManage(read(r))) throw new SecurityException();
                    }
                }
                T result=work.run(c);
                c.commit();
                return result;
            } catch (SQLException | RuntimeException e) {
                c.rollback(); throw e;
            }
        }
    }

    public List<Account> accounts() throws SQLException {
        return authorized(false,c -> {
            List<Account> list=new ArrayList<>();
            try (Statement s=c.createStatement(); ResultSet r=s.executeQuery(
                    "SELECT "+FIELDS+",xmin::text AS revision FROM public.app_user ORDER BY lower(fullname),userid")) {
                while (r.next()) list.add(new Account(r));
            }
            return list;
        });
    }

    public int save(Account target,String name,String login,String email,String role,String password) throws SQLException {
        if (name.isBlank() || name.length()>150 || login.isBlank() || login.length()>100 ||
                login.chars().anyMatch(Character::isWhitespace) || role==null || !ROLES.contains(role))
            throw new IllegalArgumentException("Check name, username and role. Usernames cannot contain spaces.");
        if (email.length()>150 || (!email.isEmpty() && !email.matches("^[^ @]+@[^ @]+[.][^ @]+$")))
            throw new IllegalArgumentException("Check the email address.");
        String hash=target==null ? Passwords.encode(password) : null;
        return authorized(true,c -> {
            boolean create=target==null;
            String sql=create ?
                "INSERT INTO public.app_user(fullname,username,emailaddress,role,passwordhash) VALUES(?,?,nullif(?,''),?,?) RETURNING userid" :
                "UPDATE public.app_user SET fullname=?,username=?,emailaddress=nullif(?,''),role=? WHERE userid=? AND xmin::text=? RETURNING userid";
            try (PreparedStatement p=c.prepareStatement(sql)) {
                p.setString(1,name); p.setString(2,login); p.setString(3,email); p.setString(4,role);
                if (create) p.setString(5,hash); else bind(p,target,5);
                try (ResultSet r=p.executeQuery()) {
                    if (!r.next()) throw new SQLException("Refresh","40001");
                    return r.getInt(1);
                }
            }
        });
    }

    private void bind(PreparedStatement p,Account a,int i) throws SQLException {
        if (a.user.getUserId()==actor()) throw new IllegalArgumentException("Use My Profile for your account.");
        p.setInt(i,a.user.getUserId()); p.setString(i+1,a.revision);
    }

    public void delete(Account a) throws SQLException {
        authorized(true,c -> {
            try (PreparedStatement lock=c.prepareStatement("SELECT userid FROM public.app_user WHERE userid=? AND xmin::text=? FOR UPDATE")) {
                bind(lock,a,1);
                try (ResultSet row=lock.executeQuery()) { if (!row.next()) throw new SQLException("Refresh","40001"); }
            }
            // Check every referencing foreign key, including ON DELETE CASCADE.
            boolean activityLink=false;
            try (ResultSet keys=c.getMetaData().getExportedKeys(null,"public","app_user")) {
                while (keys.next()) {
                    String table=keys.getString("FKTABLE_NAME");
                    String column=keys.getString("FKCOLUMN_NAME");
                    if (!"userid".equals(keys.getString("PKCOLUMN_NAME")))
                        throw new SQLException("Unexpected reference","P0002");
                    if (table.replace("_","").toLowerCase(Locale.ROOT).contains("activit"))
                        activityLink=true;
                    String query="SELECT 1 FROM "+quote(keys.getString("FKTABLE_SCHEM"))+
                            "."+quote(table)+" WHERE "+quote(column)+"=? LIMIT 1";
                    try (PreparedStatement p=c.prepareStatement(query)) {
                        p.setInt(1,a.user.getUserId());
                        try (ResultSet r=p.executeQuery()) {
                            if (r.next()) throw new SQLException("Referenced account","23503");
                        }
                    }
                }
            }
            if (!activityLink) throw new SQLException("Activity link not verified","P0002");
            try (PreparedStatement p=c.prepareStatement("DELETE FROM public.app_user WHERE userid=? AND xmin::text=?")) {
                bind(p,a,1);
                if (p.executeUpdate()!=1) throw new SQLException("Refresh","40001");
            }
            return null;
        });
    }
    private static String quote(String identifier) {
        return (char)34 + identifier.replace(String.valueOf((char)34),String.valueOf((char)34).repeat(2)) + (char)34;
    }
    public void resetPassword(Account a,String password) throws SQLException {
        String hash=Passwords.encode(password);
        authorized(true,c -> {
            try (PreparedStatement p=c.prepareStatement("UPDATE public.app_user SET passwordhash=? WHERE userid=? AND xmin::text=?")) {
                p.setString(1,hash);
                bind(p,a,2);
                if (p.executeUpdate()!=1) throw new SQLException("Refresh","40001");
                return null;
            }
        });
    }
}
