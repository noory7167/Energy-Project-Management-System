
package com.energy.pmu.controllers;

import com.energy.pmu.dao.TenderDAO;
import com.energy.pmu.dao.TenderOfferDAO;
import com.energy.pmu.models.Organization;
import com.energy.pmu.models.Tender;
import com.energy.pmu.models.TenderOffer;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import javafx.util.StringConverter;

import org.kordamp.ikonli.javafx.FontIcon;
import org.kordamp.ikonli.feather.Feather;

import java.awt.Desktop;
import java.io.File;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.text.DecimalFormat;
import java.util.*;
import java.util.stream.Collectors;

public class TenderDetailsController {

    @FXML private Label lblReference;
    @FXML private Label lblStatus;
    @FXML private Label lblTitle;
    @FXML private Label lblProject;

    @FXML private Label lblOverviewReference;
    @FXML private Label lblOverviewTitle;
    @FXML private Label lblOverviewProject;
    @FXML private Label lblPublicationChannel;

    @FXML private Label lblPreparationDate;
    @FXML private Label lblAnnouncementDate;
    @FXML private Label lblSubmissionDeadline;
    @FXML private Label lblOpeningDate;
    @FXML private Label lblEvaluationDate;
    @FXML private Label lblDecisionDate;

    @FXML private TextArea txtDocuments;

    @FXML private TabPane tabDetails;
    @FXML private Tab tabOffers;
    @FXML private Tab tabContract;

    @FXML private TextField txtOfferSearch;
    @FXML private ComboBox<String> cmbOfferCurrency;
    @FXML private Label lblOfferCount;

    @FXML private TableView<TenderOffer> tblOffers;

    @FXML private TableColumn<TenderOffer, String> colContractor;
    @FXML private TableColumn<TenderOffer, String> colAmount;
    @FXML private TableColumn<TenderOffer, String> colCurrency;
    @FXML private TableColumn<TenderOffer, String> colSubmission;
    @FXML private TableColumn<TenderOffer, String> colTechnical;
    @FXML private TableColumn<TenderOffer, String> colFinancial;
    @FXML private TableColumn<TenderOffer, String> colOfferStatus;
    @FXML private TableColumn<TenderOffer, String> colSelected;

    @FXML private Label lblSelectedContractor;
    @FXML private Label lblTechnicalEvaluation;
    @FXML private Label lblFinancialEvaluation;

    @FXML private Label lblAwardIcon;
    @FXML private Label lblAwardMessage;
    @FXML private Label lblWinningContractor;
    @FXML private Label lblWinningAmount;
    @FXML private Label lblContractedAmount;
    @FXML private Label lblContractDecisionDate;
    @FXML private Label lblSigningDate;
    @FXML private Label lblClosureDate;

    @FXML private Button btnOpenProject;
    @FXML private Button btnOpenDocument;
    @FXML private Button btnAddOffer;
    @FXML private Button btnDeleteOffer;
    @FXML private Button btnEditOffer;
    @FXML private Button btnViewEvaluation;
    @FXML private Button btnAwardContract;
    @FXML private Button btnDeleteTender;
    @FXML private Button btnClose;

    private final TenderDAO tenderDAO = new TenderDAO();

    private final TenderOfferDAO offerDAO =
            new TenderOfferDAO();

    private Tender tender;

    private List<TenderOffer> allOffers =
            new ArrayList<>();

    private final DecimalFormat moneyFormat =
            new DecimalFormat("#,##0.00");

    @FXML
    public void initialize() {

        setupIcons();
        setupTable();

        cmbOfferCurrency.getItems().addAll(
                "All Currencies", "USD", "ILS", "EUR"
        );

        cmbOfferCurrency.setValue("All Currencies");

        txtOfferSearch.textProperty().addListener(
                (obs, oldValue, newValue) -> applyFilters());

        cmbOfferCurrency.valueProperty().addListener(
                (obs, oldValue, newValue) -> applyFilters());

        tblOffers.getSelectionModel()
                .selectedItemProperty()
                .addListener((obs, oldValue, newValue) ->
                        updateSelectedOffer(newValue));

        updateSelectedOffer(null);
    }

    private FontIcon icon(
            Feather feather, String color, int size) {

        FontIcon icon = new FontIcon(feather);

        icon.setIconColor(Color.web(color));
        icon.setIconSize(size);

        return icon;
    }

    private void setupIcons() {

        btnOpenProject.setGraphic(
                icon(Feather.EXTERNAL_LINK, "#142D49", 14));

        btnOpenDocument.setGraphic(
                icon(Feather.FILE_TEXT, "#142D49", 14));

        btnAwardContract.setGraphic(
                icon(Feather.AWARD, "#FFFFFF", 15));

        btnEditOffer.setGraphic(
                icon(Feather.EDIT_2, "#142D49", 14));

        btnDeleteOffer.setGraphic(
                icon(Feather.TRASH_2, "#DC2626", 14));

        btnDeleteTender.setGraphic(
                icon(Feather.TRASH_2, "#DC2626", 14));

        lblAwardIcon.setGraphic(
                icon(Feather.AWARD, "#E8B84D", 42));
    }

    private void setupTable() {

        colContractor.setCellValueFactory(data ->
                new SimpleStringProperty(
                        contractorName(data.getValue())));

        colAmount.setCellValueFactory(data ->
                new SimpleStringProperty(
                        formatAmount(
                                data.getValue().getOfferAmount())));

        colCurrency.setCellValueFactory(data ->
                new SimpleStringProperty(
                        safe(data.getValue().getCurrency())));

        colSubmission.setCellValueFactory(data ->
                new SimpleStringProperty(
                        date(data.getValue().getSubmissionDate())));

        colTechnical.setCellValueFactory(data ->
                new SimpleStringProperty(
                        safe(data.getValue()
                                .getTechnicalEvaluationResult())));

        colFinancial.setCellValueFactory(data ->
                new SimpleStringProperty(
                        safe(data.getValue()
                                .getFinancialEvaluationResult())));

        colOfferStatus.setCellValueFactory(data ->
                new SimpleStringProperty(
                        safe(data.getValue().getOfferStatus())));

        colSelected.setCellValueFactory(data ->
                new SimpleStringProperty(
                        data.getValue().isSelected()
                        ? "Winner" : "-"));

        colSelected.setCellFactory(column ->
                new TableCell<TenderOffer, String>() {

            @Override
            protected void updateItem(
                    String value, boolean empty) {

                super.updateItem(value, empty);

                setText(null);
                setGraphic(null);

                if (empty || value == null) {
                    return;
                }

                if ("Winner".equals(value)) {

                    Label winner = new Label("Winner");

                    winner.setGraphic(
                            icon(Feather.AWARD, "#168B70", 13));

                    winner.setStyle(
                            "-fx-background-color: #E6F4EF;"
                            + "-fx-text-fill: #168B70;"
                            + "-fx-background-radius: 20;"
                            + "-fx-padding: 4 7;"
                            + "-fx-font-weight: bold;"
                            + "-fx-font-size: 10px;"
                    );

                    setGraphic(winner);

                } else {
                    setText("-");
                }
            }
        });

        colAmount.setComparator((first, second) -> {

            try {

                BigDecimal a = new BigDecimal(
                        first.replace(",", ""));

                BigDecimal b = new BigDecimal(
                        second.replace(",", ""));

                return a.compareTo(b);

            } catch (Exception e) {

                return first.compareTo(second);
            }
        });

        tblOffers.setRowFactory(table -> {

            TableRow<TenderOffer> row =
                    new TableRow<TenderOffer>() {

                @Override
                protected void updateItem(
                        TenderOffer offer, boolean empty) {

                    super.updateItem(offer, empty);

                    setStyle("");

                    if (!empty && offer != null
                            && offer.isSelected()) {

                        setStyle(
                                "-fx-background-color: #E6F4EF;");
                    }
                }
            };

            row.setOnMouseClicked(event -> {

                if (event.getClickCount() == 2
                        && !row.isEmpty()) {

                    showEvaluation(row.getItem());
                }
            });

            return row;
        });
    }

    public void loadTender(int tenderId)
            throws SQLException {

        tender = tenderDAO.getTenderById(tenderId);

        if (tender == null) {

            throw new SQLException("Tender not found.");
        }

        allOffers = offerDAO.getOffersByTenderId(tenderId);

        updateOverview();
        updateContract();
        applyFilters();

        btnDeleteTender.setDisable(!allOffers.isEmpty());

        btnAddOffer.setDisable(isContractLocked());
    }

    private void reload() {

        try {

            loadTender(tender.getTenderId());

        } catch (SQLException e) {

            showError("Unable to reload tender.", e);
        }
    }

    private void updateOverview() {

        String projectName = tender.getProject() == null
                ? "-"
                : safe(tender.getProject().getProjectName());

        lblReference.setText(
                "TENDER DETAILS  /  "
                + safe(tender.getTenderReferenceNumber()));

        lblTitle.setText(safe(tender.getTenderTitle()));
        lblStatus.setText(safe(tender.getTenderStatus()));
        lblProject.setText(projectName);

        lblOverviewReference.setText(
                safe(tender.getTenderReferenceNumber()));

        lblOverviewTitle.setText(
                safe(tender.getTenderTitle()));

        lblOverviewProject.setText(projectName);

        lblPublicationChannel.setText(
                safe(tender.getPublicationChannel()));

        lblPreparationDate.setText(
                date(tender.getPreparationDate()));

        lblAnnouncementDate.setText(
                date(tender.getAnnouncementDate()));

        lblSubmissionDeadline.setText(
                date(tender.getSubmissionDeadline()));

        lblOpeningDate.setText(
                date(tender.getOpeningDate()));

        lblEvaluationDate.setText(
                date(tender.getEvaluationDate()));

        lblDecisionDate.setText(
                date(tender.getDecisionDate()));

        txtDocuments.setText(
                safe(tender.getRelevantDocuments()));

        btnOpenDocument.setDisable(
                tender.getRelevantDocuments() == null
                || tender.getRelevantDocuments().trim().isEmpty());

        btnOpenProject.setDisable(
                tender.getProject() == null);
    }

    private void applyFilters() {

        String search = txtOfferSearch.getText() == null
                ? ""
                : txtOfferSearch.getText().trim()
                        .toLowerCase(Locale.ROOT);

        String currency = cmbOfferCurrency.getValue();

        List<TenderOffer> filtered = allOffers.stream()

                .filter(offer -> {

                    boolean matchesSearch =
                            contractorName(offer)
                                    .toLowerCase(Locale.ROOT)
                                    .contains(search);

                    boolean matchesCurrency =
                            currency == null
                            || "All Currencies".equals(currency)
                            || currency.equals(offer.getCurrency());

                    return matchesSearch && matchesCurrency;

                }).collect(Collectors.toList());

        tblOffers.setItems(
                FXCollections.observableArrayList(filtered));

        lblOfferCount.setText(
                filtered.size() + " of "
                + allOffers.size() + " Offers");

        tblOffers.getSelectionModel().clearSelection();

        updateSelectedOffer(null);
    }

    private void updateSelectedOffer(TenderOffer offer) {

        boolean selected = offer != null;

        boolean locked = isContractLocked();

        btnViewEvaluation.setDisable(!selected);

        btnEditOffer.setDisable(
                !selected || offer.isSelected() || locked);

        btnDeleteOffer.setDisable(
                !selected || offer.isSelected() || locked);

        btnAwardContract.setDisable(
                !selected
                || offer.isSelected()
                || locked
                || offer.getOfferAmount() == null
                || offer.getCurrency() == null
                || offer.getCurrency().trim().isEmpty()
        );

        if (!selected) {

            lblSelectedContractor.setText("Select an offer");
            lblTechnicalEvaluation.setText("-");
            lblFinancialEvaluation.setText("-");

            return;
        }

        lblSelectedContractor.setText(
                contractorName(offer));

        lblTechnicalEvaluation.setText(
                safe(offer.getTechnicalEvaluationResult()));

        lblFinancialEvaluation.setText(
                safe(offer.getFinancialEvaluationResult()));
    }

    private boolean isContractLocked() {

        return tender != null
                && (tender.getContractSigningDate() != null
                || tender.getContractClosureDate() != null);
    }

    private void updateContract() {

        TenderOffer winner = allOffers.stream()

                .filter(TenderOffer::isSelected)
                .findFirst()
                .orElse(null);

        if (winner == null) {

            lblAwardMessage.setText(
                    "No winning offer has been selected.");

            lblWinningContractor.setText("-");
            lblWinningAmount.setText("-");

        } else {

            lblAwardMessage.setText(
                    "Contract awarded to "
                    + contractorName(winner));

            lblWinningContractor.setText(
                    contractorName(winner));

            lblWinningAmount.setText(
                    formatAmount(winner.getOfferAmount())
                    + " " + safe(winner.getCurrency()));
        }

        String currency = winner == null
                ? ""
                : " " + safe(winner.getCurrency());

        lblContractedAmount.setText(
                tender.getContractedAmount() == null
                ? "-"
                : formatAmount(tender.getContractedAmount())
                        + currency);

        lblContractDecisionDate.setText(
                date(tender.getDecisionDate()));

        lblSigningDate.setText(
                date(tender.getContractSigningDate()));

        lblClosureDate.setText(
                date(tender.getContractClosureDate()));
    }

    @FXML
    private void handleAddOffer() {

        if (!isContractLocked()) {
            showOfferForm(null);
        }
    }

    @FXML
    private void handleEditOffer() {

        TenderOffer selected =
                tblOffers.getSelectionModel().getSelectedItem();

        if (selected != null
                && !selected.isSelected()
                && !isContractLocked()) {

            showOfferForm(selected);
        }
    }

    private void showOfferForm(TenderOffer existing) {

        boolean editing = existing != null;

        Dialog<ButtonType> dialog = new Dialog<>();

        dialog.setTitle(
                editing ? "Edit Contractor Offer"
                        : "Add Contractor Offer");

        dialog.initOwner(tblOffers.getScene().getWindow());
        dialog.setResizable(true);

        DialogPane pane = dialog.getDialogPane();

        styleDialog(pane);

        ButtonType saveType = new ButtonType(
                editing ? "Save Changes" : "Add Offer",
                ButtonBar.ButtonData.OK_DONE
        );

        pane.getButtonTypes().addAll(
                saveType, ButtonType.CANCEL);

        ComboBox<Organization> contractor =
                new ComboBox<>();

        contractor.setMaxWidth(Double.MAX_VALUE);

        contractor.setConverter(
                new StringConverter<Organization>() {

            @Override
            public String toString(Organization organization) {

                return organization == null
                        ? ""
                        : organization.getOrganizationName();
            }

            @Override
            public Organization fromString(String value) {
                return null;
            }
        });

        try {

            contractor.getItems().addAll(
                    offerDAO.getContractors());

        } catch (SQLException e) {

            showError("Unable to load contractors.", e);
            return;
        }

        TextField amount = new TextField();

        amount.setPromptText("Enter offer amount");

        ComboBox<String> currency = new ComboBox<>();

        currency.getItems().addAll("USD", "ILS", "EUR");

        currency.setMaxWidth(Double.MAX_VALUE);

        DatePicker submission = new DatePicker();

        submission.setValue(LocalDate.now());

        ComboBox<String> status = new ComboBox<>();

        status.getItems().addAll(
                "Submitted",
                "Under Evaluation",
                "Accepted",
                "Rejected"
        );

        status.setValue("Submitted");
        status.setMaxWidth(Double.MAX_VALUE);

        TextArea technical = textArea(
                "Technical evaluation result...", 3);

        TextArea financial = textArea(
                "Financial evaluation result...", 3);

        TextArea notes = textArea(
                "Evaluation notes...", 3);

        TextArea decisions = textArea(
                "Relevant decisions...", 3);

        if (editing) {

            for (Organization organization
                    : contractor.getItems()) {

                if (organization.getOrgId()
                        == existing.getOrganization().getOrgId()) {

                    contractor.setValue(organization);
                    break;
                }
            }

            amount.setText(
                    existing.getOfferAmount() == null
                    ? ""
                    : existing.getOfferAmount().toPlainString());

            currency.setValue(existing.getCurrency());

            submission.setValue(existing.getSubmissionDate());

            String currentStatus = existing.getOfferStatus();

            if (currentStatus != null
                    && !status.getItems().contains(currentStatus)) {

                status.getItems().add(currentStatus);
            }

            status.setValue(currentStatus);

            technical.setText(
                    existing.getTechnicalEvaluationResult());

            financial.setText(
                    existing.getFinancialEvaluationResult());

            notes.setText(existing.getEvaluationNotes());

            decisions.setText(existing.getRelevantDecisions());
        }

        Label error = new Label();

        error.setWrapText(true);

        error.setStyle("-fx-text-fill: #DC2626;");

        VBox form = new VBox(12);

        form.setPadding(new Insets(14));

        form.getChildren().addAll(

                section("Contractor Information"),

                field("Contractor *", contractor),

                pair(
                        field("Offer Amount *", amount),
                        field("Currency *", currency)
                ),

                pair(
                        field("Submission Date *", submission),
                        field("Offer Status *", status)
                ),

                new Separator(),

                section("Offer Evaluation"),

                field("Technical Evaluation", technical),

                field("Financial Evaluation", financial),

                field("Evaluation Notes", notes),

                field("Relevant Decisions", decisions),

                error
        );

        ScrollPane scroll = new ScrollPane(form);

        scroll.setFitToWidth(true);
        scroll.setPrefViewportWidth(590);
        scroll.setPrefViewportHeight(480);

        pane.setContent(scroll);

        Button save = (Button) pane.lookupButton(saveType);

        save.getStyleClass().add("primary-button");

        save.addEventFilter(
                javafx.event.ActionEvent.ACTION, event -> {

            try {

                if (contractor.getValue() == null
                        || currency.getValue() == null
                        || submission.getValue() == null
                        || status.getValue() == null
                        || amount.getText().trim().isEmpty()) {

                    throw new IllegalArgumentException(
                            "Please complete all required fields.");
                }

                BigDecimal offerAmount;

                try {

                    offerAmount = new BigDecimal(
                            amount.getText().trim());

                } catch (NumberFormatException e) {

                    throw new IllegalArgumentException(
                            "Please enter a valid offer amount.");
                }

                if (offerAmount.signum() < 0
                        || offerAmount.scale() > 2
                        || offerAmount.compareTo(
                                new BigDecimal("9999999999.99")) > 0) {

                    throw new IllegalArgumentException(
                            "Enter a valid non-negative amount "
                            + "with up to two decimal places.");
                }

                if (submission.getValue().isAfter(LocalDate.now())) {

                    throw new IllegalArgumentException(
                            "Submission date cannot be in the future.");
                }

                TenderOffer offer = new TenderOffer(

                        editing ? existing.getOfferId() : 0,

                        tender,

                        contractor.getValue(),

                        offerAmount,

                        currency.getValue(),

                        submission.getValue(),

                        status.getValue(),

                        nullable(technical.getText()),

                        nullable(financial.getText()),

                        nullable(notes.getText()),

                        nullable(decisions.getText()),

                        false
                );

                if (editing) {

                    offerDAO.updateOffer(offer);

                } else {

                    offerDAO.addOffer(offer);
                }

                reload();

            } catch (Exception e) {

                error.setText(e.getMessage());

                event.consume();
            }
        });

        dialog.showAndWait();
    }

    @FXML
    private void handleViewEvaluation() {

        TenderOffer offer =
                tblOffers.getSelectionModel().getSelectedItem();

        if (offer != null) {
            showEvaluation(offer);
        }
    }

    private void showEvaluation(TenderOffer offer) {

        Dialog<ButtonType> dialog = new Dialog<>();

        dialog.setTitle("Contractor Evaluation");

        dialog.initOwner(tblOffers.getScene().getWindow());

        dialog.setResizable(true);

        DialogPane pane = dialog.getDialogPane();

        styleDialog(pane);

        pane.getButtonTypes().add(ButtonType.CLOSE);

        VBox content = new VBox(14);

        content.setPadding(new Insets(18));

        content.getChildren().addAll(

                section(contractorName(offer)),

                information(
                        "Offer Amount",
                        formatAmount(offer.getOfferAmount())
                        + " " + safe(offer.getCurrency())
                ),

                information(
                        "Submission Date",
                        date(offer.getSubmissionDate())
                ),

                information(
                        "Offer Status",
                        safe(offer.getOfferStatus())
                ),

                new Separator(),

                information(
                        "Technical Evaluation",
                        safe(offer.getTechnicalEvaluationResult())
                ),

                information(
                        "Financial Evaluation",
                        safe(offer.getFinancialEvaluationResult())
                ),

                information(
                        "Evaluation Notes",
                        safe(offer.getEvaluationNotes())
                ),

                information(
                        "Relevant Decisions",
                        safe(offer.getRelevantDecisions())
                )
        );

        ScrollPane scroll = new ScrollPane(content);

        scroll.setFitToWidth(true);
        scroll.setPrefViewportWidth(520);
        scroll.setPrefViewportHeight(420);

        pane.setContent(scroll);

        dialog.showAndWait();
    }

    @FXML
    private void handleAwardContract() {

        TenderOffer offer =
                tblOffers.getSelectionModel().getSelectedItem();

        if (offer == null
                || offer.isSelected()
                || isContractLocked()) {

            return;
        }

        if ("Rejected".equalsIgnoreCase(
                offer.getOfferStatus())) {

            showWarning(
                    "A rejected offer cannot be selected.");

            return;
        }

        if (offer.getTechnicalEvaluationResult() == null
                || offer.getTechnicalEvaluationResult()
                        .trim().isEmpty()
                || offer.getFinancialEvaluationResult() == null
                || offer.getFinancialEvaluationResult()
                        .trim().isEmpty()) {

            showWarning(
                    "Complete the technical and financial "
                    + "evaluations before awarding the contract.");

            return;
        }

        if (tender.getEvaluationDate() != null
                && tender.getEvaluationDate()
                        .isAfter(LocalDate.now())) {

            showWarning(
                    "The evaluation date has not been reached.");

            return;
        }

        boolean confirmed = confirm(

                "Award Contract",

                "Select " + contractorName(offer)
                + " as the winning contractor?\n\n"

                + "Contracted Amount: "
                + formatAmount(offer.getOfferAmount())
                + " " + safe(offer.getCurrency())

                + "\n\nThe tender status will become Awarded."
                + "\nAny previous winning selection will be replaced."
        );

        if (!confirmed) {
            return;
        }

        try {

            offerDAO.selectWinningOffer(
                    tender.getTenderId(),
                    offer.getOfferId());

            reload();

            tabDetails.getSelectionModel().select(tabContract);

        } catch (SQLException e) {

            showError("Unable to award contract.", e);
        }
    }

    @FXML
    private void handleDeleteOffer() {

        TenderOffer offer =
                tblOffers.getSelectionModel().getSelectedItem();

        if (offer == null
                || offer.isSelected()
                || isContractLocked()) {

            return;
        }

        if (!confirm(
                "Delete Offer",
                "Delete the offer submitted by "
                + contractorName(offer) + "?")) {

            return;
        }

        try {

            offerDAO.deleteOffer(offer.getOfferId());

            reload();

        } catch (SQLException e) {

            showError("Unable to delete offer.", e);
        }
    }

    @FXML
    private void handleDeleteTender() {

        if (tender == null || !allOffers.isEmpty()) {
            return;
        }

        if (!confirm(
                "Delete Tender",
                "Permanently delete this tender?")) {

            return;
        }

        try {

            tenderDAO.deleteTender(tender.getTenderId());

            handleClose();

        } catch (SQLException e) {

            showError("Unable to delete tender.", e);
        }
    }

    @FXML
    private void handleOpenProject() {

        if (tender == null || tender.getProject() == null) {
            return;
        }

        int projectId = tender.getProject().getProjectId();

        handleClose();

        MainLayoutController.getInstance()
                .openProjectWorkspace(projectId);
    }

    @FXML
    private void handleOpenDocument() {

        String path = tender.getRelevantDocuments();

        if (path == null || path.trim().isEmpty()) {

            showWarning("No document is available.");

            return;
        }

        try {

            File file = new File(path.trim());

            if (!file.isFile()) {

                showWarning(
                        "The document file could not be found.\n"
                        + path);

                return;
            }

            if (!Desktop.isDesktopSupported()
                    || !Desktop.getDesktop()
                            .isSupported(Desktop.Action.OPEN)) {

                showWarning(
                        "Opening documents is not supported.");

                return;
            }

            Desktop.getDesktop().open(file);

        } catch (Exception e) {

            showError("Unable to open document.", e);
        }
    }

    @FXML
    private void handleClose() {

        Stage stage = (Stage) btnClose.getScene().getWindow();

        stage.close();
    }

    private String contractorName(TenderOffer offer) {

        return offer.getOrganization() == null
                ? "-"
                : safe(offer.getOrganization()
                        .getOrganizationName());
    }

    private String formatAmount(BigDecimal amount) {

        return amount == null
                ? "-"
                : moneyFormat.format(amount);
    }

    private String date(LocalDate date) {

        return date == null ? "-" : date.toString();
    }

    private String safe(String value) {

        return value == null || value.trim().isEmpty()
                ? "-"
                : value;
    }

    private String nullable(String value) {

        return value == null || value.trim().isEmpty()
                ? null
                : value.trim();
    }

    private TextArea textArea(String prompt, int rows) {

        TextArea area = new TextArea();

        area.setPromptText(prompt);
        area.setPrefRowCount(rows);
        area.setWrapText(true);

        return area;
    }

    private Label section(String title) {

        Label label = new Label(title);

        label.getStyleClass().add("section-title");

        return label;
    }

    private VBox field(String title, Control control) {

        Label label = new Label(title);

        label.getStyleClass().add("form-label");

        control.setMaxWidth(Double.MAX_VALUE);

        return new VBox(5, label, control);
    }

    private VBox information(String title, String value) {

        Label name = new Label(title);

        name.getStyleClass().add("tender-info-label");

        Label content = new Label(value);

        content.setWrapText(true);

        content.getStyleClass().add("tender-info-value");

        return new VBox(5, name, content);
    }

    private HBox pair(VBox first, VBox second) {

        HBox box = new HBox(12, first, second);

        HBox.setHgrow(first, Priority.ALWAYS);
        HBox.setHgrow(second, Priority.ALWAYS);

        first.setPrefWidth(280);
        second.setPrefWidth(280);

        return box;
    }

    private void styleDialog(DialogPane pane) {

        pane.getStylesheets().add(
                getClass().getResource(
                        "/com/energy/pmu/styles/theme.css")
                        .toExternalForm());

        pane.getStyleClass().add("org-dialog");
    }

    private boolean confirm(String title, String message) {

        Alert alert = new Alert(
                Alert.AlertType.CONFIRMATION);

        alert.initOwner(tblOffers.getScene().getWindow());

        alert.setTitle(title);
        alert.setHeaderText(title);
        alert.setContentText(message);

        return alert.showAndWait()
                .filter(button -> button == ButtonType.OK)
                .isPresent();
    }

    private void showWarning(String message) {

        Alert alert = new Alert(Alert.AlertType.WARNING);

        alert.setTitle("Tender Management");
        alert.setHeaderText(null);
        alert.setContentText(message);

        alert.showAndWait();
    }

    private void showError(String message, Exception e) {

        Alert alert = new Alert(Alert.AlertType.ERROR);

        alert.setTitle("Tender Management");
        alert.setHeaderText(message);
        alert.setContentText(e.getMessage());

        alert.showAndWait();

        e.printStackTrace();
    }
}
