
package com.energy.pmu.controllers;

import com.energy.pmu.dao.FundingDAO;
import com.energy.pmu.models.Funding;
import com.energy.pmu.models.Project;
import com.energy.pmu.models.Organization;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.util.StringConverter;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.text.DecimalFormat;
import java.util.*;
import java.util.stream.Collectors;

public class FundingController {

    @FXML private ComboBox<String> cmbCurrency;
    @FXML private ComboBox<String> cmbStatus;
    @FXML private TextField txtSearch;

    @FXML private Label lblApproved;
    @FXML private Label lblCommitted;
    @FXML private Label lblDisbursed;
    @FXML private Label lblRemaining;
    @FXML private Label lblDisbursementRate;
    @FXML private Label lblResultCount;
@FXML private VBox workspaceFundingRoot;
    @FXML private ProgressBar overallProgress;

    @FXML private Button btnAddFunding;
    @FXML private Button btnDetails;

    @FXML private TableView<Funding> fundingTable;

    @FXML private TableColumn<Funding, String> colProject;
    @FXML private TableColumn<Funding, String> colDonor;
    @FXML private TableColumn<Funding, String> colAmount;
    @FXML private TableColumn<Funding, Funding> colProgress;
    @FXML private TableColumn<Funding, String> colStatus;
    @FXML private TableColumn<Funding, Funding> colActions;

    private final FundingDAO dao = new FundingDAO();

    private List<Funding> records = new ArrayList<>();

    private final DecimalFormat moneyFormat =
            new DecimalFormat("#,##0.00");
    private Project workspaceProject;
    @FXML
    public void initialize() {

        cmbCurrency.getItems().setAll(
                "USD", "ILS", "EUR"
        );

        cmbCurrency.setValue("ILS");

        cmbStatus.setValue("All Statuses");

        setupTable();

        cmbCurrency.valueProperty().addListener(
                (obs, oldValue, newValue) -> refresh()
        );

        cmbStatus.valueProperty().addListener(
                (obs, oldValue, newValue) -> refresh()
        );

        txtSearch.textProperty().addListener(
                (obs, oldValue, newValue) -> refresh()
        );

        btnDetails.disableProperty().bind(
                fundingTable.getSelectionModel()
                        .selectedItemProperty().isNull()
        );

       if (workspaceFundingRoot == null) {

    reload();

} else {

    btnAddFunding.setDisable(true);
}
    }

    private void setupTable() {

        colProject.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(
                        data.getValue().getProject()
                                .getProjectName()
                )
        );

        colDonor.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(
                        data.getValue().getOrganization()
                                .getOrganizationName()
                )
        );

        colAmount.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(
                        formatAmount(
                                data.getValue().getFundingAmount(),
                                data.getValue().getCurrency()
                        )
                )
        );

        colStatus.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(
                        safe(data.getValue().getFundingStatus())
                )
        );

        colStatus.setCellFactory(column ->
                new TableCell<Funding, String>() {

            @Override
            protected void updateItem(
                    String status, boolean empty) {

                super.updateItem(status, empty);

                setText(null);
                setGraphic(null);

                if (empty || status == null) {
                    return;
                }

                Label badge = new Label(status);

                badge.getStyleClass().add("status-badge");

                if ("Approved".equalsIgnoreCase(status)) {
                    badge.getStyleClass().add("status-success");

                } else if ("Rejected".equalsIgnoreCase(status)) {
                    badge.getStyleClass().add("status-danger");

                } else {
                    badge.getStyleClass().add("status-warning");
                }

                setGraphic(badge);
            }
        });

        colProgress.setCellValueFactory(data ->
                new ReadOnlyObjectWrapper<>(data.getValue())
        );

        colProgress.setCellFactory(column ->
                new TableCell<Funding, Funding>() {

            @Override
            protected void updateItem(
                    Funding funding, boolean empty) {

                super.updateItem(funding, empty);

                setText(null);
                setGraphic(null);

                if (empty || funding == null) {
                    return;
                }

                double rate = calculateRate(
                        funding.getDisbursedAmount(),
                        funding.getCommittedAmount()
                );

                ProgressBar bar = new ProgressBar(
                        Math.min(1, Math.max(0, rate))
                );

                bar.getStyleClass().add(
                        "funding-table-progress"
                );

                bar.setPrefWidth(75);

                Label percentage = new Label(
                        hasCommitment(funding)
                        ? String.format("%.0f%%", rate * 100)
                        : "N/A"
                );

                percentage.getStyleClass().add("small-text");

                VBox content = new VBox(4, percentage, bar);

                content.setAlignment(Pos.CENTER_LEFT);

                setGraphic(content);
            }
        });

        colActions.setCellValueFactory(data ->
                new ReadOnlyObjectWrapper<>(data.getValue())
        );

        colActions.setCellFactory(column ->
                new TableCell<Funding, Funding>() {

            @Override
            protected void updateItem(
                    Funding funding, boolean empty) {

                super.updateItem(funding, empty);

                setText(null);
                setGraphic(null);

                if (empty || funding == null) {
                    return;
                }

                Button edit = new Button("Edit");

                edit.getStyleClass().add("text-button");

                edit.setOnAction(event -> showForm(funding));

                setGraphic(edit);
            }
        });

        fundingTable.setRowFactory(table -> {

            TableRow<Funding> row = new TableRow<>();

            row.setOnMouseClicked(event -> {

                if (event.getClickCount() == 2
                        && !row.isEmpty()) {

                    showDetails(row.getItem());
                }
            });

            return row;
        });
    }

    private void reload() {

        try {

            if (workspaceProject == null) {

    records = dao.getAllFunding();

} else {

    records = new ArrayList<>();

    Funding funding = dao.getFundingByProjectId(
            workspaceProject.getProjectId());

    if (funding != null) {

        records.add(funding);

        cmbCurrency.setValue(funding.getCurrency());

    } else if (workspaceProject.getBudgetCurrency() != null) {

        cmbCurrency.setValue(
                workspaceProject.getBudgetCurrency());
    }

    btnAddFunding.setDisable(funding != null);
}

            String previousStatus = cmbStatus.getValue();

            List<String> statuses = new ArrayList<>();

            statuses.add("All Statuses");

            records.stream()
                    .map(Funding::getFundingStatus)
                    .filter(Objects::nonNull)
                    .filter(s -> !s.trim().isEmpty())
                    .distinct()
                    .sorted()
                    .forEach(statuses::add);

            cmbStatus.getItems().setAll(statuses);

            cmbStatus.setValue(
                    statuses.contains(previousStatus)
                    ? previousStatus
                    : "All Statuses"
            );

            refresh();

        } catch (Exception e) {

            showError("Unable to load funding records.", e);
        }
    }

    private void refresh() {

        String currency = cmbCurrency.getValue();
        String status = cmbStatus.getValue();

        String search = safe(txtSearch.getText())
                .toLowerCase(Locale.ROOT).trim();

        List<Funding> filtered = records.stream()

                .filter(f -> currency == null
                        || currency.equals(f.getCurrency()))

                .filter(f -> status == null
                        || "All Statuses".equals(status)
                        || status.equals(f.getFundingStatus()))

                .filter(f -> {

                    String text =
                            safe(f.getProject().getProjectName())
                            + " "
                            + safe(f.getOrganization()
                                    .getOrganizationName());

                    return text.toLowerCase(Locale.ROOT)
                            .contains(search);
                })

                .collect(Collectors.toList());

        fundingTable.setItems(
                FXCollections.observableArrayList(filtered)
        );

        lblResultCount.setText(
                filtered.size() + " funding records"
        );

        updateFinancialOverview(currency);
    }

    private void updateFinancialOverview(String currency) {

        BigDecimal approved = BigDecimal.ZERO;
        BigDecimal committed = BigDecimal.ZERO;
        BigDecimal disbursed = BigDecimal.ZERO;

        for (Funding funding : records) {

            if (!Objects.equals(currency, funding.getCurrency())) {
                continue;
            }

            if (!"Approved".equalsIgnoreCase(
                    funding.getFundingStatus())) {
                continue;
            }

            approved = approved.add(
                    zero(funding.getFundingAmount())
            );

            committed = committed.add(
                    zero(funding.getCommittedAmount())
            );

            disbursed = disbursed.add(
                    zero(funding.getDisbursedAmount())
            );
        }

        BigDecimal remaining = committed.subtract(disbursed);

        double rate = calculateRate(disbursed, committed);

        lblApproved.setText(formatAmount(approved, currency));
        lblCommitted.setText(formatAmount(committed, currency));
        lblDisbursed.setText(formatAmount(disbursed, currency));
        lblRemaining.setText(formatAmount(remaining, currency));

        lblDisbursementRate.setText(
                committed.signum() > 0
                ? String.format("%.1f%%", rate * 100)
                : "N/A"
        );

        overallProgress.setProgress(
                Math.min(1, Math.max(0, rate))
        );
    }

    @FXML
    private void resetFilters() {

        txtSearch.clear();

        cmbStatus.setValue("All Statuses");

        cmbCurrency.setValue("ILS");

        refresh();
    }

    @FXML
    private void addFunding() {

        showForm(null);
    }

    @FXML
    private void viewDetails() {

        Funding selected = fundingTable
                .getSelectionModel().getSelectedItem();

        if (selected != null) {
            showDetails(selected);
        }
    }

    private void showDetails(Funding funding) {

        Dialog<ButtonType> dialog = new Dialog<>();

        dialog.setTitle("Funding Details");

        styleDialog(dialog);

        VBox content = new VBox(12);

        content.setPadding(new Insets(18));

        Label project = new Label(
                funding.getProject().getProjectName()
        );

        project.getStyleClass().add("section-title");

        project.setWrapText(true);

        Label donor = new Label(
                funding.getOrganization().getOrganizationName()
        );

        donor.getStyleClass().add("section-subtitle");

        content.getChildren().addAll(
                project,
                donor,
                new Separator(),
                detail("Funding Status",
                        funding.getFundingStatus()),
                detail("Funding Date",
                        funding.getFundingDate()),
                detail("Funding Amount",
                        formatAmount(
                                funding.getFundingAmount(),
                                funding.getCurrency())),
                detail("Committed Amount",
                        formatAmount(
                                funding.getCommittedAmount(),
                                funding.getCurrency())),
                detail("Disbursed Amount",
                        formatAmount(
                                funding.getDisbursedAmount(),
                                funding.getCurrency())),
                detail("Disbursement As Of",
                        funding.getDisbursementAsOfDate()),
                new Separator()
        );

        Label forecast = new Label("Expected Disbursement");

        forecast.getStyleClass().add("section-title");

        content.getChildren().addAll(
                forecast,
                detail("Expected Amount",
                        formatAmount(
                                funding.getExpectedDisbursementAmount(),
                                funding.getCurrency())),
                detail("Expected Until",
                        funding.getExpectedDisbursementUntil())
        );

        ScrollPane scroll = new ScrollPane(content);

        scroll.setFitToWidth(true);
        scroll.setPrefViewportWidth(480);
        scroll.setPrefViewportHeight(370);

        dialog.getDialogPane().setContent(scroll);

        ButtonType edit = new ButtonType(
                "Edit Funding", ButtonBar.ButtonData.OTHER
        );

        ButtonType delete = new ButtonType(
                "Delete", ButtonBar.ButtonData.OTHER
        );

        ButtonType openProject = new ButtonType(
                "Open Project", ButtonBar.ButtonData.OTHER
        );

        dialog.getDialogPane().getButtonTypes().addAll(
                openProject, edit, delete, ButtonType.CLOSE
        );

        Optional<ButtonType> result = dialog.showAndWait();

        if (!result.isPresent()) {
            return;
        }

        if (result.get() == edit) {

            showForm(funding);

        } else if (result.get() == delete) {

            deleteFunding(funding);

        } else if (result.get() == openProject) {

            MainLayoutController.getInstance()
                    .openProjectWorkspace(
                            funding.getProject().getProjectId()
                    );
        }
    }

    private HBox detail(String name, Object value) {

        Label title = new Label(name);

        title.getStyleClass().add("small-text");

        Label text = new Label(
                value == null ? "Not specified" : value.toString()
        );

        text.setWrapText(true);

        Region spacer = new Region();

        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox row = new HBox(15, title, spacer, text);

        row.setAlignment(Pos.CENTER_LEFT);

        return row;
    }

    private void showForm(Funding existing) {

        boolean editing = existing != null;

        List<Project> projects;
        List<Organization> donors;

        try {

            projects = dao.getAvailableProjects();
if (!editing && workspaceProject != null) {

    int projectId = workspaceProject.getProjectId();

    projects = projects.stream()
            .filter(p -> p.getProjectId() == projectId)
            .collect(Collectors.toList());
}
            donors = dao.getDonors();

        } catch (Exception e) {

            showError("Unable to load form data.", e);

            return;
        }

        if (!editing && projects.isEmpty()) {

            showMessage(
                    "No Available Projects",
                    "All projects already have funding records."
            );

            return;
        }

        if (donors.isEmpty()) {

            showMessage(
                    "No Donors Available",
                    "Please register a donor organization first."
            );

            return;
        }

        Dialog<ButtonType> dialog = new Dialog<>();

        dialog.setTitle(
                editing ? "Edit Funding" : "Add Funding"
        );

        styleDialog(dialog);

        ComboBox<Project> projectBox = new ComboBox<>();

        projectBox.getItems().setAll(projects);

        projectBox.setMaxWidth(Double.MAX_VALUE);

        projectBox.setConverter(new StringConverter<Project>() {

            @Override
            public String toString(Project project) {

                return project == null
                        ? ""
                        : project.getProjectName();
            }

            @Override
            public Project fromString(String text) {
                return null;
            }
        });

        ComboBox<Organization> donorBox = new ComboBox<>();

        donorBox.getItems().setAll(donors);

        donorBox.setMaxWidth(Double.MAX_VALUE);

        donorBox.setConverter(
                new StringConverter<Organization>() {

            @Override
            public String toString(Organization organization) {

                return organization == null
                        ? ""
                        : organization.getOrganizationName();
            }

            @Override
            public Organization fromString(String text) {
                return null;
            }
        });

        ComboBox<String> currencyBox = new ComboBox<>();

        currencyBox.getItems().setAll("USD", "ILS", "EUR");

        currencyBox.setValue(cmbCurrency.getValue());

        currencyBox.setMaxWidth(Double.MAX_VALUE);

        ComboBox<String> statusBox = new ComboBox<>();

        statusBox.getItems().setAll(
                "Pending",
                "Submitted",
                "Under Review",
                "Approved",
                "Rejected",
                "Cancelled"
        );

        statusBox.setValue("Pending");

        statusBox.setEditable(true);

        statusBox.setMaxWidth(Double.MAX_VALUE);

        TextField amount = new TextField();
        TextField committed = new TextField();
        TextField disbursed = new TextField();
        TextField expected = new TextField();

        amount.setPromptText("0.00");
        committed.setPromptText("0.00");
        disbursed.setPromptText("0.00");
        expected.setPromptText("0.00");

        DatePicker fundingDate = new DatePicker();
        DatePicker asOfDate = new DatePicker();
        DatePicker expectedUntil = new DatePicker();

        fundingDate.setMaxWidth(Double.MAX_VALUE);
        asOfDate.setMaxWidth(Double.MAX_VALUE);
        expectedUntil.setMaxWidth(Double.MAX_VALUE);

        if (editing) {

            projectBox.getItems().setAll(existing.getProject());

            projectBox.setValue(existing.getProject());

            projectBox.setDisable(true);

            for (Organization donor : donors) {

                if (donor.getOrgId()
                        == existing.getOrganization().getOrgId()) {

                    donorBox.setValue(donor);

                    break;
                }
            }

            currencyBox.setValue(existing.getCurrency());

            statusBox.setValue(existing.getFundingStatus());

            amount.setText(
                    inputAmount(existing.getFundingAmount())
            );

            committed.setText(
                    inputAmount(existing.getCommittedAmount())
            );

            disbursed.setText(
                    inputAmount(existing.getDisbursedAmount())
            );

            expected.setText(
                    inputAmount(
                            existing.getExpectedDisbursementAmount()
                    )
            );

            fundingDate.setValue(existing.getFundingDate());

            asOfDate.setValue(
                    existing.getDisbursementAsOfDate()
            );

            expectedUntil.setValue(
                    existing.getExpectedDisbursementUntil()
            );

        } else {

            projectBox.valueProperty().addListener(
                    (obs, oldProject, newProject) -> {

                if (newProject != null
                        && newProject.getBudgetCurrency() != null) {

                    currencyBox.setValue(
                            newProject.getBudgetCurrency()
                    );
                }
            });
        }
if (workspaceProject != null) {

    projectBox.setValue(workspaceProject);

    projectBox.setDisable(true);
}
        VBox content = new VBox(14);

        content.setPadding(new Insets(18));

        Label heading = new Label(
                editing
                ? "Update Funding Information"
                : "Register Project Funding"
        );

        heading.getStyleClass().add("section-title");

        Label subtitle = new Label(
                "Manage donor commitments and financial information."
        );

        subtitle.getStyleClass().add("section-subtitle");

        subtitle.setWrapText(true);

        Label financialHeading = new Label("Financial Allocation");

        financialHeading.getStyleClass().add("section-title");

        Label forecastHeading = new Label("Disbursement Forecast");

        forecastHeading.getStyleClass().add("section-title");

        Label error = new Label();

        error.setWrapText(true);

        error.getStyleClass().add("field-error");

        content.getChildren().addAll(
                heading,
                subtitle,
                field("Project *", projectBox),
                field("Funding Organization *", donorBox),
                pair(
                        field("Currency *", currencyBox),
                        field("Funding Status *", statusBox)
                ),
                field("Funding Date", fundingDate),
                new Separator(),
                financialHeading,
                pair(
                        field("Funding Amount", amount),
                        field("Committed Amount", committed)
                ),
                pair(
                        field("Disbursed Amount", disbursed),
                        field("Disbursement As Of", asOfDate)
                ),
                new Separator(),
                forecastHeading,
                pair(
                        field("Expected Amount", expected),
                        field("Expected Until", expectedUntil)
                ),
                error
        );

        ScrollPane scroll = new ScrollPane(content);

        scroll.setFitToWidth(true);

        scroll.setPrefViewportWidth(540);

        scroll.setPrefViewportHeight(500);

        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);

        dialog.getDialogPane().setContent(scroll);

        ButtonType saveType = new ButtonType(
                editing ? "Save Changes" : "Save Funding",
                ButtonBar.ButtonData.OK_DONE
        );

        dialog.getDialogPane().getButtonTypes().addAll(
                saveType, ButtonType.CANCEL
        );

        Button saveButton = (Button) dialog
                .getDialogPane().lookupButton(saveType);

        saveButton.getStyleClass().add("primary-button");

        saveButton.addEventFilter(ActionEvent.ACTION, event -> {

            try {

                Project project = projectBox.getValue();

                Organization donor = donorBox.getValue();

                String currency = currencyBox.getValue();

                String status = statusBox.getEditor()
                        .getText().trim();

                if (project == null || donor == null
                        || currency == null || status.isEmpty()) {

                    throw new IllegalArgumentException(
                            "Please complete all required fields."
                    );
                }

                if (status.length() > 50) {

                    throw new IllegalArgumentException(
                            "Funding status is too long."
                    );
                }

                BigDecimal fundingAmount = parseAmount(amount);
                BigDecimal committedAmount = parseAmount(committed);
                BigDecimal disbursedAmount = parseAmount(disbursed);
                BigDecimal expectedAmount = parseAmount(expected);

                if (disbursedAmount != null
                        && committedAmount != null
                        && disbursedAmount.compareTo(
                                committedAmount) > 0) {

                    throw new IllegalArgumentException(
                            "Disbursed amount cannot exceed committed amount."
                    );
                }

                if (disbursedAmount != null
                        && disbursedAmount.signum() > 0
                        && asOfDate.getValue() == null) {

                    throw new IllegalArgumentException(
                            "Please enter the disbursement date."
                    );
                }

                if (expectedAmount != null
                        && expectedAmount.signum() > 0
                        && expectedUntil.getValue() == null) {

                    throw new IllegalArgumentException(
                            "Please enter the expected disbursement date."
                    );
                }

                Funding funding = new Funding(
                        editing ? existing.getFundingId() : 0,
                        project,
                        donor,
                        fundingAmount,
                        currency,
                        fundingDate.getValue(),
                        status,
                        committedAmount,
                        disbursedAmount,
                        asOfDate.getValue(),
                        expectedAmount,
                        expectedUntil.getValue()
                );

                if (editing) {

                    dao.updateFunding(funding);

                } else {

                    dao.addFunding(funding);
                }

                reload();

            } catch (IllegalArgumentException e) {

                error.setText(e.getMessage());

                event.consume();

            } catch (Exception e) {

                error.setText(
                        "Unable to save funding. Please check the information."
                );

                e.printStackTrace();

                event.consume();
            }
        });

        dialog.showAndWait();
    }

    private void deleteFunding(Funding funding) {

        Alert confirmation = new Alert(
                Alert.AlertType.CONFIRMATION
        );

        confirmation.initOwner(
                fundingTable.getScene().getWindow()
        );

        confirmation.setTitle("Delete Funding");

        confirmation.setHeaderText(
                "Delete this funding record?"
        );

        confirmation.setContentText(
                funding.getProject().getProjectName()
                + "\nThis action cannot be undone."
        );

        Optional<ButtonType> result =
                confirmation.showAndWait();

        if (result.isPresent()
                && result.get() == ButtonType.OK) {

            try {

                dao.deleteFunding(funding.getFundingId());

                reload();

            } catch (Exception e) {

                showError("Unable to delete funding.", e);
            }
        }
    }

    private VBox field(String name,
            javafx.scene.Node control) {

        Label label = new Label(name);

        label.getStyleClass().add("form-label");

        VBox box = new VBox(6, label, control);

        return box;
    }

    private HBox pair(VBox first, VBox second) {

        first.setMaxWidth(Double.MAX_VALUE);
        second.setMaxWidth(Double.MAX_VALUE);

        first.setPrefWidth(250);
        second.setPrefWidth(250);

        HBox.setHgrow(first, Priority.ALWAYS);
        HBox.setHgrow(second, Priority.ALWAYS);

        return new HBox(14, first, second);
    }

    private BigDecimal parseAmount(TextField field) {

        String text = field.getText().trim();

        if (text.isEmpty()) {
            return null;
        }

        BigDecimal value;

        try {

            value = new BigDecimal(text);

        } catch (NumberFormatException e) {

            throw new IllegalArgumentException(
                    "Please enter valid numeric amounts."
            );
        }

        if (value.signum() < 0) {

            throw new IllegalArgumentException(
                    "Amounts cannot be negative."
            );
        }

        if (value.scale() > 2) {

            throw new IllegalArgumentException(
                    "Amounts must have at most two decimal places."
            );
        }

        if (value.compareTo(
                new BigDecimal("9999999999.99")) > 0) {

            throw new IllegalArgumentException(
                    "The amount exceeds the allowed limit."
            );
        }

        return value;
    }

    private boolean hasCommitment(Funding funding) {

        return zero(funding.getCommittedAmount()).signum() > 0;
    }

    private double calculateRate(
            BigDecimal disbursed, BigDecimal committed) {

        if (zero(committed).signum() <= 0) {
            return 0;
        }

        return zero(disbursed)
                .divide(committed, 6, RoundingMode.HALF_UP)
                .doubleValue();
    }

    private BigDecimal zero(BigDecimal value) {

        return value == null ? BigDecimal.ZERO : value;
    }

    private String safe(String value) {

        return value == null ? "" : value;
    }

    private String inputAmount(BigDecimal value) {

        return value == null ? "" : value.toPlainString();
    }

    private String formatAmount(
            BigDecimal value, String currency) {

        if (value == null) {
            return "—";
        }

        return moneyFormat.format(value)
                + " " + safe(currency);
    }

   private void styleDialog(Dialog<?> dialog) {

    dialog.initOwner(
            fundingTable.getScene().getWindow()
    );

    dialog.setResizable(true);

    DialogPane pane = dialog.getDialogPane();

    pane.getStylesheets().add(
            getClass().getResource(
                    "/com/energy/pmu/styles/theme.css"
            ).toExternalForm()
    );

    pane.getStyleClass().addAll(
            "org-dialog", "funding-dialog"
    );

    if (com.energy.pmu.App.isDarkMode()) {
        pane.getStyleClass().add("dark-mode");
    }
}

    private void showMessage(String title, String message) {

        Alert alert = new Alert(Alert.AlertType.INFORMATION);

        alert.setTitle(title);

        alert.setHeaderText(null);

        alert.setContentText(message);

        alert.showAndWait();
    }

    private void showError(String message, Exception e) {

        e.printStackTrace();

        Alert alert = new Alert(Alert.AlertType.ERROR);

        alert.setTitle("Funding Management");

        alert.setHeaderText(null);

        alert.setContentText(message);

        alert.showAndWait();
    }
    public void loadProject(Project project) {

    workspaceProject = project;

    reload();
}
}
