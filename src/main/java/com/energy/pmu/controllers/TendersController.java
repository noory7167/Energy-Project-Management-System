
package com.energy.pmu.controllers;

import com.energy.pmu.dao.TenderDAO;
import com.energy.pmu.models.Project;
import com.energy.pmu.models.Tender;
import com.energy.pmu.App;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.util.StringConverter;

import org.kordamp.ikonli.javafx.FontIcon;
import org.kordamp.ikonli.feather.Feather;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

public class TendersController {

    @FXML private Button btnAddTender;
    @FXML private Button btnViewDetails;

    @FXML private Label lblTotalTenders;
    @FXML private Label lblResultCount;

    @FXML private Label lblPreparationCount;
    @FXML private Label lblPublishedCount;
    @FXML private Label lblEvaluationCount;
    @FXML private Label lblAwardedCount;

    @FXML private Label lblPreparationIcon;
    @FXML private Label lblPublishedIcon;
    @FXML private Label lblEvaluationIcon;
    @FXML private Label lblAwardedIcon;

    @FXML private VBox cardPreparation;
    @FXML private VBox cardPublished;
    @FXML private VBox cardEvaluation;
    @FXML private VBox cardAwarded;

    @FXML private TextField txtSearch;
    @FXML private ComboBox<String> cmbStatus;

    @FXML private TableView<Tender> tblTenders;

    @FXML private TableColumn<Tender, String> colReference;
    @FXML private TableColumn<Tender, String> colTitle;
    @FXML private TableColumn<Tender, String> colProject;
    @FXML private TableColumn<Tender, String> colDeadline;
    @FXML private TableColumn<Tender, String> colOffers;
    @FXML private TableColumn<Tender, String> colStatus;
    @FXML private TableColumn<Tender, Void> colActions;
    @FXML private VBox workspaceTenderRoot;

private Project workspaceProject;
    private final TenderDAO tenderDAO = new TenderDAO();

    private List<Tender> allTenders = new ArrayList<>();

    private final Map<Integer, Long> offerCounts =
            new HashMap<>();

    private static final String ALL_STATUSES = "All Statuses";

    private static final List<String> STATUSES = Arrays.asList(
            "Preparation",
            "Published",
            "Under Evaluation",
            "Awarded"
    );

   @FXML
public void initialize() {

    setupIcons();
    setupTable();
    setupFilters();
    setupWorkflow();

    if (workspaceTenderRoot == null) {

        reloadTenders();

    } else {

        btnAddTender.setDisable(true);
    }
}

    private FontIcon icon(Feather feather, String color, int size) {

        FontIcon icon = new FontIcon(feather);
        icon.setIconSize(size);
        icon.setIconColor(Color.web(color));

        return icon;
    }

    private void setupIcons() {

        lblPreparationIcon.setGraphic(
                icon(Feather.FILE_TEXT, "#64748B", 14));

        lblPublishedIcon.setGraphic(
                icon(Feather.SEND, "#2563EB", 14));

        lblEvaluationIcon.setGraphic(
                icon(Feather.CLIPBOARD, "#D97706", 14));

        lblAwardedIcon.setGraphic(
                icon(Feather.AWARD, "#168B70", 14));

        btnViewDetails.setGraphic(
                icon(Feather.EYE, "#142D49", 14));
    }

    private void setupTable() {

        colReference.setCellValueFactory(data ->
                new SimpleStringProperty(
                        safe(data.getValue()
                                .getTenderReferenceNumber())));

        colTitle.setCellValueFactory(data ->
                new SimpleStringProperty(
                        safe(data.getValue()
                                .getTenderTitle())));

        colProject.setCellValueFactory(data ->
                new SimpleStringProperty(
                        data.getValue().getProject() == null
                        ? "-"
                        : safe(data.getValue().getProject()
                                .getProjectName())));

        colDeadline.setCellValueFactory(data ->
                new SimpleStringProperty(
                        data.getValue().getSubmissionDeadline() == null
                        ? "-"
                        : data.getValue().getSubmissionDeadline()
                                .toString()));

        colOffers.setCellValueFactory(data ->
                new SimpleStringProperty(
                        String.valueOf(
                                offerCounts.getOrDefault(
                                        data.getValue().getTenderId(),
                                        0L))));

        colStatus.setCellValueFactory(data ->
                new SimpleStringProperty(
                        safe(data.getValue().getTenderStatus())));

        setupStatusColumn();
        setupDeadlineColumn();
        setupActionsColumn();

        tblTenders.getSelectionModel()
                .selectedItemProperty()
                .addListener((obs, oldValue, newValue) ->
                        btnViewDetails.setDisable(newValue == null));

        tblTenders.setRowFactory(table -> {

            TableRow<Tender> row = new TableRow<>();

            row.setOnMouseClicked(event -> {

                if (event.getClickCount() == 2
                        && !row.isEmpty()) {

                    openTenderDetails(row.getItem());
                }
            });

            return row;
        });
    }

    private void setupStatusColumn() {

        colStatus.setCellFactory(column ->
                new TableCell<Tender, String>() {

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
                String foreground;

                switch (status) {

                    case "Awarded":
                        background = "#E6F4EF";
                        foreground = "#168B70";
                        break;

                    case "Published":
                        background = "#E8F0FE";
                        foreground = "#2563EB";
                        break;

                    case "Under Evaluation":
                        background = "#FFF3D6";
                        foreground = "#B7791F";
                        break;

                    default:
                        background = "#F1F5F9";
                        foreground = "#64748B";
                }

                badge.setStyle(
                        "-fx-background-color: " + background + ";"
                        + "-fx-text-fill: " + foreground + ";"
                        + "-fx-background-radius: 20;"
                        + "-fx-padding: 4 9;"
                        + "-fx-font-size: 10px;"
                        + "-fx-font-weight: bold;"
                );

                setGraphic(badge);
            }
        });
    }

    private void setupDeadlineColumn() {

    colDeadline.setCellFactory(column ->
            new TableCell<Tender, String>() {

        @Override
        protected void updateItem(String value, boolean empty) {

            super.updateItem(value, empty);

            setText(null);
            setStyle("");

            getStyleClass().removeAll(
                    "deadline-overdue",
                    "deadline-upcoming"
            );

            if (empty || value == null) {
                return;
            }

            setText(value);

            Tender tender = getTableRow() == null
                    ? null : getTableRow().getItem();

            if (tender == null) {
                return;
            }

            LocalDate deadline = tender.getSubmissionDeadline();

            if (deadline != null
                    && "Published".equals(tender.getTenderStatus())) {

                if (deadline.isBefore(LocalDate.now())) {

                    getStyleClass().add("deadline-overdue");

                } else if (!deadline.isAfter(
                        LocalDate.now().plusDays(7))) {

                    getStyleClass().add("deadline-upcoming");
                }
            }
        }
    });
}

    private void setupActionsColumn() {

        colActions.setCellFactory(column ->
                new TableCell<Tender, Void>() {

            private final Button view = new Button();
            private final Button edit = new Button();

            private final HBox actions = new HBox(8, view, edit);

            {
                view.setGraphic(
                        icon(Feather.EYE, "#168B70", 16));

                edit.setGraphic(
                        icon(Feather.EDIT_2, "#64748B", 15));

                view.setStyle(
                        "-fx-background-color: transparent;"
                        + "-fx-cursor: hand;"
                        + "-fx-padding: 4;");

                edit.setStyle(
                        "-fx-background-color: transparent;"
                        + "-fx-cursor: hand;"
                        + "-fx-padding: 4;");

                view.setTooltip(new Tooltip("View Tender"));
                edit.setTooltip(new Tooltip("Edit Tender"));

                actions.setAlignment(Pos.CENTER_LEFT);

                view.setOnAction(event -> {

                    Tender tender = getTableRow().getItem();

                    if (tender != null) {
                        openTenderDetails(tender);
                    }
                });

                edit.setOnAction(event -> {

                    Tender tender = getTableRow().getItem();

                    if (tender != null) {
                        showTenderForm(tender);
                    }
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {

                super.updateItem(item, empty);

                setGraphic(empty ? null : actions);
            }
        });
    }

    private void setupFilters() {

        cmbStatus.getItems().add(ALL_STATUSES);
        cmbStatus.getItems().addAll(
        "Pending Tenders",
        "Upcoming Deadlines"
);
        cmbStatus.getItems().addAll(STATUSES);
        cmbStatus.setValue(ALL_STATUSES);

        txtSearch.textProperty()
                .addListener((obs, oldValue, newValue) ->
                        applyFilters());

        cmbStatus.valueProperty()
                .addListener((obs, oldValue, newValue) -> {

                    applyFilters();
                    updateWorkflowSelection();
                });
    }

    private void setupWorkflow() {

        cardPreparation.setOnMouseClicked(event ->
                selectStage("Preparation"));

        cardPublished.setOnMouseClicked(event ->
                selectStage("Published"));

        cardEvaluation.setOnMouseClicked(event ->
                selectStage("Under Evaluation"));

        cardAwarded.setOnMouseClicked(event ->
                selectStage("Awarded"));
    }

    private void selectStage(String status) {

        if (status.equals(cmbStatus.getValue())) {
            cmbStatus.setValue(ALL_STATUSES);
        } else {
            cmbStatus.setValue(status);
        }
    }

    private void updateWorkflowSelection() {

        List<VBox> stages = Arrays.asList(
                cardPreparation,
                cardPublished,
                cardEvaluation,
                cardAwarded
        );

        for (VBox stage : stages) {
            stage.getStyleClass().remove("workflow-step-active");
        }

        String status = cmbStatus.getValue();

        if (status == null) {
            return;
        }

        switch (status) {

            case "Preparation":
                cardPreparation.getStyleClass()
                        .add("workflow-step-active");
                break;

            case "Published":
                cardPublished.getStyleClass()
                        .add("workflow-step-active");
                break;

            case "Under Evaluation":
                cardEvaluation.getStyleClass()
                        .add("workflow-step-active");
                break;

            case "Awarded":
                cardAwarded.getStyleClass()
                        .add("workflow-step-active");
                break;
        }
    }

    public void reloadTenders() {

        try {

if (workspaceProject == null) {

    allTenders = tenderDAO.getAllTenders();

} else {

    allTenders = new ArrayList<>();

    Tender tender = tenderDAO.getTenderByProjectId(
            workspaceProject.getProjectId());

    if (tender != null) {

        allTenders.add(tender);
    }

    btnAddTender.setDisable(tender != null);
}
            offerCounts.clear();

            for (Tender tender : allTenders) {

                offerCounts.put(
                        tender.getTenderId(),
                        tenderDAO.getOfferCount(tender.getTenderId())
                );
            }

            for (Tender tender : allTenders) {

                String status = tender.getTenderStatus();

                if (status != null
                        && !status.trim().isEmpty()
                        && !cmbStatus.getItems().contains(status)) {

                    cmbStatus.getItems().add(status);
                }
            }

            updateWorkflowCounts();
            applyFilters();

        } catch (SQLException e) {

            showError("Unable to load tenders.", e);
        }
    }

    private void updateWorkflowCounts() {

        lblTotalTenders.setText(
                allTenders.size() + " Tenders");

        lblPreparationCount.setText(
                String.valueOf(countStatus("Preparation")));

        lblPublishedCount.setText(
                String.valueOf(countStatus("Published")));

        lblEvaluationCount.setText(
                String.valueOf(countStatus("Under Evaluation")));

        lblAwardedCount.setText(
                String.valueOf(countStatus("Awarded")));
    }

    private long countStatus(String status) {

        return allTenders.stream()
                .filter(t -> status.equals(t.getTenderStatus()))
                .count();
    }

    private void applyFilters() {

    String search = txtSearch.getText() == null
            ? ""
            : txtSearch.getText().trim()
                    .toLowerCase(Locale.ROOT);

    String status = cmbStatus.getValue();

    LocalDate today = LocalDate.now();

    List<Tender> filtered = allTenders.stream()

            .filter(tender -> {

                boolean matchesStatus;

                String tenderStatus =
                        tender.getTenderStatus();

                if (status == null
                        || ALL_STATUSES.equals(status)) {

                    matchesStatus = true;

                } else if ("Pending Tenders".equals(status)) {

                    matchesStatus =
                            "Preparation".equals(tenderStatus)
                            || "Published".equals(tenderStatus)
                            || "Under Evaluation".equals(tenderStatus);

                } else if ("Upcoming Deadlines".equals(status)) {

                    LocalDate deadline =
                            tender.getSubmissionDeadline();

                    matchesStatus =
                            "Published".equals(tenderStatus)
                            && deadline != null
                            && !deadline.isBefore(today)
                            && !deadline.isAfter(today.plusDays(7));

                } else {

                    matchesStatus = status.equals(tenderStatus);
                }

                String projectName =
                        tender.getProject() == null
                        ? ""
                        : safe(tender.getProject().getProjectName());

                String searchable =
                        safe(tender.getTenderReferenceNumber()) + " "
                        + safe(tender.getTenderTitle()) + " "
                        + projectName;

                boolean matchesSearch =
                        searchable.toLowerCase(Locale.ROOT)
                                .contains(search);

                return matchesStatus && matchesSearch;

            }).collect(Collectors.toList());

    tblTenders.setItems(
            FXCollections.observableArrayList(filtered));

    lblResultCount.setText(
            "Showing " + filtered.size()
            + " of " + allTenders.size() + " tenders");

    tblTenders.getSelectionModel().clearSelection();

    btnViewDetails.setDisable(true);
}

    @FXML
    private void handleReset() {

        txtSearch.clear();
        cmbStatus.setValue(ALL_STATUSES);
        applyFilters();
        updateWorkflowSelection();
    }

    @FXML
    private void handleAddTender() {

        showTenderForm(null);
    }

    @FXML
    private void handleViewDetails() {

        Tender selected =
                tblTenders.getSelectionModel().getSelectedItem();

        if (selected != null) {
            openTenderDetails(selected);
        }
    }

    private void openTenderDetails(Tender tender) {

        try {

            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(
                            "/fxml/TenderDetails.fxml"));

            Parent root = loader.load();
            if (App.isDarkMode()) {
    root.getStyleClass().add("dark-mode");
}
            TenderDetailsController controller =
                    loader.getController();

            controller.loadTender(tender.getTenderId());

            Stage stage = new Stage();

            stage.initOwner(tblTenders.getScene().getWindow());
            stage.initModality(Modality.WINDOW_MODAL);

            stage.setTitle("Tender Details");
            stage.setScene(new Scene(root, 1000, 680));

            stage.setMinWidth(850);
            stage.setMinHeight(580);

            stage.showAndWait();

            reloadTenders();

        } catch (Exception e) {

            showError("Unable to open tender details.", e);
        }
    }

    public void showTenderForm(Tender existing) {

        boolean editing = existing != null;

        Dialog<ButtonType> dialog = new Dialog<>();

        dialog.setTitle(editing ? "Edit Tender" : "New Tender");

        dialog.initOwner(tblTenders.getScene().getWindow());
        dialog.setResizable(true);

        DialogPane pane = dialog.getDialogPane();

        pane.getStylesheets().add(
                getClass().getResource(
                        "/com/energy/pmu/styles/theme.css")
                        .toExternalForm());

        pane.getStyleClass().add("org-dialog");
        if (App.isDarkMode()) {
    pane.getStyleClass().add("dark-mode");
}

        ButtonType saveType = new ButtonType(
                editing ? "Save Changes" : "Create Tender",
                ButtonBar.ButtonData.OK_DONE);

        pane.getButtonTypes().addAll(
                saveType, ButtonType.CANCEL);

        ComboBox<Project> cmbProject = new ComboBox<>();

        cmbProject.setMaxWidth(Double.MAX_VALUE);

        cmbProject.setConverter(new StringConverter<Project>() {

            @Override
            public String toString(Project project) {

                if (project == null) {
                    return "";
                }

                return safe(project.getProjectName());
            }

            @Override
            public Project fromString(String value) {
                return null;
            }
        });

        try {

            if (editing) {

                cmbProject.getItems().add(existing.getProject());
                cmbProject.setValue(existing.getProject());
                cmbProject.setDisable(true);

            } else {

               if (workspaceProject == null) {

    cmbProject.getItems().addAll(
            tenderDAO.getAvailableProjects());

} else {

    List<Project> availableProjects =
            tenderDAO.getAvailableProjects();

    availableProjects.stream()
            .filter(p -> p.getProjectId()
                    == workspaceProject.getProjectId())
            .findFirst()
            .ifPresent(p -> {

                cmbProject.getItems().add(p);

                cmbProject.setValue(p);

                cmbProject.setDisable(true);
            });
}

                if (cmbProject.getItems().isEmpty()) {

                    showWarning(
                            "All existing projects already have a tender.");

                    return;
                }
            }

        } catch (SQLException e) {

            showError("Unable to load projects.", e);
            return;
        }

        TextField reference = new TextField();
        TextField title = new TextField();
        TextField channel = new TextField();

        reference.setPromptText("Tender reference number");
        title.setPromptText("Tender title");
        channel.setPromptText("Website, newspaper, portal...");

        ComboBox<String> status = new ComboBox<>();

        status.getItems().addAll(
                "Preparation",
                "Published",
                "Under Evaluation"
        );

        status.setMaxWidth(Double.MAX_VALUE);
        status.setValue("Preparation");

        DatePicker preparation = new DatePicker();
        DatePicker announcement = new DatePicker();
        DatePicker opening = new DatePicker();
        DatePicker deadline = new DatePicker();
        DatePicker evaluation = new DatePicker();
        DatePicker decision = new DatePicker();
        DatePicker signing = new DatePicker();
        DatePicker closure = new DatePicker();

        TextField contractedAmount = new TextField();

        contractedAmount.setEditable(false);
        contractedAmount.setPromptText(
                "Set through Award Contract");

        TextArea documents = new TextArea();

        documents.setPromptText(
                "Relevant documents or file paths...");

        documents.setPrefRowCount(3);
        documents.setWrapText(true);

        if (editing) {

            reference.setText(
                    existing.getTenderReferenceNumber());

            title.setText(existing.getTenderTitle());
            channel.setText(existing.getPublicationChannel());

            String currentStatus = existing.getTenderStatus();

            if (currentStatus != null
                    && !status.getItems().contains(currentStatus)) {

                status.getItems().add(currentStatus);
            }

            status.setValue(currentStatus);

            preparation.setValue(existing.getPreparationDate());
            announcement.setValue(existing.getAnnouncementDate());
            opening.setValue(existing.getOpeningDate());
            deadline.setValue(existing.getSubmissionDeadline());
            evaluation.setValue(existing.getEvaluationDate());
            decision.setValue(existing.getDecisionDate());
            signing.setValue(existing.getContractSigningDate());
            closure.setValue(existing.getContractClosureDate());

            documents.setText(existing.getRelevantDocuments());

            if (existing.getContractedAmount() != null) {

                contractedAmount.setText(
                        existing.getContractedAmount()
                                .toPlainString());
            }

            if ("Awarded".equals(currentStatus)) {
                status.setDisable(true);
                decision.setDisable(true);
            }
        }

        if (!editing || !"Awarded".equals(status.getValue())) {

            signing.setDisable(true);
            closure.setDisable(true);
        }

        Label error = new Label();

        error.setWrapText(true);
        error.setStyle("-fx-text-fill: #DC2626;");

        Label heading = new Label(
                editing ? "Update Tender Information"
                        : "Create a New Tender");

        heading.getStyleClass().add("section-title");

        VBox form = new VBox(12);

        form.setPadding(new Insets(14));

        form.getChildren().addAll(

                heading,

                field("Project *", cmbProject),

                pair(
                        field("Tender Reference *", reference),
                        field("Tender Status *", status)
                ),

                field("Tender Title *", title),

                field("Publication Channel", channel),

                section("Tender Schedule"),

                pair(
                        field("Preparation Date", preparation),
                        field("Announcement Date", announcement)
                ),

                pair(
                        field("Submission Deadline", deadline),
                        field("Opening Date", opening)
                ),

                pair(
                        field("Evaluation Date", evaluation),
                        field("Decision Date", decision)
                ),

                section("Contract Information"),

                field("Contracted Amount", contractedAmount),

                pair(
                        field("Contract Signing Date", signing),
                        field("Contract Closure Date", closure)
                ),

                field("Relevant Documents", documents),

                error
        );

        ScrollPane scroll = new ScrollPane(form);

        scroll.setFitToWidth(true);
        scroll.setPrefViewportWidth(620);
        scroll.setPrefViewportHeight(480);

        pane.setContent(scroll);

        Button save = (Button) pane.lookupButton(saveType);

        save.getStyleClass().add("primary-button");

        save.addEventFilter(
                javafx.event.ActionEvent.ACTION, event -> {

            try {

                if (cmbProject.getValue() == null) {

                    throw new IllegalArgumentException(
                            "Please select a project.");
                }

                if (reference.getText().trim().isEmpty()
                        || title.getText().trim().isEmpty()
                        || status.getValue() == null) {

                    throw new IllegalArgumentException(
                            "Please complete all required fields.");
                }

                if (reference.getText().trim().length() > 100
                        || title.getText().trim().length() > 200
                        || channel.getText().trim().length() > 100) {

                    throw new IllegalArgumentException(
                            "One or more fields exceed the allowed length.");
                }

                validateDateOrder(
                        preparation.getValue(),
                        announcement.getValue(),
                        "Announcement cannot precede preparation.");

                validateDateOrder(
                        announcement.getValue(),
                        deadline.getValue(),
                        "Deadline cannot precede announcement.");

                validateDateOrder(
                        deadline.getValue(),
                        opening.getValue(),
                        "Opening cannot precede the submission deadline.");

                validateDateOrder(
                        opening.getValue(),
                        evaluation.getValue(),
                        "Evaluation cannot precede opening.");

                validateDateOrder(
                        evaluation.getValue(),
                        decision.getValue(),
                        "Decision cannot precede evaluation.");

                validateDateOrder(
                        decision.getValue(),
                        signing.getValue(),
                        "Contract signing cannot precede the decision.");

                validateDateOrder(
                        signing.getValue(),
                        closure.getValue(),
                        "Contract closure cannot precede signing.");

                if (closure.getValue() != null
                        && signing.getValue() == null) {

                    throw new IllegalArgumentException(
                            "Enter a contract signing date first.");
                }

                BigDecimal amount = editing
                        ? existing.getContractedAmount()
                        : null;

                Tender tender = new Tender(

                        editing ? existing.getTenderId() : 0,

                        cmbProject.getValue(),

                        reference.getText().trim(),
                        title.getText().trim(),

                        preparation.getValue(),
                        announcement.getValue(),
                        opening.getValue(),
                        deadline.getValue(),
                        evaluation.getValue(),
                        decision.getValue(),

                        nullable(channel.getText()),

                        status.getValue(),

                        nullable(documents.getText()),

                        amount,

                        signing.getValue(),
                        closure.getValue()
                );

                if (editing) {
                    tenderDAO.updateTender(tender);
                } else {
                    tenderDAO.addTender(tender);
                }

                reloadTenders();

            } catch (Exception e) {

                error.setText(e.getMessage());
                event.consume();
            }
        });

        dialog.showAndWait();
    }

    private void validateDateOrder(
            LocalDate first,
            LocalDate second,
            String message) {

        if (first != null
                && second != null
                && second.isBefore(first)) {

            throw new IllegalArgumentException(message);
        }
    }

    private VBox field(String name, Control control) {

        Label label = new Label(name);

        label.getStyleClass().add("form-label");

        control.setMaxWidth(Double.MAX_VALUE);

        VBox box = new VBox(5, label, control);

        box.setMaxWidth(Double.MAX_VALUE);

        return box;
    }

    private HBox pair(VBox first, VBox second) {

        HBox box = new HBox(12, first, second);

        HBox.setHgrow(first, Priority.ALWAYS);
        HBox.setHgrow(second, Priority.ALWAYS);

        first.setPrefWidth(290);
        second.setPrefWidth(290);

        return box;
    }

    private Label section(String title) {

        Label label = new Label(title);

        label.getStyleClass().add("section-title");

        return label;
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
    public void setTenderFilter(String filter) {

    txtSearch.clear();

    cmbStatus.setValue(filter);

    applyFilters();

    updateWorkflowSelection();
}
    public void loadProject(Project project) {

    workspaceProject = project;

    txtSearch.clear();

    cmbStatus.setValue(ALL_STATUSES);

    reloadTenders();
}
}
