package com.energy.pmu.controllers;

import com.energy.pmu.App;
import com.energy.pmu.database.UserDAO;
import com.energy.pmu.database.UserDAO.Account;
import com.energy.pmu.model.User;
import com.energy.pmu.security.UserSession;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.geometry.Pos;
import java.sql.SQLException;
import java.util.*;
import java.util.stream.Collectors;

public class UsersController {
    @FXML private Label summary,count,initials,name,username,assigned,email,state,message;
    @FXML private Button edit,reset,removeUser;
    @FXML private VBox detail;
    @FXML private ListView<Account> list;
    @FXML private TextField search;
    @FXML private ComboBox<String> role;
    private final UserDAO dao=new UserDAO();
    private List<Account> accounts=List.of();

    @FXML private void initialize() {
        role.getItems().add("All roles");
        role.getItems().addAll(UserDAO.ROLES);
        clear();
        list.setCellFactory(view -> new ListCell<Account>() {
            @Override protected void updateItem(Account a,boolean empty) {
                super.updateItem(a,empty);
                setText(null); setGraphic(null);
                if (empty || a==null) return;
                Label title=new Label(a.user.getFullName());
                title.setStyle("-fx-font-weight:bold;");
                Label sub=new Label("@"+a.user.getUsername()+"   /   "+a.user.getRole());
                sub.getStyleClass().add("caption");
                VBox info=new VBox(5,title,sub);
                info.setMinWidth(0);
                HBox.setHgrow(info,Priority.ALWAYS);
                Label tag=new Label("ID  "+a.user.getUserId());
                tag.setMinWidth(Region.USE_PREF_SIZE);
                tag.getStyleClass().add("caption");
                HBox row=new HBox(10,info,tag);
                row.setAlignment(Pos.CENTER_LEFT);
                row.prefWidthProperty().bind(view.widthProperty().subtract(50));
                setGraphic(row);
            }
        });
        list.getSelectionModel().selectedItemProperty().addListener((o,b,a)->show(a));
        search.textProperty().addListener((o,b,a)->filter());
        role.setOnAction(e->filter());
        refresh();
    }
    @FXML private void clear() {
        search.clear();
        role.getSelectionModel().selectFirst();
        filter();
    }
    private Account selected() { return list.getSelectionModel().getSelectedItem(); }
    @FXML private void refresh() { load(selected()==null?-1:selected().user.getUserId(),""); }
    private void load(int id,String feedback) {
        try {
            accounts=dao.accounts();
            message.setText(feedback);
        } catch (SQLException | SecurityException ex) {
            accounts=List.of();
            message.setText(reason(ex));
        }
        summary.setText(accounts.size()+" accounts    /    Employee access");
        filter();
        for (Account a:list.getItems()) if (a.user.getUserId()==id) {
            list.getSelectionModel().select(a);
            list.scrollTo(a);
            break;
        }
    }
    private void filter() {
        String q=search.getText().trim().toLowerCase(Locale.ROOT);
        list.getItems().setAll(accounts.stream().filter(a->{
            User u=a.user;
            String text=u.getFullName()+" "+u.getUsername()+" "+Objects.toString(u.getEmailAddress(),"");
            return text.toLowerCase(Locale.ROOT).contains(q)
                && ("All roles".equals(role.getValue()) || u.getRole().equals(role.getValue()));
        }).collect(Collectors.toList()));
        count.setText("Employees  /  "+list.getItems().size());
        list.getSelectionModel().selectFirst();
        show(selected());
    }
    private void show(Account a) {
        detail.setVisible(a!=null);
        if (a==null) return;
        User u=a.user;
        String[] words=u.getFullName().trim().split("\\s+");
        initials.setText((first(words[0])+(words.length>1?first(words[words.length-1]):"")).toUpperCase(Locale.ROOT));
        name.setText(u.getFullName()); username.setText("@"+u.getUsername());
        assigned.setText(u.getRole()); email.setText(Objects.toString(u.getEmailAddress(),"Not provided"));
        boolean self=u.getUserId()==UserSession.getCurrentUser().getUserId();
        state.setText(self?"YOUR ACCOUNT  /  Edit in My Profile":"EMPLOYEE ID  /  "+u.getUserId());
        for (Button b:List.of(edit,reset,removeUser)) b.setDisable(self);
        removeUser.setText("Delete");
    }
    private String first(String word) { return word.isEmpty()?"":word.substring(0,word.offsetByCodePoints(0,1)); }
    @FXML private void create() { form(null,false); }
    @FXML private void editUser() { if (selected()!=null) form(selected(),false); }
    @FXML private void resetUser() { if (selected()!=null) form(selected(),true); }

    private void form(Account a,boolean passwordOnly) {
        User u=a==null?null:a.user;
        Dialog<ButtonType> d=new Dialog<>();
        d.initOwner(list.getScene().getWindow());
        d.setTitle(passwordOnly?"Reset Password":u==null?"Add User":"Edit User");
        DialogPane pane=d.getDialogPane();
        pane.getStylesheets().add(getClass().getResource("/fxml/users-paper.css").toExternalForm());
        pane.getStyleClass().add("user-form");
        if (App.isDarkMode()) pane.getStyleClass().add("dark-mode");
        Label heading=new Label(u==null?"New employee":"@"+u.getUsername());
        heading.getStyleClass().add("heading");
        heading.setWrapText(true);
        VBox fields=new VBox(7,heading);
        fields.setPrefWidth(390);
        TextField full=new TextField(u==null?"":u.getFullName());
        TextField login=new TextField(u==null?"":u.getUsername());
        TextField mail=new TextField(u==null?"":Objects.toString(u.getEmailAddress(),""));
        ComboBox<String> roles=new ComboBox<>();
        roles.getItems().setAll(UserDAO.ROLES);
        roles.setMaxWidth(Double.MAX_VALUE);
        roles.setPromptText("Select a role");
        if (u!=null) roles.setValue(u.getRole());
        if (!passwordOnly) fields.getChildren().addAll(new Label("Full name"),full,new Label("Username"),login,
                new Label("Email address (optional)"),mail,new Label("Role"),roles);
        PasswordField pass=new PasswordField(),confirm=new PasswordField();
        if (passwordOnly || u==null) fields.getChildren().addAll(new Label("New password — at least 12 characters"),pass,
                new Label("Confirm password"),confirm);
        Label error=new Label(); error.setWrapText(true); error.getStyleClass().add("error");
        fields.getChildren().add(error);
        pane.setContent(fields);
        ButtonType save=new ButtonType(passwordOnly?"Reset Password":"Save",ButtonBar.ButtonData.OK_DONE);
        pane.getButtonTypes().addAll(save,ButtonType.CANCEL);
        pane.lookupButton(save).addEventFilter(ActionEvent.ACTION,event->{
            try {
                if (!pass.getText().equals(confirm.getText())) throw new IllegalArgumentException("Passwords do not match.");
                int id;
                if (passwordOnly) {
                    dao.resetPassword(a,pass.getText()); id=u.getUserId();
                } else id=dao.save(a,full.getText().trim(),login.getText().trim(),mail.getText().trim(),roles.getValue(),pass.getText());
                clear();
                load(id,passwordOnly?"Password updated.":"Account saved.");
            } catch (SQLException | SecurityException | IllegalArgumentException ex) {
                event.consume(); error.setText(reason(ex));
            }
        });
        d.showAndWait();
        pass.clear(); confirm.clear();
    }
    @FXML private void deleteUser() {
        Account a=selected();
        if (a==null) return;
        Alert alert=new Alert(Alert.AlertType.CONFIRMATION);
        alert.initOwner(list.getScene().getWindow());
        alert.setHeaderText(removeUser.getText()+" @"+a.user.getUsername()+"?");
        alert.setContentText("This permanently removes this account. Linked accounts cannot be deleted.");
        if (alert.showAndWait().orElse(ButtonType.CANCEL)!=ButtonType.OK) return;
        try {
            dao.delete(a);
            load(-1,"Account deleted.");
        } catch (SQLException | SecurityException e) { message.setText(reason(e)); }
    }
    private String reason(Exception e) {
        if (e instanceof IllegalArgumentException) return e.getMessage();
        if (e instanceof SecurityException) return "Access denied. Please sign in again.";
        String code=((SQLException)e).getSQLState();
        if ("23503".equals(code)) return "This user has linked records and cannot be deleted.";
        if ("P0002".equals(code)) return "Delete blocked. Could not verify the activity foreign key.";
        if ("23505".equals(code)) return "Username or another unique field already exists.";
        if ("40001".equals(code)) return "Account changed. Close this dialog and refresh.";
        return "Database error ("+code+"). Check the connection and table permissions.";
    }
}
