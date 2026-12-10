
package com.energy.pmu.controllers;

import com.energy.pmu.dao.ProjectDAO;
import com.energy.pmu.models.Project;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.Locale;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.paint.Color;

import org.kordamp.ikonli.feather.Feather;
import org.kordamp.ikonli.javafx.FontIcon;
import com.energy.pmu.models.FundingSummary;

public class ProjectWorkspaceController {

    // Navigation Buttons

    @FXML private Button btnBack;
    @FXML private Button btnRefresh;
    @FXML private Button btnEditProject;

    // Project Header

    @FXML private Label lblReference;
    @FXML private Label lblStatus;
    @FXML private Label lblProjectName;
    @FXML private Label lblArea;
    @FXML private Label lblProjectType;
    @FXML private Label lblAreaIcon;
    @FXML private Label lblTypeIcon;

    // Lifecycle Indicator

    @FXML private Label stagePlanning;
    @FXML private Label stageFunding;
    @FXML private Label stageTendering;
    @FXML private Label stageExecution;
    @FXML private Label stageClosed;

    @FXML private Region linePlanning;
    @FXML private Region lineFunding;
    @FXML private Region lineTendering;
    @FXML private Region lineExecution;

    // Financial Cards

    @FXML private Label lblBudgetIcon;
    @FXML private Label lblFundingIcon;
    @FXML private Label lblDisbursementIcon;

    @FXML private Label lblEffectiveBudget;
    @FXML private Label lblApprovedFunding;
    @FXML private Label lblDisbursement;

    // Project Information

    @FXML private Label infoReference;
    @FXML private Label infoName;
    @FXML private Label infoType;
    @FXML private Label infoArea;
    @FXML private Label infoStatus;
    @FXML private Label infoProjectId;
    @FXML private Label infoDescription;

    // Project Timeline

    @FXML private Label lblTimelineIcon;
    @FXML private Label infoStartDate;
    @FXML private Label infoExpectedDate;
    @FXML private Label infoActualDate;
    @FXML private Label infoDuration;

    @FXML private HBox timelineAlert;
    @FXML private Label lblTimelineAlertIcon;
    @FXML private Label lblTimelineAlert;

    // Financial Summary

    @FXML private Label lblFinancialIcon;
    @FXML private Label infoInitialBudget;
    @FXML private Label infoAdjustedBudget;
    @FXML private Label infoCurrency;
    @FXML private Label infoDisbursedAmount;
    @FXML private Label lblFundingPercentage;

    @FXML private ProgressBar fundingProgress;

    @FXML private HBox fundingAlert;
    @FXML private Label lblFundingAlertIcon;
    @FXML private Label lblFundingAlert;

    @FXML private TabPane workspaceTabs;
    @FXML private ConceptNoteController conceptNoteViewController;
    @FXML private BeneficiariesController beneficiariesViewController;
    @FXML private FundingController projectFundingViewController;
    @FXML private TendersController projectTenderViewController;
    @FXML private ActivitiesController projectActivitiesViewController;
    @FXML private DocumentsController projectDocumentsViewController;
    // Data

    private final ProjectDAO projectDAO = new ProjectDAO();

    private Project currentProject;
    private int currentProjectId = -1;

    private final DateTimeFormatter dateFormatter =
            DateTimeFormatter.ofPattern(
                    "dd MMM yyyy", Locale.ENGLISH
            );

    @FXML
    public void initialize() {

        setupIcons();
        setupButtons();

        btnEditProject.setDisable(true);
        btnRefresh.setDisable(true);
        setupTabSizing();
    }

    // =========================================
    // Icons
    // =========================================

    private void setupIcons() {

        btnBack.setGraphic(
                createIcon(Feather.ARROW_LEFT, 14, "#142D49")
        );

        btnRefresh.setGraphic(
                createIcon(Feather.REFRESH_CW, 14, "#142D49")
        );

        btnEditProject.setGraphic(
                createIcon(Feather.EDIT_2, 14, "#FFFFFF")
        );

        lblAreaIcon.setGraphic(
                createIcon(Feather.MAP_PIN, 15, "#64748B")
        );

        lblTypeIcon.setGraphic(
                createIcon(Feather.LAYERS, 15, "#64748B")
        );

        lblBudgetIcon.setGraphic(
        createIcon(Feather.DOLLAR_SIGN, 15, "#168B70")
);

lblFundingIcon.setGraphic(
        createIcon(Feather.BRIEFCASE, 15, "#168B70")
);

lblDisbursementIcon.setGraphic(
        createIcon(Feather.PIE_CHART, 15, "#168B70")
);

lblTimelineIcon.setGraphic(
        createIcon(Feather.CALENDAR, 15, "#168B70")
);

lblFinancialIcon.setGraphic(
        createIcon(Feather.BAR_CHART_2, 15, "#168B70")
);

        lblTimelineAlertIcon.setGraphic(
                createIcon(Feather.ALERT_TRIANGLE, 17, "#B7791F")
        );

        lblFundingAlertIcon.setGraphic(
                createIcon(Feather.ALERT_TRIANGLE, 17, "#B7791F")
        );
    }

    private FontIcon createIcon(
            Feather icon, int size, String color) {

        FontIcon fontIcon = new FontIcon(icon);

        fontIcon.setIconSize(size);
        fontIcon.setIconColor(Color.web(color));

        return fontIcon;
    }

    // =========================================
    // Navigation
    // =========================================

    private void setupButtons() {
        btnEditProject.setOnAction(event -> {

    if (currentProject != null) {

        MainLayoutController.getInstance()
                .openEditProject(
                        currentProject.getProjectId()
                );
    }
});

        btnBack.setOnAction(event -> {

            MainLayoutController.getInstance()
                    .openProjects();
        });

        btnRefresh.setOnAction(event -> {

            if (currentProjectId != -1) {

                loadProject(currentProjectId);
            }
        });
    }

    // =========================================
    // Load Project
    // =========================================

    public void loadProject(int projectId) {

        currentProjectId = projectId;

        try {

            currentProject =
                    projectDAO.getProjectById(projectId);

            if (currentProject == null) {

                btnRefresh.setDisable(false);

                showError(
                        "Project Not Found",
                        "The selected project no longer exists."
                );

                MainLayoutController.getInstance()
                        .openProjects();

                return;
            }

            populateHeader();
            populateProjectInformation();
            populateTimeline();
            populateFinancialInformation();
conceptNoteViewController.loadProject(currentProject);
beneficiariesViewController.loadProject(currentProject);
projectFundingViewController.loadProject(currentProject);
projectTenderViewController.loadProject(currentProject);
projectActivitiesViewController.loadProject(currentProject);
projectDocumentsViewController.loadProject(currentProject);
            updateLifecycle();
updateStatusStyle();
btnRefresh.setDisable(false);
btnEditProject.setDisable(false);
        } catch (SQLException e) {

            e.printStackTrace();

            btnRefresh.setDisable(false);

            showError(
                    "Database Error",
                    "Unable to load project details.\n"
                    + e.getMessage()
            );
        }
        javafx.application.Platform.runLater(
        this::resizeWorkspaceTabs);
    }

    // =========================================
    // Project Header
    // =========================================

    private void populateHeader() {

        lblReference.setText(
                displayText(currentProject.getReference())
        );

        lblProjectName.setText(
                displayText(currentProject.getProjectName())
        );

        lblStatus.setText(
                displayText(currentProject.getStatus())
        );

        lblArea.setText(
                displayText(currentProject.getArea())
        );

        lblProjectType.setText(
                displayText(currentProject.getProjectType())
        );
    }

    // =========================================
    // Project Information
    // =========================================

    private void populateProjectInformation() {

        infoReference.setText(
                displayText(currentProject.getReference())
        );

        infoName.setText(
                displayText(currentProject.getProjectName())
        );

        infoType.setText(
                displayText(currentProject.getProjectType())
        );

        infoArea.setText(
                displayText(currentProject.getArea())
        );

        infoStatus.setText(
                displayText(currentProject.getStatus())
        );

        infoProjectId.setText(
                String.valueOf(currentProject.getProjectId())
        );

        infoDescription.setText(
                displayText(currentProject.getDescription())
        );
    }

    // =========================================
    // Project Timeline
    // =========================================

    private void populateTimeline() {

        LocalDate start =
                currentProject.getStartDate();

        LocalDate expected =
                currentProject.getExpectedCompletionDate();

        LocalDate actual =
                currentProject.getActualCompletionDate();

        infoStartDate.setText(formatDate(start));

        infoExpectedDate.setText(formatDate(expected));

        infoActualDate.setText(formatDate(actual));

        if (start != null && expected != null
                && !expected.isBefore(start)) {

            long days = ChronoUnit.DAYS.between(
                    start, expected
            );

            infoDuration.setText(days + " days");

        } else {

            infoDuration.setText("Not available");
        }

        updateTimelineAlert();
    }

    private void updateTimelineAlert() {

        setVisible(timelineAlert, false);

        LocalDate expected =
                currentProject.getExpectedCompletionDate();

        String status = currentProject.getStatus();

        if (expected == null || isInactive(status)) {
            return;
        }

        if (expected.isBefore(LocalDate.now())) {

            long overdueDays = ChronoUnit.DAYS.between(
                    expected, LocalDate.now()
            );

            lblTimelineAlert.setText(
                    "Project is overdue by "
                    + overdueDays + " days."
            );

            setVisible(timelineAlert, true);
        }
    }

    private boolean isInactive(String status) {

        return "Closed".equals(status)
                || "Cancelled".equals(status)
                || "Rejected".equals(status);
    }

    // =========================================
    // Financial Information
    // =========================================

    
private void populateFinancialInformation()
        throws SQLException {

    String currency =
            currentProject.getBudgetCurrency();

    BigDecimal effectiveBudget =
            currentProject.getEffectiveBudget();

    lblEffectiveBudget.setText(
            formatMoney(effectiveBudget, currency)
    );

    infoInitialBudget.setText(
            formatMoney(
                    currentProject.getInitialEstimatedBudget(),
                    currency
            )
    );

    infoAdjustedBudget.setText(
            formatMoney(
                    currentProject.getAdjustedBudget(),
                    currency
            )
    );

    infoCurrency.setText(displayText(currency));

    // Reset funding information

    lblApprovedFunding.setText("N/A");
    lblDisbursement.setText("N/A");
    infoDisbursedAmount.setText("Not provided");
    lblFundingPercentage.setText("N/A");

    fundingProgress.setProgress(0);

    setVisible(fundingAlert, false);

    // Load funding from database

    FundingSummary funding =
            projectDAO.getProjectFunding(currentProjectId);

    if (funding == null) {

        return;
    }

    String fundingCurrency = funding.getCurrency();

    infoDisbursedAmount.setText(
            formatMoney(
                    funding.getDisbursedAmount(),
                    fundingCurrency
            )
    );

    if (!funding.isApproved()) {

        lblApprovedFunding.setText("Not approved");

        return;
    }

    lblApprovedFunding.setText(
            formatMoney(
                    funding.getFundingAmount(),
                    fundingCurrency
            )
    );

    // Calculate disbursement percentage

    BigDecimal percentage =
            funding.getDisbursementPercentage();

    if (percentage != null) {

        String percentageText =
                percentage.stripTrailingZeros()
                        .toPlainString() + "%";

        lblDisbursement.setText(percentageText);

        lblFundingPercentage.setText(percentageText);

        double progress =
                percentage.doubleValue() / 100.0;

        fundingProgress.setProgress(
                Math.max(0, Math.min(1, progress))
        );
    }

    // Calculate funding gap

    updateFundingAlert(funding);
}


    // =========================================
    // Project Lifecycle
    // =========================================

    private int getLifecycleStage(String status) {

        if (status == null) {
            return -1;
        }

        switch (status) {

            case "Registered":
            case "Concept Note Preparation":
            case "Technical Screening":
                return 0;

            case "Submitted to Funder":
            case "Funding Approved":
                return 1;

            case "Tendering":
            case "Contractor Selected":
                return 2;

            case "Implementation":
            case "Ready for Handover":
                return 3;

            case "Closed":
                return 4;

            case "Rejected":
            case "Cancelled":
            default:
                return -1;
        }
    }

    private void updateLifecycle() {

        int activeStage = getLifecycleStage(
                currentProject.getStatus()
        );

        Label[] stages = {
            stagePlanning,
            stageFunding,
            stageTendering,
            stageExecution,
            stageClosed
        };

        Region[] lines = {
            linePlanning,
            lineFunding,
            lineTendering,
            lineExecution
        };

        for (int i = 0; i < stages.length; i++) {

            Label stage = stages[i];

            stage.getStyleClass().removeAll(
                    "lifecycle-step-active",
                    "lifecycle-step-completed"
            );

            stage.setText(String.valueOf(i + 1));

            if (i < activeStage) {

                stage.getStyleClass().add(
                        "lifecycle-step-completed"
                );

                stage.setText("✓");

            } else if (i == activeStage) {

                stage.getStyleClass().add(
                        "lifecycle-step-active"
                );

                if (activeStage == 4) {
                    stage.setText("✓");
                }
            }
        }

        for (int i = 0; i < lines.length; i++) {

            lines[i].getStyleClass().remove(
                    "lifecycle-line-completed"
            );

            if (i < activeStage) {

                lines[i].getStyleClass().add(
                        "lifecycle-line-completed"
                );
            }
        }
    }

    // =========================================
    // Project Status Colors
    // =========================================

    private void updateStatusStyle() {

        lblStatus.getStyleClass().removeAll(
                "workspace-status-neutral",
                "workspace-status-blue",
                "workspace-status-green",
                "workspace-status-gold",
                "workspace-status-cyan",
                "workspace-status-red"
        );

        String status = currentProject.getStatus();

        String style = "workspace-status-neutral";

        if (status != null) {

            switch (status) {

                case "Concept Note Preparation":
                case "Technical Screening":
                case "Submitted to Funder":

                    style = "workspace-status-blue";
                    break;

                case "Funding Approved":
                case "Closed":

                    style = "workspace-status-green";
                    break;

                case "Tendering":
                case "Contractor Selected":

                    style = "workspace-status-gold";
                    break;

                case "Implementation":
                case "Ready for Handover":

                    style = "workspace-status-cyan";
                    break;

                case "Rejected":
                case "Cancelled":

                    style = "workspace-status-red";
                    break;
            }
        }

        lblStatus.getStyleClass().add(style);
    }

    // =========================================
    // Helper Methods
    // =========================================

    private String displayText(String value) {

        if (value == null || value.trim().isEmpty()) {

            return "Not provided";
        }

        return value;
    }

    private String formatDate(LocalDate date) {

        if (date == null) {

            return "Not provided";
        }

        return date.format(dateFormatter);
    }

    private String formatMoney(
            BigDecimal amount, String currency) {

        if (amount == null) {

            return "Not provided";
        }

        String formatted = String.format(
                Locale.US, "%,.2f", amount
        );

        if (currency != null
                && !currency.trim().isEmpty()) {

            formatted += " " + currency;
        }

        return formatted;
    }

    private void setVisible(
            javafx.scene.Node node, boolean visible) {

        node.setVisible(visible);
        node.setManaged(visible);
    }

    private void showError(String title, String message) {

        Alert alert = new Alert(Alert.AlertType.ERROR);

        alert.setTitle(title);
        alert.setHeaderText(title);
        alert.setContentText(message);

        alert.showAndWait();
    }
    
private void updateFundingAlert(FundingSummary funding) {

    setVisible(fundingAlert, false);

    if (isInactive(currentProject.getStatus())) {

        return;
    }

    BigDecimal budget =
            currentProject.getEffectiveBudget();

    BigDecimal approvedFunding =
            funding.getFundingAmount();

    String budgetCurrency =
            currentProject.getBudgetCurrency();

    String fundingCurrency =
            funding.getCurrency();

    if (budget == null || approvedFunding == null
            || budgetCurrency == null
            || fundingCurrency == null) {

        return;
    }

    // Do not compare different currencies

    if (!budgetCurrency.equals(fundingCurrency)) {

        lblFundingAlert.setText(
                "Funding gap cannot be calculated "
                + "because the currencies are different."
        );

        setVisible(fundingAlert, true);

        return;
    }

    BigDecimal gap =
            budget.subtract(approvedFunding);

    if (gap.compareTo(BigDecimal.ZERO) > 0) {

        lblFundingAlert.setText(
                "Funding gap: "
                + formatMoney(gap, budgetCurrency)
        );

        setVisible(fundingAlert, true);
    }
}
private void setupTabSizing() {

    workspaceTabs.getSelectionModel()
            .selectedItemProperty()
            .addListener((obs, oldTab, newTab) ->
                    javafx.application.Platform.runLater(
                            this::resizeWorkspaceTabs));

    workspaceTabs.widthProperty()
            .addListener((obs, oldWidth, newWidth) ->
                    javafx.application.Platform.runLater(
                            this::resizeWorkspaceTabs));

    javafx.application.Platform.runLater(
            this::resizeWorkspaceTabs);
}

private void resizeWorkspaceTabs() {

    Tab selected =
            workspaceTabs.getSelectionModel()
                    .getSelectedItem();

    if (selected == null
            || !(selected.getContent() instanceof Region)) {
        return;
    }

    workspaceTabs.applyCss();

    Region content = (Region) selected.getContent();

    double width = workspaceTabs.getWidth();

    if (width <= 0) {
        return;
    }

    javafx.scene.Node header =
            workspaceTabs.lookup(".tab-header-area");

    double headerHeight = header == null
            ? 50
            : header.getLayoutBounds().getHeight();

    if (headerHeight <= 0) {
        headerHeight = 50;
    }

    double height = Math.ceil(
            content.prefHeight(width)
            + headerHeight
            + workspaceTabs.getInsets().getTop()
            + workspaceTabs.getInsets().getBottom()
            + 4);

    workspaceTabs.setMinHeight(height);
    workspaceTabs.setPrefHeight(height);
    workspaceTabs.setMaxHeight(height);
}
}
