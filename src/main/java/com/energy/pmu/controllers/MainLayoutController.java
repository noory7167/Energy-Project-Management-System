
package com.energy.pmu.controllers;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.geometry.Pos;
import javafx.geometry.Insets;

import javafx.animation.FadeTransition;
import javafx.animation.TranslateTransition;
import javafx.animation.ParallelTransition;
import javafx.util.Duration;

import org.kordamp.ikonli.javafx.FontIcon;
import org.kordamp.ikonli.feather.Feather;

import java.io.IOException;
import java.net.URL;
import com.energy.pmu.App;
import com.energy.pmu.model.User;
import com.energy.pmu.security.UserSession;

import javafx.scene.layout.HBox;
import javafx.geometry.Side;
import javafx.scene.input.KeyCode;
import com.energy.pmu.services.NotificationService;
import java.sql.SQLException;

public class MainLayoutController {

    @FXML private Button btnDashboard;
    @FXML private Button btnProjects;
    @FXML private Button btnOrganizations;
    @FXML private Button btnFunding;
    @FXML private Button btnTenders;
    @FXML private Button btnActivities;
    @FXML private Button btnReports;
    @FXML private Button btnUsers;
    @FXML private Button btnNotifications;
    @FXML private Button btnProfile;
    @FXML private Button btnLogout;

    @FXML private Label lblBrandIcon;
    @FXML private Button btnTopNotifications;
    @FXML private Label lblProfileIcon;
    @FXML private Label lblProfileArrow;
    @FXML private Label lblSearchIcon;

    @FXML private StackPane contentArea;

    @FXML private Label lblPageTitle;
    @FXML private Label lblPageSubtitle;

    @FXML private TextField txtGlobalSearch;
    @FXML private HBox profileBox;
    @FXML private Label lblUserName;
    @FXML private Label lblUserRole;
@FXML private Button btnTheme;
    private ContextMenu accountMenu;

    private static MainLayoutController instance;

    private Object currentController;

    private ParallelTransition pageAnimation;

    private final NotificationService notificationService =
            new NotificationService();

    @FXML
    private void initialize() {

        instance = this;

        if (!UserSession.isLoggedIn()) {
            throw new IllegalStateException(
                    "No authenticated user session.");
        }

        setupIcons();
updateThemeIcon();
        setupUserAccount();
        boolean manageUsers = com.energy.pmu.database.UserDAO.canManage(UserSession.getCurrentUser());
        btnUsers.setVisible(manageUsers);
        btnUsers.setManaged(manageUsers);
        btnUsers.setOnAction(event -> {
            if (com.energy.pmu.database.UserDAO.canManage(UserSession.getCurrentUser()))
                loadPage("Users", "User Management", "Employee accounts and access", btnUsers);
        });
        setupNotifications();

        btnOrganizations.setOnAction(
                event -> openOrganizations());

        btnFunding.setOnAction(
                event -> openFunding());
        btnTenders.setOnAction(event -> openTenders());
btnActivities.setOnAction(event -> openActivities());
        btnReports.setOnAction(
                event -> openReports());

        loadPage(
                "Dashboard",
                "Dashboard",
                "Project Management Overview",
                btnDashboard
        );

        setupGlobalSearch();
    }

    // ==============================
    // ICONS
    // ==============================

    private void setupIcons() {

        setIcon(btnDashboard, Feather.GRID);
        setIcon(btnProjects, Feather.FOLDER);
        setIcon(btnOrganizations, Feather.BRIEFCASE);
        setIcon(btnFunding, Feather.DOLLAR_SIGN);
        setIcon(btnTenders, Feather.FILE_TEXT);
        setIcon(btnActivities, Feather.ACTIVITY);
        setIcon(btnReports, Feather.BAR_CHART_2);
        setIcon(btnUsers, Feather.USERS);
        setIcon(btnNotifications, Feather.BELL);
        setIcon(btnProfile, Feather.USER);
        setIcon(btnLogout, Feather.LOG_OUT);

        FontIcon logoIcon = new FontIcon(Feather.ZAP);
        logoIcon.setIconSize(28);
        logoIcon.setIconColor(Color.WHITE);
        lblBrandIcon.setGraphic(logoIcon);

        FontIcon bellIcon = new FontIcon(Feather.BELL);
        bellIcon.setIconSize(20);
        bellIcon.setIconColor(Color.web("#142D49"));
        btnTopNotifications.setGraphic(bellIcon);

        FontIcon userIcon = new FontIcon(Feather.USER);
        userIcon.setIconSize(20);
        userIcon.setIconColor(Color.web("#168B70"));
        lblProfileIcon.setGraphic(userIcon);

        FontIcon arrowIcon =
                new FontIcon(Feather.CHEVRON_DOWN);

        arrowIcon.setIconSize(16);
        arrowIcon.setIconColor(Color.web("#64748B"));
        lblProfileArrow.setGraphic(arrowIcon);

        FontIcon searchIcon =
                new FontIcon(Feather.SEARCH);

        searchIcon.setIconSize(17);
        searchIcon.setIconColor(Color.web("#64748B"));
        lblSearchIcon.setGraphic(searchIcon);

        StackPane.setAlignment(
                lblSearchIcon, Pos.CENTER_LEFT);

        StackPane.setMargin(
                lblSearchIcon,
                new Insets(0, 0, 0, 12));
    }

    private void setIcon(Button button, Feather icon) {

        FontIcon fontIcon = new FontIcon(icon);

        fontIcon.setIconSize(18);
        fontIcon.setIconColor(Color.web("#E2E8F0"));

        button.setGraphic(fontIcon);
        button.setGraphicTextGap(12);
    }

    // ==============================
    // PAGE NAVIGATION
    // ==============================

    public void loadPage(
            String page,
            String title,
            String subtitle,
            Button activeButton) {

        navigateToPage(
                page, title, subtitle, activeButton);
    }

    private boolean navigateToPage(
            String page,
            String title,
            String subtitle,
            Button activeButton) {

        if (!canLeaveCurrentPage()) {
            return false;
        }

        try {

            URL location = getClass().getResource(
                    "/fxml/" + page + ".fxml"
            );

            if (location == null) {

                throw new IOException(
                        "Page not found: " + page);
            }

            FXMLLoader loader =
                    new FXMLLoader(location);

            Parent view = loader.load();

            currentController =
                    loader.getController();

            contentArea.getChildren().setAll(view);

            lblPageTitle.setText(title);
            lblPageSubtitle.setText(subtitle);

            setActiveButton(activeButton);

            animatePage(view);

            refreshNotificationCount();

            return true;

        } catch (IOException e) {

            showNavigationError(e);

            return false;
        }
    }

    // ==============================
    // PAGE ANIMATION
    // ==============================

    private void animatePage(Parent view) {

        if (pageAnimation != null) {
            pageAnimation.stop();
        }

        view.setOpacity(0);
        view.setTranslateY(8);

        FadeTransition fade =
                new FadeTransition(
                        Duration.millis(220), view);

        fade.setFromValue(0);
        fade.setToValue(1);

        TranslateTransition slide =
                new TranslateTransition(
                        Duration.millis(220), view);

        slide.setFromY(8);
        slide.setToY(0);

        pageAnimation =
                new ParallelTransition(fade, slide);

        pageAnimation.play();
    }

    // ==============================
    // ACTIVE SIDEBAR BUTTON
    // ==============================

    private void setActiveButton(Button activeButton) {

        Button[] buttons = {

            btnDashboard,
            btnProjects,
            btnOrganizations,
            btnFunding,
            btnTenders,
            btnActivities,
            btnReports,
            btnUsers,
            btnNotifications,
            btnProfile
        };

        for (Button button : buttons) {

            button.getStyleClass().remove("active");
        }

        if (activeButton != null) {

            activeButton.getStyleClass().add("active");
        }
    }

    // ==============================
    // DASHBOARD
    // ==============================

    @FXML
    private void openDashboard() {

        loadPage(
                "Dashboard",
                "Dashboard",
                "Project Management Overview",
                btnDashboard
        );
    }

    // ==============================
    // PROJECTS
    // ==============================

    @FXML
    public void openProjects() {

        loadPage(
                "Projects",
                "Projects Management",
                "Manage and monitor energy projects",
                btnProjects
        );
    }

    public void openFilteredProjects(String filter) {

        boolean opened = navigateToPage(
                "Projects",
                "Projects Management",
                "Manage and monitor energy projects",
                btnProjects
        );

        if (opened
                && currentController
                instanceof ProjectsController) {

            ProjectsController controller =
                    (ProjectsController) currentController;

            controller.setProjectFilter(filter);
        }
    }

    public void openNewProject() {

        loadPage(
                "NewProject",
                "Create New Project",
                "Register a new energy project",
                btnProjects
        );
    }

    public void openProjectWorkspace(int projectId) {

        boolean opened = navigateToPage(
                "ProjectWorkspace",
                "Project Workspace",
                "View and manage project details",
                btnProjects
        );

        if (opened
                && currentController
                instanceof ProjectWorkspaceController) {

            ProjectWorkspaceController controller =
                    (ProjectWorkspaceController)
                            currentController;

            controller.loadProject(projectId);
        }
    }

    public void openEditProject(int projectId) {

        boolean opened = navigateToPage(
                "EditProject",
                "Edit Project",
                "Update project information",
                btnProjects
        );

        if (opened
                && currentController
                instanceof EditProjectController) {

            ((EditProjectController) currentController)
                    .loadProject(projectId);
        }
    }

    // ==============================
    // ORGANIZATIONS
    // ==============================

    @FXML
    public void openOrganizations() {

        loadPage(
                "Organizations",
                "Organizations",
                "Manage partners and stakeholders",
                btnOrganizations
        );
    }

    // ==============================
    // FUNDING MANAGEMENT
    // ==============================

    @FXML
    public void openFunding() {

        loadPage(
                "Funding",
                "Funding Management",
                "Monitor project funding and disbursements",
                btnFunding
        );
    }

    // ==============================
    // REPORTS & ANALYTICS
    // ==============================

    @FXML
    public void openReports() {

        loadPage(
                "Reports",
                "Reports & Analytics",
                "Strategic portfolio insights",
                btnReports
        );
    }

    // ==============================
    // GLOBAL SEARCH
    // ==============================

    private void setupGlobalSearch() {

        txtGlobalSearch.setOnAction(event -> {

            String search =
                    txtGlobalSearch.getText().trim();

            if (search.isEmpty()) {
                return;
            }

            boolean opened = navigateToPage(
                    "Projects",
                    "Projects Management",
                    "Manage and monitor energy projects",
                    btnProjects
            );

            if (opened
                    && currentController
                    instanceof ProjectsController) {

                ProjectsController controller =
                        (ProjectsController)
                                currentController;

                controller.searchProjects(search);

                txtGlobalSearch.clear();
            }
        });
    }

    // ==============================
    // UNSAVED CHANGES
    // ==============================

    public boolean canLeaveCurrentPage() {

        if (currentController
                instanceof MyProfileController) {

            MyProfileController controller =
                    (MyProfileController) currentController;

            return controller.confirmLeavePage();
        }

        if (currentController
                instanceof NewProjectController) {

            NewProjectController controller =
                    (NewProjectController) currentController;

            return controller.confirmLeavePage();
        }

        if (currentController
                instanceof EditProjectController) {

            EditProjectController controller =
                    (EditProjectController) currentController;

            return controller.confirmLeavePage();
        }

        return true;
    }

    // ==============================
    // ERROR HANDLING
    // ==============================

    private void showNavigationError(IOException e) {

        e.printStackTrace();

        Alert alert =
                new Alert(Alert.AlertType.ERROR);

        alert.setTitle("Navigation Error");
        alert.setHeaderText("Unable to open page");

        java.io.StringWriter sw =
                new java.io.StringWriter();

        e.printStackTrace(
                new java.io.PrintWriter(sw));

        TextArea errorDetails =
                new TextArea(sw.toString());

        errorDetails.setEditable(false);
        errorDetails.setWrapText(true);
        errorDetails.setPrefSize(750, 400);

        alert.getDialogPane()
                .setContent(errorDetails);

        alert.setResizable(true);
        alert.showAndWait();
    }

    // ==============================
    // USER ACCOUNT
    // ==============================

    private void setupUserAccount() {

        refreshUserInfo();

        accountMenu = new ContextMenu();

        accountMenu.getStyleClass().add(
                "account-menu");

        MenuItem profileItem =
                new MenuItem("My Profile");

        profileItem.setGraphic(
                createAccountIcon(
                        Feather.USER, "#168B70"));

        MenuItem passwordItem =
                new MenuItem("Change Password");

        passwordItem.setGraphic(
                createAccountIcon(
                        Feather.LOCK, "#168B70"));

        MenuItem logoutItem =
                new MenuItem("Sign Out");

        logoutItem.setGraphic(
                createAccountIcon(
                        Feather.LOG_OUT, "#DC2626"));

        logoutItem.getStyleClass().add(
                "account-logout");

        profileItem.setOnAction(
                event -> openMyProfile());

        passwordItem.setOnAction(
                event -> openChangePassword());

        logoutItem.setOnAction(
                event -> handleLogout());

        accountMenu.getItems().addAll(
                profileItem,
                passwordItem,
                new SeparatorMenuItem(),
                logoutItem
        );

        profileBox.setOnMouseClicked(
                event -> toggleAccountMenu());

        profileBox.setOnKeyPressed(event -> {

            if (event.getCode() == KeyCode.ENTER
                    || event.getCode() == KeyCode.SPACE) {

                toggleAccountMenu();
                event.consume();
            }
        });

        accountMenu.setOnShowing(event ->
                updateProfileArrow(true));

        accountMenu.setOnHidden(event ->
                updateProfileArrow(false));

        btnProfile.setOnAction(
                event -> openMyProfile());

        btnLogout.setOnAction(
                event -> handleLogout());
    }

    public void refreshUserInfo() {

        User user = UserSession.getCurrentUser();

        if (user != null) {

            lblUserName.setText(
                    user.getFullName());

            lblUserRole.setText(
                    user.getRole());
        }
    }

    private FontIcon createAccountIcon(
            Feather icon, String color) {

        FontIcon fontIcon = new FontIcon(icon);

        fontIcon.setIconSize(17);

        fontIcon.setIconColor(
                Color.web(color));

        return fontIcon;
    }

    private void toggleAccountMenu() {

        if (accountMenu.isShowing()) {

            accountMenu.hide();

        } else {

            accountMenu.show(
                    profileBox,
                    Side.BOTTOM,
                    0,
                    8
            );

            double rightEdge = profileBox
                    .localToScreen(profileBox.getBoundsInLocal())
                    .getMaxX();

            accountMenu.setX(
                    rightEdge - accountMenu.getWidth());
        }
    }

    private void updateProfileArrow(
            boolean expanded) {

        FontIcon arrow = new FontIcon(
                expanded
                ? Feather.CHEVRON_UP
                : Feather.CHEVRON_DOWN
        );

        arrow.setIconSize(16);

        arrow.setIconColor(
                Color.web("#64748B"));

        lblProfileArrow.setGraphic(arrow);
    }

    // ==============================
    // MY PROFILE
    // ==============================

    private void openMyProfile() {

        loadPage(
                "MyProfile",
                "My Profile",
                "Manage your account information and security",
                btnProfile
        );
    }

    // ==============================
    // CHANGE PASSWORD
    // ==============================

    private void openChangePassword() {

        boolean opened = navigateToPage(
                "MyProfile",
                "My Profile",
                "Manage your account information and security",
                btnProfile
        );

        if (opened
                && currentController
                instanceof MyProfileController) {

            MyProfileController controller =
                    (MyProfileController) currentController;

            controller.showPasswordForm();
        }
    }

    // ==============================
    // LOGOUT
    // ==============================

    private void handleLogout() {

        Alert alert =
                new Alert(Alert.AlertType.CONFIRMATION);

        alert.setTitle("Sign Out");

        alert.setHeaderText(
                "Sign out of your account?");

        alert.setContentText(
                "You will return to the login screen.");

        ButtonType signOut = new ButtonType(
                "Sign Out",
                ButtonBar.ButtonData.OK_DONE
        );

        alert.getButtonTypes().setAll(
                signOut,
                ButtonType.CANCEL
        );

        if (alert.showAndWait()
                .orElse(ButtonType.CANCEL) != signOut) {

            return;
        }

        if (!canLeaveCurrentPage()) {
            return;
        }

        try {

            accountMenu.hide();

            App.setRoot("login");

            UserSession.logout();

            if (pageAnimation != null) {
                pageAnimation.stop();
            }

            currentController = null;
            instance = null;

        } catch (IOException e) {

            showNavigationError(e);
        }
    }

    // ==============================
    // NOTIFICATIONS
    // ==============================

    private void setupNotifications() {

        btnNotifications.setOnAction(
                e -> openNotifications());

        btnTopNotifications.setOnAction(
                e -> openNotifications());

        refreshNotificationCount();
    }

    public void openNotifications() {

        loadPage(
                "Notifications",
                "Notifications",
                "Stay updated with important alerts",
                btnNotifications
        );
    }

    public void refreshNotificationCount() {

        FontIcon bellIcon = new FontIcon(Feather.BELL);

        bellIcon.setIconSize(21);

        bellIcon.setIconColor(
                Color.web("#142D49"));

        StackPane graphic = new StackPane(bellIcon);

        graphic.setMinSize(30, 30);

        graphic.setPrefSize(30, 30);

        try {

            long count =
                    notificationService.getUnreadCount();

            if (count > 0) {

                Label badge = new Label(
                        count > 99
                        ? "99+"
                        : String.valueOf(count));

                badge.getStyleClass().add(
                        "notification-badge");

                StackPane.setAlignment(
                        badge, Pos.TOP_RIGHT);

                badge.setTranslateX(6);

                badge.setTranslateY(-5);

                graphic.getChildren().add(badge);
            }

            btnTopNotifications.setTooltip(
                    new Tooltip(
                            count + " unread notifications"));

        } catch (SQLException e) {

            btnTopNotifications.setTooltip(
                    new Tooltip(
                            "Unable to load notifications"));

            e.printStackTrace();
        }

        btnTopNotifications.setGraphic(graphic);
    }

    // ==============================
    // CONTROLLER INSTANCE
    // ==============================

    public static MainLayoutController getInstance() {

        return instance;
    }
    @FXML
public void openTenders() {

    loadPage(
            "Tenders",
            "Tender Management",
            "Manage procurement and contractor offers",
            btnTenders
    );
}
public void openFilteredTenders(String filter) {

    boolean opened = navigateToPage(
            "Tenders",
            "Tender Management",
            "Manage procurement and contractor offers",
            btnTenders
    );

    if (opened && currentController instanceof TendersController) {

        TendersController controller =
                (TendersController) currentController;

        controller.setTenderFilter(filter);
    }
}
@FXML
public void openActivities() {

    loadPage(
            "Activities",
            "Activities & Monitoring",
            "Track project activities and field performance",
            btnActivities
    );
}
public void openProjectActivities(int projectId) {

    boolean opened = navigateToPage(
            "Activities",
            "Activities & Monitoring",
            "Track project activities and field performance",
            btnActivities
    );

    if (opened
            && currentController instanceof ActivitiesController) {

        ActivitiesController controller =
                (ActivitiesController) currentController;

        controller.setProjectFilter(projectId);
    }
}
@FXML
private void handleToggleTheme() {

    App.toggleTheme();

    updateThemeIcon();
}

private void updateThemeIcon() {

    boolean dark = App.isDarkMode();

    FontIcon icon = new FontIcon(
            dark ? Feather.SUN : Feather.MOON);

    icon.setIconSize(20);

    icon.setIconColor(
            Color.web(dark ? "#E8B84D" : "#142D49"));

    btnTheme.setGraphic(icon);

    btnTheme.setTooltip(new Tooltip(
            dark ? "Switch to Light Mode"
                 : "Switch to Dark Mode"));
}
}
