package com.energy.pmu.controllers;

import com.energy.pmu.dao.ReportsDAO;
import com.energy.pmu.models.Project;
import com.energy.pmu.models.Funding;

import javafx.fxml.FXML;
import com.energy.pmu.services.ReportService;
import javafx.concurrent.Task;
import javafx.stage.FileChooser;
import java.io.File;
import java.awt.Desktop;
import java.nio.file.Files;
import javafx.scene.control.*;
import javafx.scene.chart.*;
import javafx.scene.paint.Color;
import javafx.collections.FXCollections;

import org.kordamp.ikonli.javafx.FontIcon;
import org.kordamp.ikonli.feather.Feather;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.sql.SQLException;
import java.util.*;
import java.util.stream.Collectors;

public class ReportsController {

    @FXML private ComboBox<String> cmbArea;
    @FXML private ComboBox<String> cmbSector;
    @FXML private ComboBox<String> cmbStatus;
    @FXML private ComboBox<String> cmbCurrency;

    @FXML private Button btnReset;
    @FXML private Button btnGenerateReport;
    @FXML private Button btnViewOverdue;
    @FXML private Button btnViewGaps;
    @FXML private Button btnExportOverview;
    @FXML private Button btnPreviewOverview;
    @FXML private Button btnExportFinancial;
    @FXML private Button btnExportPortfolio;

    @FXML private Label lblBudgetIcon;
    @FXML private Label lblFundingIcon;
    @FXML private Label lblDisbursementIcon;
    @FXML private Label lblGapIcon;

    @FXML private Label lblPortfolioBudget;
    @FXML private Label lblApprovedFunding;
    @FXML private Label lblDisbursementRate;
    @FXML private Label lblFundingGap;

    @FXML private Label lblOverdueCount;
    @FXML private Label lblGapCount;

    @FXML private Label lblOverviewReportIcon;
    @FXML private Label lblFinancialReportIcon;
    @FXML private Label lblPortfolioReportIcon;

    @FXML private BarChart<String, Number> chartFinancial;
    @FXML private PieChart chartSectors;
    @FXML private BarChart<String, Number> chartLifecycle;
    @FXML private BarChart<Number, String> chartAreas;

    private final ReportsDAO reportsDAO = new ReportsDAO();

    private List<Project> currentProjects =
            new ArrayList<>();

    private List<Funding> currentFunding =
            new ArrayList<>();

    @FXML private TabPane reportTabs;

    private boolean loading = false;
    @FXML private ComboBox<String> cmbReportType;
    @FXML private Label lblReportDescription, lblMatchCount, lblBuilderStatus;
    @FXML private TableView<Project> tblReportPreview;
    @FXML private TableColumn<Project, String> colProjectName, colArea, colStatus, colBudget;

    // Size the tab pane to the selected content, not the tallest tab.
    private void setupTabSizing() {
        reportTabs.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldTab, newTab) -> javafx.application.Platform.runLater(this::resizeReportTabs));
        reportTabs.widthProperty().addListener(
                (obs, oldWidth, newWidth) -> javafx.application.Platform.runLater(this::resizeReportTabs));
        javafx.application.Platform.runLater(this::resizeReportTabs);
    }

    private void resizeReportTabs() {
        Tab selected = reportTabs.getSelectionModel().getSelectedItem();
        if (selected == null || !(selected.getContent() instanceof javafx.scene.layout.Region)) return;
        reportTabs.applyCss();
        javafx.scene.layout.Region content = (javafx.scene.layout.Region) selected.getContent();
        double width = reportTabs.getWidth();
        if (width <= 0) return;
        javafx.scene.Node header = reportTabs.lookup(".tab-header-area");
        double headerHeight = header == null ? 50 : header.getLayoutBounds().getHeight();
        if (headerHeight <= 0) headerHeight = 50;
        double height = Math.ceil(content.prefHeight(width) + headerHeight
                + reportTabs.getInsets().getTop() + reportTabs.getInsets().getBottom() + 4);
        reportTabs.setMinHeight(height);
        reportTabs.setPrefHeight(height);
        reportTabs.setMaxHeight(height);
    }

    private void setupBuilder() {
        cmbReportType.getItems().setAll("Projects Overview", "Financial Performance", "Project Status Report");
        cmbReportType.setValue("Projects Overview");
        colProjectName.setCellValueFactory(c -> new javafx.beans.property.ReadOnlyStringWrapper(display(c.getValue().getProjectName())));
        colArea.setCellValueFactory(c -> new javafx.beans.property.ReadOnlyStringWrapper(display(c.getValue().getArea())));
        colStatus.setCellValueFactory(c -> new javafx.beans.property.ReadOnlyStringWrapper(display(c.getValue().getStatus())));
        colBudget.setCellValueFactory(c -> new javafx.beans.property.ReadOnlyStringWrapper(c.getValue().getEffectiveBudget() == null ? "N/A" : formatMoney(c.getValue().getEffectiveBudget(), c.getValue().getBudgetCurrency())));
        tblReportPreview.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        cmbReportType.valueProperty().addListener((obs, before, after) -> updateBuilder());
        reportTabs.getSelectionModel().selectedItemProperty().addListener((obs, before, after) -> {
            if (after != null && "Analytics".equals(after.getText()) && "All Currencies".equals(cmbCurrency.getValue())) cmbCurrency.setValue("ILS");
        });
    }
    private boolean reportBusy = false;
    private List<Project> getReportProjects() {
        if ("All Currencies".equals(cmbCurrency.getValue()) && "Financial Performance".equals(cmbReportType.getValue())) return Collections.emptyList();
        if (!"Financial Performance".equals(cmbReportType.getValue())) {
            String currency = cmbCurrency.getValue();
            return currentProjects.stream()
                    .filter(p -> "All Currencies".equals(currency) || Objects.equals(currency, p.getBudgetCurrency()))
                    .collect(Collectors.toList());
        }
        String currency = cmbCurrency.getValue();
        Set<Integer> fundedIds = currentFunding.stream()
                .filter(f -> "Approved".equals(f.getFundingStatus()))
                .filter(f -> Objects.equals(currency, f.getCurrency()))
                .map(f -> f.getProject().getProjectId())
                .collect(Collectors.toSet());
        return currentProjects.stream()
                .filter(p -> Objects.equals(currency, p.getBudgetCurrency())
                        || fundedIds.contains(p.getProjectId()))
                .collect(Collectors.toList());
    }

    private void updateBuilder() {
        boolean overview = "Projects Overview".equals(cmbReportType.getValue());
        boolean financial = "Financial Performance".equals(cmbReportType.getValue());
        boolean supported = overview || financial || "Project Status Report".equals(cmbReportType.getValue());
        boolean validCurrency = !financial || !"All Currencies".equals(cmbCurrency.getValue());
        List<Project> projects = getReportProjects();
        lblReportDescription.setText(overview ? "Project information, budgets and current status."
                : financial ? "Funding, disbursements and funding gaps."
                : "Project stages, schedules and latest progress indicators.");
        lblMatchCount.setText(projects.size() + " matching projects");
        tblReportPreview.getItems().setAll(projects);
        lblBuilderStatus.setText(reportBusy ? "Generating report..."
                : !supported ? "PDF template integration pending."
                : !validCurrency ? "Select ILS, USD or EUR for the financial report."
                : projects.isEmpty() ? "No projects match the selected filters."
                : financial ? "Ready to generate a report in " + cmbCurrency.getValue() + "."
                : "Ready to generate a report.");
        btnPreviewOverview.setDisable(!supported || !validCurrency || reportBusy || projects.isEmpty());
        btnExportOverview.setDisable(!supported || !validCurrency || reportBusy || projects.isEmpty());
    }

    @FXML
    private void initialize() {

        setupIcons();
        setupFilters();
        setupActions();
        setupBuilder();
        refreshAnalytics();
        setupTabSizing();
    }

    // ==============================
    // ICONS
    // ==============================

    private void setupIcons() {

        setIcon(lblBudgetIcon,
                Feather.DOLLAR_SIGN, "#2563EB");

        setIcon(lblFundingIcon,
                Feather.CREDIT_CARD, "#168B70");

        setIcon(lblDisbursementIcon,
                Feather.TRENDING_UP, "#0891B2");

        setIcon(lblGapIcon,
                Feather.ALERT_TRIANGLE, "#A16207");

        setIcon(lblOverviewReportIcon,
                Feather.FILE_TEXT, "#168B70");

        setIcon(lblFinancialReportIcon,
                Feather.BAR_CHART_2, "#2563EB");

        setIcon(lblPortfolioReportIcon,
                Feather.PIE_CHART, "#A16207");
    }

    private void setIcon(
            Label label, Feather icon, String color) {

        FontIcon fontIcon = new FontIcon(icon);

        fontIcon.setIconSize(18);
        fontIcon.setIconColor(Color.web(color));

        label.setGraphic(fontIcon);
    }

    // ==============================
    // FILTERS
    // ==============================

    private void setupFilters() {

        loading = true;

        try {

            cmbArea.getItems().setAll("All Areas");

            cmbArea.getItems().addAll(
                    reportsDAO.getAreas());

            cmbSector.getItems().setAll("All Sectors");

            cmbSector.getItems().addAll(
                    reportsDAO.getSectors());

            cmbStatus.getItems().setAll(
                    "All Statuses",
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

            cmbCurrency.getItems().setAll(
                    "All Currencies", "ILS", "USD", "EUR"
            );

            cmbArea.setValue("All Areas");
            cmbSector.setValue("All Sectors");
            cmbStatus.setValue("All Statuses");
            cmbCurrency.setValue("All Currencies");

        } catch (SQLException e) {

            showError(e);

        } finally {

            loading = false;
        }

        cmbArea.valueProperty().addListener(
                (obs, oldValue, newValue) ->
                        refreshAnalytics());

        cmbSector.valueProperty().addListener(
                (obs, oldValue, newValue) ->
                        refreshAnalytics());

        cmbStatus.valueProperty().addListener(
                (obs, oldValue, newValue) ->
                        refreshAnalytics());

        cmbCurrency.valueProperty().addListener(
                (obs, oldValue, newValue) -> {
                    if ("All Currencies".equals(newValue) && reportTabs.getSelectionModel().getSelectedItem() != null && "Analytics".equals(reportTabs.getSelectionModel().getSelectedItem().getText())) {
                        cmbCurrency.setValue("ILS");
                    } else refreshAnalytics();
                });
    }

    private void resetFilters() {

        loading = true;

        cmbArea.setValue("All Areas");
        cmbSector.setValue("All Sectors");
        cmbStatus.setValue("All Statuses");
        cmbCurrency.setValue(reportTabs.getSelectionModel().getSelectedItem() != null && "Analytics".equals(reportTabs.getSelectionModel().getSelectedItem().getText()) ? "ILS" : "All Currencies");

        loading = false;

        refreshAnalytics();
    }

    // ==============================
    // LOAD ANALYTICS
    // ==============================

    private void refreshAnalytics() {

        if (loading) {
            return;
        }

        try {

            currentProjects =
                    reportsDAO.getFilteredProjects(
                            cmbArea.getValue(),
                            cmbSector.getValue(),
                            cmbStatus.getValue()
                    );

            List<Integer> projectIds =
                    currentProjects.stream()
                            .map(Project::getProjectId)
                            .collect(Collectors.toList());

            currentFunding =
                    reportsDAO.getProjectFunding(projectIds);

            updateFinancialKPIs();
            updateFinancialChart();
            updateSectorChart();
            updateLifecycleChart();
            updateAreaChart();
            updateManagementAttention();
            updateBuilder();

        } catch (SQLException e) {

            showError(e);
        }
    }

    // ==============================
    // FINANCIAL KPIs
    // ==============================

    private String analyticsCurrency() {
        return "All Currencies".equals(cmbCurrency.getValue()) ? "ILS" : cmbCurrency.getValue();
    }

    private void updateFinancialKPIs() {

        String currency = analyticsCurrency();

        BigDecimal budget = BigDecimal.ZERO;
        BigDecimal approved = BigDecimal.ZERO;
        BigDecimal committed = BigDecimal.ZERO;
        BigDecimal disbursed = BigDecimal.ZERO;
        BigDecimal gap = BigDecimal.ZERO;

        for (Project project : currentProjects) {

            if (Objects.equals(
                    currency, project.getBudgetCurrency())) {

                budget = budget.add(
                        safe(project.getEffectiveBudget()));
            }
        }

        for (Funding funding : currentFunding) {

            if (!"Approved".equals(
                    funding.getFundingStatus())) {

                continue;
            }

            if (!Objects.equals(
                    currency, funding.getCurrency())) {

                continue;
            }

            approved = approved.add(
                    safe(funding.getFundingAmount()));

            committed = committed.add(
                    safe(funding.getCommittedAmount()));

            disbursed = disbursed.add(
                    safe(funding.getDisbursedAmount()));

            Project project = funding.getProject();

            if (isActive(project)
                    && Objects.equals(
                            currency,
                            project.getBudgetCurrency())
                    && project.getEffectiveBudget() != null
                    && funding.getFundingAmount() != null) {

                BigDecimal difference =
                        project.getEffectiveBudget()
                                .subtract(
                                        funding.getFundingAmount());

                if (difference.signum() > 0) {

                    gap = gap.add(difference);
                }
            }
        }

        lblPortfolioBudget.setText(
                formatMoney(budget, currency));

        lblApprovedFunding.setText(
                formatMoney(approved, currency));

        lblFundingGap.setText(
                formatMoney(gap, currency));

        if (committed.signum() > 0) {

            BigDecimal percentage =
                    disbursed.multiply(
                            BigDecimal.valueOf(100))
                            .divide(
                                    committed,
                                    1,
                                    RoundingMode.HALF_UP);

            lblDisbursementRate.setText(
                    percentage.toPlainString() + "%");

        } else {

            lblDisbursementRate.setText("N/A");
        }
    }

    // ==============================
    // FINANCIAL CHART
    // ==============================

    private void updateFinancialChart() {

        String currency = analyticsCurrency();

        Map<String, BigDecimal> budgets =
                new TreeMap<>();

        Map<String, BigDecimal> fundingAmounts =
                new TreeMap<>();

        Map<String, BigDecimal> disbursements =
                new TreeMap<>();

        for (Project project : currentProjects) {

            if (Objects.equals(
                    currency, project.getBudgetCurrency())) {

                budgets.merge(
                        display(project.getArea()),
                        safe(project.getEffectiveBudget()),
                        BigDecimal::add
                );
            }
        }

        for (Funding funding : currentFunding) {

            if ("Approved".equals(
                    funding.getFundingStatus())
                    && Objects.equals(
                            currency, funding.getCurrency())) {

                String area =
                        display(funding.getProject().getArea());

                fundingAmounts.merge(
                        area,
                        safe(funding.getFundingAmount()),
                        BigDecimal::add
                );

                disbursements.merge(
                        area,
                        safe(funding.getDisbursedAmount()),
                        BigDecimal::add
                );
            }
        }

        Set<String> areas = new TreeSet<>();

        areas.addAll(budgets.keySet());
        areas.addAll(fundingAmounts.keySet());
        areas.addAll(disbursements.keySet());

        XYChart.Series<String, Number> budgetSeries =
                new XYChart.Series<>();

        XYChart.Series<String, Number> fundingSeries =
                new XYChart.Series<>();

        XYChart.Series<String, Number> disbursedSeries =
                new XYChart.Series<>();

        budgetSeries.setName("Budget");
        fundingSeries.setName("Funding");
        disbursedSeries.setName("Disbursed");

        for (String area : areas) {

            budgetSeries.getData().add(
                    new XYChart.Data<>(
                            area,
                            budgets.getOrDefault(
                                    area, BigDecimal.ZERO)));

            fundingSeries.getData().add(
                    new XYChart.Data<>(
                            area,
                            fundingAmounts.getOrDefault(
                                    area, BigDecimal.ZERO)));

            disbursedSeries.getData().add(
                    new XYChart.Data<>(
                            area,
                            disbursements.getOrDefault(
                                    area, BigDecimal.ZERO)));
        }

        chartFinancial.getYAxis().setLabel(currency);

        chartFinancial.getData().setAll(
                budgetSeries,
                fundingSeries,
                disbursedSeries
        );
    }

    // ==============================
    // SECTOR DISTRIBUTION
    // ==============================

    private void updateSectorChart() {

        Map<String, Integer> sectors =
                new TreeMap<>();

        for (Project project : currentProjects) {

            sectors.merge(
                    display(project.getProjectType()),
                    1,
                    Integer::sum
            );
        }

        List<PieChart.Data> data =
                new ArrayList<>();

        sectors.forEach((sector, count) -> {

            data.add(
                    new PieChart.Data(sector, count));
        });

        chartSectors.setData(
                FXCollections.observableArrayList(data));

        for (PieChart.Data item : chartSectors.getData()) {

            Tooltip tooltip = new Tooltip(
                    item.getName() + ": "
                    + (int) item.getPieValue()
                    + " projects"
            );

            if (item.getNode() != null) {

                Tooltip.install(
                        item.getNode(), tooltip);
            }
        }
    }

    // ==============================
    // PROJECT LIFECYCLE
    // ==============================

    private void updateLifecycleChart() {

        Map<String, Integer> stages =
                new LinkedHashMap<>();

        stages.put("Planning", 0);
        stages.put("Funding", 0);
        stages.put("Tendering", 0);
        stages.put("Execution", 0);
        stages.put("Closed", 0);
        stages.put("Inactive", 0);

        for (Project project : currentProjects) {

            stages.merge(
                    getLifecycleStage(project.getStatus()),
                    1,
                    Integer::sum
            );
        }

        XYChart.Series<String, Number> series =
                new XYChart.Series<>();

        stages.forEach((stage, count) -> {

            series.getData().add(
                    new XYChart.Data<>(stage, count));
        });

        chartLifecycle.getData().setAll(series);

        NumberAxis axis =
                (NumberAxis) chartLifecycle.getYAxis();

        axis.setAutoRanging(false);
        axis.setLowerBound(0);

        int maximum = stages.values().stream()
                .mapToInt(Integer::intValue)
                .max().orElse(0);

        int tick = Math.max(
                1, (int) Math.ceil(maximum / 5.0));

        axis.setTickUnit(tick);
        axis.setUpperBound(
                Math.max(tick,
                        Math.ceil(maximum / (double) tick)
                        * tick));
    }

    private String getLifecycleStage(String status) {

        if (status == null) {
            return "Inactive";
        }

        switch (status) {

            case "Registered":
            case "Concept Note Preparation":
            case "Technical Screening":
                return "Planning";

            case "Submitted to Funder":
            case "Funding Approved":
                return "Funding";

            case "Tendering":
            case "Contractor Selected":
                return "Tendering";

            case "Implementation":
            case "Ready for Handover":
                return "Execution";

            case "Closed":
                return "Closed";

            default:
                return "Inactive";
        }
    }

    // ==============================
    // REGIONAL DISTRIBUTION
    // ==============================

    private void updateAreaChart() {

        Map<String, Integer> areas =
                new TreeMap<>();

        for (Project project : currentProjects) {

            areas.merge(
                    display(project.getArea()),
                    1,
                    Integer::sum
            );
        }

        XYChart.Series<Number, String> series =
                new XYChart.Series<>();

        areas.forEach((area, count) -> {

            series.getData().add(
                    new XYChart.Data<>(count, area));
        });

        chartAreas.getData().setAll(series);

        NumberAxis axis =
                (NumberAxis) chartAreas.getXAxis();

        axis.setAutoRanging(false);
        axis.setLowerBound(0);

        int maximum = areas.values().stream()
                .mapToInt(Integer::intValue)
                .max().orElse(0);

        int tick = Math.max(
                1, (int) Math.ceil(maximum / 5.0));

        axis.setTickUnit(tick);
        axis.setUpperBound(
                Math.max(tick,
                        Math.ceil(maximum / (double) tick)
                        * tick));
    }

    // ==============================
    // MANAGEMENT ATTENTION
    // ==============================

    private void updateManagementAttention() {

        long overdue = currentProjects.stream()
                .filter(this::isActive)
                .filter(project ->
                        project.getExpectedCompletionDate()
                                != null)
                .filter(project ->
                        project.getExpectedCompletionDate()
                                .isBefore(LocalDate.now()))
                .count();

        Set<Integer> gapProjects = new HashSet<>();

        for (Funding funding : currentFunding) {

            Project project = funding.getProject();

            if (isActive(project)
                    && "Approved".equals(
                            funding.getFundingStatus())
                    && project.getBudgetCurrency() != null
                    && Objects.equals(
                            project.getBudgetCurrency(),
                            funding.getCurrency())
                    && project.getEffectiveBudget() != null
                    && funding.getFundingAmount() != null
                    && project.getEffectiveBudget()
                            .compareTo(
                                    funding.getFundingAmount()) > 0) {

                gapProjects.add(project.getProjectId());
            }
        }

        lblOverdueCount.setText(
                String.valueOf(overdue));

        lblGapCount.setText(
                String.valueOf(gapProjects.size()));
    }

    // ==============================
    // BUTTON ACTIONS
    // ==============================

    private void setupActions() {

        btnReset.setOnAction(
                event -> resetFilters());

        btnViewOverdue.setOnAction(event -> {

            MainLayoutController.getInstance()
                    .openFilteredProjects(
                            "Overdue Projects");
        });

        btnViewGaps.setOnAction(event -> {

            MainLayoutController.getInstance()
                    .openFilteredProjects(
                            "Funding Gaps");
        });

        // Enabled after report integration.

        btnGenerateReport.setDisable(true);
        btnExportOverview.setDisable(false);
        btnPreviewOverview.setDisable(false);
        btnExportOverview.setOnAction(event -> runSelectedReport(false));
        btnPreviewOverview.setOnAction(event -> runSelectedReport(true));
        btnExportFinancial.setDisable(true);
        btnExportPortfolio.setDisable(true);
    }

    // ==============================
    // HELPER METHODS
    // ==============================

    private void runSelectedReport(boolean preview) {
        if (reportBusy) return;
        final boolean financial = "Financial Performance".equals(cmbReportType.getValue());
        final boolean status = "Project Status Report".equals(cmbReportType.getValue());
        if (!financial && !status && !"Projects Overview".equals(cmbReportType.getValue())) return;
        final String currency = cmbCurrency.getValue();
        if (financial && "All Currencies".equals(currency)) return;
        List<Integer> ids = getReportProjects().stream()
                .map(Project::getProjectId).collect(Collectors.toList());
        if (ids.isEmpty()) {
            new Alert(Alert.AlertType.WARNING, "No projects match the selected filters.").showAndWait();
            return;
        }
        File destination = null;
        if (!preview) {
            FileChooser chooser = new FileChooser();
            chooser.setTitle(financial ? "Export Financial Performance" : status ? "Export Project Status" : "Export Projects Overview");
            chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("PDF files", "*.pdf"));
            chooser.setInitialFileName((financial ? "Financial-" + currency + "-" : status ? "Project-Status-" : "Projects-") + LocalDate.now() + ".pdf");
            destination = chooser.showSaveDialog(btnExportOverview.getScene().getWindow());
            if (destination == null) return;
            if (!destination.getName().toLowerCase(Locale.ROOT).endsWith(".pdf")) {
                destination = new File(destination.getPath() + ".pdf");
            }
        }
        final File output = destination;
        reportBusy = true;
        updateBuilder();
        Task<File> task = new Task<File>() {
            @Override protected File call() throws Exception {
                File file = preview ? Files.createTempFile(financial ? "energy-financial-" : status ? "energy-status-" : "energy-projects-", ".pdf").toFile() : output;
                if (preview) file.deleteOnExit();
                ReportService service = new ReportService();
                if (financial) service.exportFinancialReport(file, ids, currency);
                else if (status) service.exportStatusReport(file, ids);
                else service.exportProjectsReport(file, ids);
                return file;
            }
        };
        task.setOnSucceeded(event -> {
            reportBusy = false;
            updateBuilder();
            File file = task.getValue();
            if (preview) {
                openReportFile(file);
            } else {
                ButtonType open = new ButtonType("Open PDF");
                Alert alert = new Alert(Alert.AlertType.INFORMATION,
                        "Report exported successfully.", open, ButtonType.OK);
                if (alert.showAndWait().orElse(ButtonType.OK) == open) openReportFile(file);
            }
        });
        task.setOnFailed(event -> {
            reportBusy = false;
            updateBuilder();
            new Alert(Alert.AlertType.ERROR, "Report generation failed: " + task.getException()).showAndWait();
        });
        Thread worker = new Thread(task, "pdf-report");
        worker.setDaemon(true);
        worker.start();
    }

    private void openReportFile(File file) {
        try {
            Desktop.getDesktop().open(file);
        } catch (Exception e) {
            new Alert(Alert.AlertType.ERROR, "Unable to open PDF: " + file.getAbsolutePath()).showAndWait();
        }
    }

    private boolean isActive(Project project) {

        String status = project.getStatus();

        return !"Closed".equals(status)
                && !"Cancelled".equals(status)
                && !"Rejected".equals(status);
    }

    private BigDecimal safe(BigDecimal value) {

        return value == null
                ? BigDecimal.ZERO
                : value;
    }

    private String display(String value) {

        return value == null || value.trim().isEmpty()
                ? "Not specified"
                : value;
    }

    private String formatMoney(
            BigDecimal amount, String currency) {

        return String.format(
                Locale.US,
                "%,.2f %s",
                amount,
                currency == null ? "" : currency
        );
    }

    private void showError(Exception e) {

        e.printStackTrace();

        Alert alert =
                new Alert(Alert.AlertType.ERROR);

        alert.setTitle("Analytics Error");

        alert.setHeaderText(
                "Unable to load portfolio analytics");

        alert.setContentText(e.getMessage());

        alert.showAndWait();
    }
}