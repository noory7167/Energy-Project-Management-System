package com.energy.pmu.controllers;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import org.kordamp.ikonli.javafx.FontIcon;
import org.kordamp.ikonli.feather.Feather;
import javafx.scene.control.Label;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.layout.StackPane;
import java.io.IOException;
import javafx.scene.control.Alert;
import java.net.URL;
import javafx.scene.control.TextField;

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
private void setIcon(Button button, Feather icon) {
    FontIcon fontIcon = new FontIcon(icon);
    fontIcon.setIconSize(18);
    fontIcon.setIconColor(
        javafx.scene.paint.Color.web("#E2E8F0")
    );

    button.setGraphic(fontIcon);
    button.setGraphicTextGap(12);
}
private static MainLayoutController instance;
private Object currentController;
@FXML
private void initialize() {
instance = this;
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
logoIcon.setIconColor(javafx.scene.paint.Color.WHITE);
lblBrandIcon.setGraphic(logoIcon);
// Notification Icon
FontIcon bellIcon = new FontIcon(Feather.BELL);
bellIcon.setIconSize(20);
bellIcon.setIconColor(javafx.scene.paint.Color.web("#142D49"));
btnTopNotifications.setGraphic(bellIcon);

// Profile Icon
FontIcon userIcon = new FontIcon(Feather.USER);
userIcon.setIconSize(20);
userIcon.setIconColor(javafx.scene.paint.Color.web("#168B70"));
lblProfileIcon.setGraphic(userIcon);

// Profile Arrow
FontIcon arrowIcon = new FontIcon(Feather.CHEVRON_DOWN);
arrowIcon.setIconSize(16);
arrowIcon.setIconColor(javafx.scene.paint.Color.web("#64748B"));
lblProfileArrow.setGraphic(arrowIcon);
FontIcon searchIcon = new FontIcon(Feather.SEARCH);
searchIcon.setIconSize(17);
searchIcon.setIconColor(
    javafx.scene.paint.Color.web("#64748B")
);
lblSearchIcon.setGraphic(searchIcon);
javafx.scene.layout.StackPane.setAlignment(
    lblSearchIcon, javafx.geometry.Pos.CENTER_LEFT
);

javafx.scene.layout.StackPane.setMargin(
    lblSearchIcon, new javafx.geometry.Insets(0, 0, 0, 12)
);
loadPage(
    "Dashboard",
    "Dashboard",
    "Project Management Overview",
    btnDashboard
);
setupGlobalSearch();
}
public void loadPage(String page, String title,
                     String subtitle, Button activeButton) {
if (!canLeaveCurrentPage()) {
    return;
}
    try {
        URL location = getClass().getResource(
                "/fxml/" + page + ".fxml"
        );

        if (location == null) {
            throw new IOException("Page not found: " + page);
        }

        FXMLLoader loader = new FXMLLoader(location);
        Parent view = loader.load();
        currentController = loader.getController();

        contentArea.getChildren().setAll(view);

        lblPageTitle.setText(title);
        lblPageSubtitle.setText(subtitle);

        setActiveButton(activeButton);

    } catch (IOException e) {
        e.printStackTrace();

        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Navigation Error");
        alert.setHeaderText("Unable to open page");
java.io.StringWriter sw = new java.io.StringWriter();
e.printStackTrace(new java.io.PrintWriter(sw));

javafx.scene.control.TextArea errorDetails =
        new javafx.scene.control.TextArea(sw.toString());

errorDetails.setEditable(false);
errorDetails.setWrapText(true);
errorDetails.setPrefSize(750, 400);

alert.getDialogPane().setContent(errorDetails);
alert.setResizable(true);
alert.showAndWait();
    }
}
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
@FXML
private void openDashboard() {
    loadPage(
        "Dashboard",
        "Dashboard",
        "Project Management Overview",
        btnDashboard
    );
}

@FXML
public void openProjects() {
    loadPage(
        "Projects",
        "Projects Management",
        "Manage and monitor energy projects",
        btnProjects
    );
}
public static MainLayoutController getInstance() {
    return instance;
}
public void openFilteredProjects(String filter) {

    openProjects();

    if (currentController instanceof ProjectsController) {

        ProjectsController controller =
                (ProjectsController) currentController;

        controller.setProjectFilter(filter);
    }
}
private void setupGlobalSearch() {

    txtGlobalSearch.setOnAction(event -> {

        String search = txtGlobalSearch.getText().trim();

        if (search.isEmpty()) {
            return;
        }

        openProjects();

        if (currentController instanceof ProjectsController) {

            ProjectsController controller =
                    (ProjectsController) currentController;

            controller.searchProjects(search);

            txtGlobalSearch.clear();
        }
    });
}
public void openNewProject() {

    loadPage(
        "NewProject",
        "Create New Project",
        "Register a new energy project",
        btnProjects
    );
}
public boolean canLeaveCurrentPage() {

    if (currentController instanceof NewProjectController) {

        NewProjectController controller =
                (NewProjectController) currentController;

        return controller.confirmLeavePage();
    }

    if (currentController instanceof EditProjectController) {

        EditProjectController controller =
                (EditProjectController) currentController;

        return controller.confirmLeavePage();
    }

    return true;
}

public void openProjectWorkspace(int projectId) {

    loadPage(
            "ProjectWorkspace",
            "Project Workspace",
            "View and manage project details",
            btnProjects
    );

    if (currentController instanceof ProjectWorkspaceController) {

        ProjectWorkspaceController controller =
                (ProjectWorkspaceController) currentController;

        controller.loadProject(projectId);
    }
}
public void openEditProject(int projectId) {

    loadPage(
            "EditProject",
            "Edit Project",
            "Update project information",
            btnProjects
    );

    if (currentController instanceof EditProjectController) {

        ((EditProjectController) currentController)
                .loadProject(projectId);
    }
}
}