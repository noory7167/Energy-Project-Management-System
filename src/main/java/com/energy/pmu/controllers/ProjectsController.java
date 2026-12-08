package com.energy.pmu.controllers;

import com.energy.pmu.dao.ProjectDAO;
import com.energy.pmu.services.ReportService;
import javafx.concurrent.Task;
import javafx.stage.FileChooser;
import java.io.File;
import java.awt.Desktop;
import java.time.LocalDate;
import java.util.stream.Collectors;
import com.energy.pmu.dao.DashboardDAO;
import com.energy.pmu.models.ProjectSummary;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.scene.paint.Color;

import org.kordamp.ikonli.javafx.FontIcon;
import org.kordamp.ikonli.feather.Feather;

import java.sql.SQLException;
import java.util.List;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import java.util.Objects;
import java.util.Locale;
import javafx.scene.control.TableCell;
import javafx.scene.control.Button;
import javafx.scene.control.Tooltip;

public class ProjectsController {

    @FXML private Button btnNewProject;
    @FXML private Button btnExport;
    @FXML private Button btnResetFilters;
    @FXML private Button btnRefresh;

    @FXML private Label lblTotalIcon;
    @FXML private Label lblActiveIcon;
    @FXML private Label lblCompletedIcon;
    @FXML private Label lblOverdueIcon;

    @FXML private Label lblTotalProjects;
    @FXML private Label lblActiveProjects;
    @FXML private Label lblCompletedProjects;
    @FXML private Label lblOverdueProjects;
    @FXML private Label lblProjectCount;

    @FXML private TextField txtSearch;

    @FXML private ComboBox<String> cmbStatus;
    @FXML private ComboBox<String> cmbArea;
    @FXML private ComboBox<String> cmbType;

    @FXML private TableView<ProjectSummary> tblProjects;

    @FXML private TableColumn<ProjectSummary, String> colReference;
    @FXML private TableColumn<ProjectSummary, String> colProjectName;
    @FXML private TableColumn<ProjectSummary, String> colArea;
    @FXML private TableColumn<ProjectSummary, String> colBudget;
    @FXML private TableColumn<ProjectSummary, String> colStatus;
    @FXML private TableColumn<ProjectSummary, Void> colActions;

    private final ProjectDAO projectDAO = new ProjectDAO();
    private final DashboardDAO dashboardDAO = new DashboardDAO();
    private final ObservableList<ProjectSummary> allProjects =
        FXCollections.observableArrayList();

private final FilteredList<ProjectSummary> filteredProjects =
        new FilteredList<>(allProjects, p -> true);

    @FXML
private void initialize() {

    setupIcons();
    setupTable();
    setupActionsColumn();
    loadStatistics();
    loadProjects();
    setupFilters();
    btnExport.setOnAction(event -> exportProjects());

    btnRefresh.setOnAction(event -> {
        loadStatistics();
        loadProjects();
    });
    btnNewProject.setOnAction(event -> {
    MainLayoutController.getInstance().openNewProject();
});
}

    private void setupIcons() {

        setLabelIcon(lblTotalIcon, Feather.FOLDER, "#2563EB");
        setLabelIcon(lblActiveIcon, Feather.ACTIVITY, "#168B70");
        setLabelIcon(lblCompletedIcon, Feather.CHECK_CIRCLE, "#16A34A");
        setLabelIcon(lblOverdueIcon, Feather.ALERT_CIRCLE, "#DC2626");

        setButtonIcon(btnNewProject, Feather.PLUS, "#FFFFFF");
        setButtonIcon(btnExport, Feather.DOWNLOAD, "#142D49");
        setButtonIcon(btnResetFilters, Feather.X, "#142D49");
        setButtonIcon(btnRefresh, Feather.REFRESH_CW, "#142D49");
    }

    private void setLabelIcon(Label label, Feather icon, String color) {

        FontIcon fontIcon = new FontIcon(icon);
        fontIcon.setIconSize(20);
        fontIcon.setIconColor(Color.web(color));

        label.setGraphic(fontIcon);
    }

    private void setButtonIcon(Button button, Feather icon, String color) {

        FontIcon fontIcon = new FontIcon(icon);
        fontIcon.setIconSize(16);
        fontIcon.setIconColor(Color.web(color));

        button.setGraphic(fontIcon);
        button.setGraphicTextGap(8);
    }

    private void setupTable() {

        colReference.setCellValueFactory(cell ->
            new ReadOnlyStringWrapper(cell.getValue().getReference()));

        colProjectName.setCellValueFactory(cell ->
            new ReadOnlyStringWrapper(cell.getValue().getProjectName()));

        colArea.setCellValueFactory(cell ->
            new ReadOnlyStringWrapper(cell.getValue().getArea()));

        colBudget.setCellValueFactory(cell ->
            new ReadOnlyStringWrapper(cell.getValue().getBudget()));

        colStatus.setCellValueFactory(cell ->
            new ReadOnlyStringWrapper(cell.getValue().getStatus()));

        tblProjects.setFixedCellSize(46);

        tblProjects.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY
        );

        colStatus.setMinWidth(200);

        styleStatusColumn();
    }

    private void loadProjects() {

    try {

        allProjects.setAll(projectDAO.getAllProjects());

        tblProjects.setItems(filteredProjects);

        populateFilters();
        applyFilters();

    } catch (SQLException e) {
        showDatabaseError(e);
    }
}
    private void loadStatistics() {

        try {

            lblTotalProjects.setText(
                String.valueOf(dashboardDAO.getTotalProjects())
            );

            lblActiveProjects.setText(
                String.valueOf(dashboardDAO.getActiveProjects())
            );

            lblCompletedProjects.setText(
                String.valueOf(dashboardDAO.getCompletedProjects())
            );

            lblOverdueProjects.setText(
                String.valueOf(dashboardDAO.getOverdueProjects())
            );

        } catch (SQLException e) {
            showDatabaseError(e);
        }
    }

    private void styleStatusColumn() {

        colStatus.setCellFactory(column ->
            new TableCell<ProjectSummary, String>() {

                @Override
                protected void updateItem(String status, boolean empty) {

                    super.updateItem(status, empty);

                    if (empty || status == null) {
                        setText(null);
                        setGraphic(null);
                        return;
                    }

                    String background = "#F1F5F9";
                    String color = "#475569";

                    switch (status) {

                        case "Concept Note Preparation":
                        case "Technical Screening":
                        case "Submitted to Funder":
                            background = "#DBEAFE";
                            color = "#2563EB";
                            break;

                        case "Funding Approved":
                        case "Closed":
                            background = "#DCFCE7";
                            color = "#15803D";
                            break;

                        case "Tendering":
                        case "Contractor Selected":
                            background = "#FEF3C7";
                            color = "#A16207";
                            break;

                        case "Implementation":
                        case "Ready for Handover":
                            background = "#CFFAFE";
                            color = "#0E7490";
                            break;

                        case "Rejected":
                        case "Cancelled":
                            background = "#FEE2E2";
                            color = "#DC2626";
                            break;
                    }

                    Label badge = new Label(status);

                    badge.setStyle(
                        "-fx-background-color: " + background + ";"
                        + "-fx-text-fill: " + color + ";"
                        + "-fx-background-radius: 20;"
                        + "-fx-padding: 5 10 5 10;"
                        + "-fx-font-size: 11px;"
                        + "-fx-font-weight: bold;"
                    );

                    setText(null);
                    setGraphic(badge);
                }
            }
        );
    }

    private void showDatabaseError(SQLException e) {

        e.printStackTrace();

        Alert alert = new Alert(Alert.AlertType.ERROR);

        alert.setTitle("Database Error");
        alert.setHeaderText("Unable to load projects");
        alert.setContentText(e.getMessage());

        alert.showAndWait();
    }
    private void populateFilters() {

    cmbStatus.getItems().setAll(
        "All Statuses",
                "Active Projects",
    "Completed Projects",
    "Overdue Projects",
    "Funding Gaps",
        "Registered",
        "Concept Note Preparation",
        "Technical Screening",
        "Submitted to Funder",
        "Funding Approved",
        "Tendering",
        "Contractor Selected",
        "Implementation",
        "Ready for Handover",
        "Closed",
        "Rejected",
        "Cancelled"
    );

    cmbArea.getItems().setAll("All Areas");

    allProjects.stream()
            .map(ProjectSummary::getArea)
            .filter(Objects::nonNull)
            .distinct()
            .sorted()
            .forEach(cmbArea.getItems()::add);

    cmbType.getItems().setAll("All Types");

    allProjects.stream()
            .map(ProjectSummary::getProjectType)
            .filter(Objects::nonNull)
            .distinct()
            .sorted()
            .forEach(cmbType.getItems()::add);

    cmbStatus.setValue("All Statuses");
    cmbArea.setValue("All Areas");
    cmbType.setValue("All Types");
}
    private void applyFilters() {

    String search = txtSearch.getText()
            .trim().toLowerCase(Locale.ROOT);

    String status = cmbStatus.getValue();
    String area = cmbArea.getValue();
    String type = cmbType.getValue();

    filteredProjects.setPredicate(project -> {

        boolean matchesSearch =
                search.isEmpty()
                || containsText(project.getReference(), search)
                || containsText(project.getProjectName(), search)
                || containsText(project.getArea(), search)
                || containsText(project.getProjectType(), search);

        boolean isActive =
        !"Closed".equals(project.getStatus())
        && !"Cancelled".equals(project.getStatus())
        && !"Rejected".equals(project.getStatus());

boolean isOverdue =
        isActive
        && project.getExpectedCompletionDate() != null
        && project.getExpectedCompletionDate()
                .isBefore(java.time.LocalDate.now());

boolean matchesStatus =
        status == null
        || status.equals("All Statuses")
        || status.equals(project.getStatus())
        || (status.equals("Active Projects") && isActive)
        || (status.equals("Completed Projects")
                && "Closed".equals(project.getStatus()))
        || (status.equals("Overdue Projects") && isOverdue)
        || (status.equals("Funding Gaps")
                && project.hasFundingGap());
        boolean matchesArea =
                area == null
                || area.equals("All Areas")
                || area.equals(project.getArea());

        boolean matchesType =
                type == null
                || type.equals("All Types")
                || type.equals(project.getProjectType());

        return matchesSearch
                && matchesStatus
                && matchesArea
                && matchesType;
    });

    lblProjectCount.setText(
            "Showing " + filteredProjects.size()
            + " of " + allProjects.size() + " projects"
    );
}
    private boolean containsText(String value, String search) {

    return value != null
            && value.toLowerCase(Locale.ROOT).contains(search);
}
    private void setupFilters() {

    txtSearch.textProperty().addListener(
        (observable, oldValue, newValue) -> applyFilters()
    );

    cmbStatus.valueProperty().addListener(
        (observable, oldValue, newValue) -> applyFilters()
    );

    cmbArea.valueProperty().addListener(
        (observable, oldValue, newValue) -> applyFilters()
    );

    cmbType.valueProperty().addListener(
        (observable, oldValue, newValue) -> applyFilters()
    );

    btnResetFilters.setOnAction(event -> {

        txtSearch.clear();

        cmbStatus.setValue("All Statuses");
        cmbArea.setValue("All Areas");
        cmbType.setValue("All Types");

        applyFilters();
    });
}
    public void setProjectFilter(String filter) {

    btnResetFilters.fire();

    cmbStatus.setValue(filter);

    applyFilters();
}
    public void searchProjects(String search) {

    btnResetFilters.fire();

    txtSearch.setText(search);

    applyFilters();
}
    
private void setupActionsColumn() {

    colActions.setCellFactory(column ->

        new TableCell<ProjectSummary, Void>() {

            private final Button btnView = new Button();

            {
                FontIcon icon = new FontIcon(Feather.EYE);

                icon.setIconSize(16);

                icon.setIconColor(
                        javafx.scene.paint.Color.web("#168B70")
                );

                btnView.setGraphic(icon);

                btnView.getStyleClass().add(
                        "project-action-button"
                );

                btnView.setTooltip(
                        new Tooltip("View Project")
                );

                btnView.setOnAction(event -> {

                    ProjectSummary project =
                            getTableRow().getItem();

                    if (project != null) {

                        MainLayoutController.getInstance()
                                .openProjectWorkspace(
                                        project.getProjectId()
                                );
                    }
                });
            }

            @Override
            protected void updateItem(
                    Void item, boolean empty) {

                super.updateItem(item, empty);

                if (empty) {

                    setGraphic(null);

                } else {

                    setGraphic(btnView);

                    setAlignment(
                            javafx.geometry.Pos.CENTER
                    );
                }
            }
        }
    );
}

    private void exportProjects() {
        List<Integer> ids = tblProjects.getItems().stream()
                .map(ProjectSummary::getProjectId)
                .collect(Collectors.toList());
        if (ids.isEmpty()) {
            new Alert(Alert.AlertType.INFORMATION,
                    "No projects match the current filters.").showAndWait();
            return;
        }
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Export Projects Report");
        chooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("PDF document", "*.pdf"));
        chooser.setInitialFileName("Projects-" + LocalDate.now() + ".pdf");
        File selected = chooser.showSaveDialog(btnExport.getScene().getWindow());
        if (selected == null) return;
        final File output = selected.getName().toLowerCase(Locale.ROOT).endsWith(".pdf")
                ? selected : new File(selected.getPath() + ".pdf");
        if (!output.equals(selected) && output.exists()) {
            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                    "Replace the existing PDF?", ButtonType.YES, ButtonType.NO);
            if (confirm.showAndWait().orElse(ButtonType.NO) != ButtonType.YES) return;
        }
        Task<Void> task = new Task<Void>() {
            @Override protected Void call() throws Exception {
                new ReportService().exportProjectsReport(output, ids);
                return null;
            }
        };
        String originalText = btnExport.getText();
        javafx.scene.Node originalGraphic = btnExport.getGraphic();
        ProgressIndicator progress = new ProgressIndicator();
        progress.setPrefSize(16, 16);
        progress.setMaxSize(16, 16);
        btnExport.setGraphic(progress);
        btnExport.setText("Exporting...");
        btnExport.setDisable(true);
        Runnable restore = () -> {
            btnExport.setText(originalText);
            btnExport.setGraphic(originalGraphic);
            btnExport.setDisable(false);
        };
        task.setOnSucceeded(event -> {
            restore.run();
            ButtonType open = new ButtonType("Open PDF");
            Alert alert = new Alert(Alert.AlertType.INFORMATION,
                    "Saved to: " + output.getAbsolutePath(), open, ButtonType.OK);
            alert.setHeaderText("Report exported successfully");
            if (alert.showAndWait().orElse(ButtonType.OK) == open) {
                try {
                    if (!Desktop.isDesktopSupported() || !Desktop.getDesktop().isSupported(Desktop.Action.OPEN))
                        throw new IllegalStateException("PDF opening is not supported.");
                    Desktop.getDesktop().open(output);
                } catch (Exception ex) {
                    new Alert(Alert.AlertType.WARNING, "PDF saved. Open it manually: " + output).showAndWait();
                }
            }
        });
        task.setOnFailed(event -> {
            restore.run();
            Throwable error = task.getException();
            error.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Unable to export report: " + error.getMessage()).showAndWait();
        });
        Thread thread = new Thread(task, "projects-pdf-export");
        thread.setDaemon(true);
        thread.start();
    }
}
