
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

    private static MainLayoutController instance;

    private Object currentController;

    private ParallelTransition pageAnimation;

    @FXML
    private void initialize() {

        instance = this;

        setupIcons();
        btnOrganizations.setOnAction(
        event -> openOrganizations());

        btnReports.setOnAction(
                event -> openReports());

        loadPage(
                "Dashboard",
                "Dashboard",
                "Project Management Overview",
                btnDashboard
        );

        setupGlobalSearch();
        btnFunding.setOnAction(event -> openFunding());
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
                instanceof NewProjectController) {

            NewProjectController controller =
                    (NewProjectController)
                            currentController;

            return controller.confirmLeavePage();
        }

        if (currentController
                instanceof EditProjectController) {

            EditProjectController controller =
                    (EditProjectController)
                            currentController;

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

    public static MainLayoutController getInstance() {

        return instance;
    }
    @FXML
public void openOrganizations() {

    loadPage(
            "Organizations",
            "Organizations",
            "Manage partners and stakeholders",
            btnOrganizations
    );
}
@FXML
public void openFunding() {

    loadPage(
        "Funding",
        "Funding Management",
        "Monitor project funding and disbursements",
        btnFunding
    );
}
}
