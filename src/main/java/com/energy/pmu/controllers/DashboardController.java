package com.energy.pmu.controllers;

import javafx.fxml.FXML;
import javafx.animation.*;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.scene.Node;
import javafx.util.Duration;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.paint.Color;
import org.kordamp.ikonli.javafx.FontIcon;
import org.kordamp.ikonli.feather.Feather;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.XYChart;
import javafx.scene.shape.Arc;
import com.energy.pmu.dao.DashboardDAO;
import java.sql.SQLException;
import java.util.Map;
import javafx.scene.control.ComboBox;
import com.energy.pmu.models.ProjectSummary;
import javafx.scene.control.TableView;
import javafx.scene.control.TableColumn;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.scene.control.TableCell;
import javafx.scene.layout.VBox;
import javafx.scene.Cursor;
import javafx.scene.layout.HBox;
public class DashboardController {

    @FXML private Label lblWelcome;
    @FXML private Button btnNewProject;
@FXML private Label lblTotalProjectsIcon;
@FXML private Label lblTotalProjects;
@FXML private Label lblActiveProjectsIcon;
@FXML private Label lblActiveProjects;

@FXML private Label lblCompletedIcon;
@FXML private Label lblCompleted;

@FXML private Label lblPendingTendersIcon;
@FXML private Label lblPendingTenders;
@FXML private BarChart<String, Number> chartProjectStatus;
@FXML private Arc arcFundingProgress;
@FXML private Label lblFundingPercentage;
@FXML private Label lblOverdueIcon;
@FXML private Label lblOverdueArrow;

@FXML private Label lblTenderAlertIcon;
@FXML private Label lblTenderAlertArrow;

@FXML private Label lblFundingAlertIcon;
@FXML private Label lblFundingAlertArrow;
@FXML private ComboBox<String> cmbFundingCurrency;
@FXML private TableView<ProjectSummary> tblRecentProjects;

@FXML private TableColumn<ProjectSummary, String> colReference;
@FXML private TableColumn<ProjectSummary, String> colProjectName;
@FXML private TableColumn<ProjectSummary, String> colArea;
@FXML private TableColumn<ProjectSummary, String> colBudget;
@FXML private TableColumn<ProjectSummary, String> colStatus;
@FXML private Label lblOverdueCount;
@FXML private Label lblTenderAlertCount;
@FXML private Label lblFundingAlertCount;
@FXML private Button btnViewAllProjects;
@FXML private VBox cardTotalProjects;
@FXML private VBox cardActiveProjects;
@FXML private VBox cardCompletedProjects;
@FXML private VBox cardPendingTenders;
@FXML private HBox rowOverdueProjects;
@FXML private HBox rowFundingGaps;
@FXML private HBox rowTenderDeadlines;
@FXML private Button btnViewAllAlerts;

private final DashboardDAO dashboardDAO = new DashboardDAO();
    private Timeline fundingAnimation;
    @FXML
private void initialize() {

    // New Project Button
    FontIcon plusIcon = new FontIcon(Feather.PLUS);
    plusIcon.setIconSize(18);
    plusIcon.setIconColor(Color.WHITE);

    btnNewProject.setGraphic(plusIcon);
    btnNewProject.setGraphicTextGap(8);

    // KPI Cards Icons
    setKpiIcon(lblTotalProjectsIcon,
            Feather.FOLDER, "#2563EB");

    setKpiIcon(lblActiveProjectsIcon,
            Feather.ACTIVITY, "#168B70");

    setKpiIcon(lblCompletedIcon,
            Feather.CHECK_CIRCLE, "#168B70");

    setKpiIcon(lblPendingTendersIcon,
            Feather.FILE_TEXT, "#B88719");

    // Initial Values
    lblTotalProjects.setText("0");
    lblActiveProjects.setText("0");
    lblCompleted.setText("0");
    lblPendingTenders.setText("0");
    chartProjectStatus.setAnimated(true);
    loadProjectStatusChart();
   cmbFundingCurrency.getItems().setAll("ILS", "USD", "EUR");

cmbFundingCurrency.setValue("ILS");

cmbFundingCurrency.setOnAction(e -> loadFundingData());

loadFundingData();
    setAlertIcon(lblOverdueIcon, Feather.CLOCK,
             "#DC2626", 20);

setAlertIcon(lblTenderAlertIcon, Feather.CALENDAR,
             "#A16207", 20);

setAlertIcon(lblFundingAlertIcon, Feather.DOLLAR_SIGN,
             "#2563EB", 20);

setAlertIcon(lblOverdueArrow, Feather.CHEVRON_RIGHT,
             "#64748B", 18);

setAlertIcon(lblTenderAlertArrow, Feather.CHEVRON_RIGHT,
             "#64748B", 18);

setAlertIcon(lblFundingAlertArrow, Feather.CHEVRON_RIGHT,
             "#64748B", 18);
loadDashboardData();
loadRecentProjects();
styleStatusColumn();
loadSmartAlerts();
btnViewAllProjects.setOnAction(event -> {
    MainLayoutController.getInstance().openProjects();
});
setupKpiActions();
setupAlertActions();
    setupAnimations();
btnNewProject.setOnAction(event -> {
    MainLayoutController.getInstance().openNewProject();
   
});
}
    private void setKpiIcon(Label label, Feather icon, String color) {

    FontIcon fontIcon = new FontIcon(icon);
    fontIcon.setIconSize(22);
    fontIcon.setIconColor(Color.web(color));

    label.setGraphic(fontIcon);
}
    private void loadProjectStatusChart() {

    try {
        Map<String, Integer> counts =
                dashboardDAO.getProjectStatusCounts();

        XYChart.Series<String, Number> series =
                new XYChart.Series<>();

        for (Map.Entry<String, Integer> entry : counts.entrySet()) {

            series.getData().add(
                new XYChart.Data<>(
                    entry.getKey(),
                    entry.getValue()
                )
            );
        }

        chartProjectStatus.getData().clear();
        chartProjectStatus.getData().add(series);

    } catch (SQLException e) {
        chartProjectStatus.getData().clear();
        e.printStackTrace();
    }
}
    private void updateFundingChart(double percentage) {
        double target = Math.max(0, Math.min(100, percentage));
        if (fundingAnimation != null) fundingAnimation.stop();
        SimpleDoubleProperty value = new SimpleDoubleProperty(0);
        arcFundingProgress.setLength(0);
        arcFundingProgress.setVisible(false);
        lblFundingPercentage.setText("0%");
        value.addListener((obs, oldValue, newValue) -> {
            double current = newValue.doubleValue();
            arcFundingProgress.setLength(-current * 3.6);
            arcFundingProgress.setVisible(current > 0);
            lblFundingPercentage.setText(String.format("%.0f%%", current));
        });
        fundingAnimation = new Timeline(new KeyFrame(Duration.millis(850),
                new KeyValue(value, target, Interpolator.EASE_BOTH)));
        fundingAnimation.play();
    }

    private void setAlertIcon(Label label, Feather icon,
                          String color, int size) {
    FontIcon fontIcon = new FontIcon(icon);
    fontIcon.setIconSize(size);
    fontIcon.setIconColor(
        javafx.scene.paint.Color.web(color)
    );
    label.setGraphic(fontIcon);
}
   private void loadDashboardData() {
    try {
        int total = dashboardDAO.getTotalProjects();

        int active = dashboardDAO.getActiveProjects();

        int completed = dashboardDAO.getCompletedProjects();

        int pending = dashboardDAO.getPendingTenders();
        animateCount(lblTotalProjects, total);
        animateCount(lblActiveProjects, active);
        animateCount(lblCompleted, completed);
        animateCount(lblPendingTenders, pending);

    } catch (SQLException e) {
        lblTotalProjects.setText("—");
        lblActiveProjects.setText("—");
        lblCompleted.setText("—");
        lblPendingTenders.setText("—");

        e.printStackTrace();
    }
}
   private void loadFundingData() {
    if (fundingAnimation != null) fundingAnimation.stop();

    try {
        String currency = cmbFundingCurrency.getValue();

        double percentage =
                dashboardDAO.getFundingPercentage(currency);

        if (Double.isNaN(percentage)) {
            arcFundingProgress.setVisible(false);
            lblFundingPercentage.setText("N/A");
        } else {
            updateFundingChart(percentage);
        }

    } catch (SQLException e) {
        arcFundingProgress.setVisible(false);
        lblFundingPercentage.setText("—");
        e.printStackTrace();
    }
}
   private void loadRecentProjects() {
       tblRecentProjects.setFixedCellSize(46);

tblRecentProjects.setMinHeight(280);
tblRecentProjects.setPrefHeight(280);
tblRecentProjects.setMaxHeight(280);

tblRecentProjects.setColumnResizePolicy(
    TableView.CONSTRAINED_RESIZE_POLICY
);

colStatus.setMinWidth(200);
colStatus.setPrefWidth(220);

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

    try {
        tblRecentProjects.setItems(
            FXCollections.observableArrayList(
                dashboardDAO.getRecentProjects()
            )
        );

    } catch (SQLException e) {
        e.printStackTrace();
    }
}
   private void styleStatusColumn() {

    colStatus.setCellFactory(column -> new TableCell<ProjectSummary, String>() {

        @Override
        protected void updateItem(String status, boolean empty) {
            super.updateItem(status, empty);

            setText(null);
            setGraphic(null);

            if (empty || status == null) {
                return;
            }

            Label badge = new Label(status);

            String background;
            String color;

            switch (status) {

                case "Registered":
                    background = "#F1F5F9";
                    color = "#64748B";
                    break;

                case "Concept Note Preparation":
                case "Technical Screening":
                case "Submitted to Funder":
                    background = "#DBEAFE";
                    color = "#1D4ED8";
                    break;

                case "Funding Approved":
                case "Closed":
                    background = "#DCFCE7";
                    color = "#168B70";
                    break;

                case "Tendering":
                case "Contractor Selected":
                    background = "#FEF3C7";
                    color = "#A16207";
                    break;

                case "Implementation":
                case "Ready for Handover":
                    background = "#E0F2FE";
                    color = "#0369A1";
                    break;

                case "Rejected":
                case "Cancelled":
                    background = "#FEE2E2";
                    color = "#DC2626";
                    break;

                default:
                    background = "#F1F5F9";
                    color = "#64748B";
            }

            badge.setStyle(
                "-fx-background-color: " + background + ";" +
                "-fx-text-fill: " + color + ";" +
                "-fx-background-radius: 20;" +
                "-fx-padding: 5 10 5 10;" +
                "-fx-font-size: 11px;" +
                "-fx-font-weight: bold;"
            );

            setGraphic(badge);
        }
    });
}
   private void styleAlertCount(Label label, String background,
                             String color) {

    label.setStyle(
        "-fx-background-color: " + background + ";" +
        "-fx-text-fill: " + color + ";" +
        "-fx-background-radius: 50;" +
        "-fx-font-size: 13px;" +
        "-fx-font-weight: bold;"
    );
}
   private void loadSmartAlerts() {

    styleAlertCount(lblOverdueCount,
            "#FEE2E2", "#DC2626");

    styleAlertCount(lblTenderAlertCount,
            "#FEF3C7", "#A16207");

    styleAlertCount(lblFundingAlertCount,
            "#DBEAFE", "#2563EB");

    try {

        lblOverdueCount.setText(
            String.valueOf(dashboardDAO.getOverdueProjects())
        );

        lblTenderAlertCount.setText(
            String.valueOf(dashboardDAO.getUpcomingTenderDeadlines())
        );

        lblFundingAlertCount.setText(
            String.valueOf(dashboardDAO.getFundingGaps())
        );

    } catch (SQLException e) {

        lblOverdueCount.setText("—");
        lblTenderAlertCount.setText("—");
        lblFundingAlertCount.setText("—");

        e.printStackTrace();
    }
}
  private void setupKpiActions() {

    cardTotalProjects.setCursor(Cursor.HAND);
    cardActiveProjects.setCursor(Cursor.HAND);
    cardCompletedProjects.setCursor(Cursor.HAND);
    cardPendingTenders.setCursor(Cursor.HAND);

    cardTotalProjects.setOnMouseClicked(event -> {

        MainLayoutController.getInstance()
                .openFilteredProjects("All Statuses");
    });

    cardActiveProjects.setOnMouseClicked(event -> {

        MainLayoutController.getInstance()
                .openFilteredProjects("Active Projects");
    });

    cardCompletedProjects.setOnMouseClicked(event -> {

        MainLayoutController.getInstance()
                .openFilteredProjects("Completed Projects");
    });

    cardPendingTenders.setOnMouseClicked(event -> {

        MainLayoutController.getInstance()
                .openFilteredTenders("Pending Tenders");
    });
}
   private void setupAlertActions() {

    rowOverdueProjects.setCursor(Cursor.HAND);
    rowFundingGaps.setCursor(Cursor.HAND);
    rowTenderDeadlines.setCursor(Cursor.HAND);
    btnViewAllAlerts.setCursor(Cursor.HAND);

    rowOverdueProjects.setOnMouseClicked(event -> {

        MainLayoutController.getInstance()
                .openFilteredProjects("Overdue Projects");
    });

    rowFundingGaps.setOnMouseClicked(event -> {

        MainLayoutController.getInstance()
                .openFilteredProjects("Funding Gaps");
    });

    rowTenderDeadlines.setOnMouseClicked(event -> {

        MainLayoutController.getInstance()
                .openFilteredTenders("Upcoming Deadlines");
    });

    btnViewAllAlerts.setOnAction(event -> {

        MainLayoutController.getInstance()
                .openNotifications();
    });
}
  
    private void animateCount(Label label, int target) {
        SimpleDoubleProperty value = new SimpleDoubleProperty(0);
        label.setText("0");
        value.addListener((obs, oldValue, newValue) ->
                label.setText(String.valueOf(Math.round(newValue.doubleValue()))));
        Timeline animation = new Timeline(new KeyFrame(Duration.millis(650),
                new KeyValue(value, target, Interpolator.EASE_OUT)));
        animation.play();
    }

    private void setupAnimations() {
        for (VBox card : new VBox[]{cardTotalProjects, cardActiveProjects,
                cardCompletedProjects, cardPendingTenders}) {
            addHoverAnimation(card);
            FadeTransition fade = new FadeTransition(Duration.millis(450), card);
            fade.setFromValue(0.35);
            fade.setToValue(1);
            fade.play();
        }
    }

    private void addHoverAnimation(Node card) {
        TranslateTransition movement = new TranslateTransition(Duration.millis(160), card);
        movement.setInterpolator(Interpolator.EASE_BOTH);
        card.setOnMouseEntered(event -> {
            movement.stop();
            movement.setToY(-3);
            movement.playFromStart();
        });
        card.setOnMouseExited(event -> {
            movement.stop();
            movement.setToY(0);
            movement.playFromStart();
        });
    }
}