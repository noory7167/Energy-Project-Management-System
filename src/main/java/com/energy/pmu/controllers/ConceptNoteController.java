
package com.energy.pmu.controllers;

import com.energy.pmu.dao.ConceptNoteDAO;
import com.energy.pmu.models.ConceptNote;
import com.energy.pmu.models.Project;

import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.stage.FileChooser;

import org.kordamp.ikonli.javafx.FontIcon;
import org.kordamp.ikonli.feather.Feather;

import java.awt.Desktop;
import java.io.File;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class ConceptNoteController {

    @FXML private VBox emptyState;
    @FXML private HBox noteContent;

    @FXML private Label lblEmptyIcon;
    @FXML private Label lblDocumentIcon;

    @FXML private Label lblProjectName;
    @FXML private Label lblReference;

    @FXML private Label lblIntroduction;
    @FXML private Label lblObjectives;
    @FXML private Label lblDescription;
    @FXML private Label lblActivities;
    @FXML private Label lblOutputs;
    @FXML private Label lblOutcomes;

    @FXML private Label lblReviewStatus;
    @FXML private Label lblApprovalStatus;
    @FXML private Label lblDonorReference;
    @FXML private Label lblReviewNotes;

    @FXML private Label lblEstimatedCost;
    @FXML private Label lblPreparationDate;
    @FXML private Label lblSubmissionDate;
    @FXML private Label lblAttachment;

    @FXML private Button btnEdit;
    @FXML private Button btnDelete;
    @FXML private Button btnOpenAttachment;

    private final ConceptNoteDAO dao =
            new ConceptNoteDAO();

    private Project project;

    private ConceptNote note;

    private final DateTimeFormatter dateFormat =
            DateTimeFormatter.ofPattern(
                    "dd MMM yyyy", Locale.ENGLISH);

    @FXML
    public void initialize() {

        lblEmptyIcon.setGraphic(
                icon(Feather.FILE_TEXT, "#CBD5E1", 55));

        lblDocumentIcon.setGraphic(
                icon(Feather.FILE_TEXT, "#168B70", 36));

        btnEdit.setGraphic(
                icon(Feather.EDIT_2, "#FFFFFF", 14));

        btnDelete.setGraphic(
                icon(Feather.TRASH_2, "#DC2626", 14));

        btnOpenAttachment.setGraphic(
                icon(Feather.PAPERCLIP, "#142D49", 14));

        btnDelete.getStyleClass().add(
                "concept-delete-button");

        show(btnEdit, false);
        show(btnDelete, false);
    }

    // Load the concept note of the selected project

    public void loadProject(Project project) {

        this.project = project;

        reload();
    }

    private void reload() {

        if (project == null) {
            return;
        }

        try {

            note = dao.getByProjectId(
                    project.getProjectId());

            render();

        } catch (Exception e) {

            note = null;

            show(emptyState, false);
            show(noteContent, false);
            show(btnEdit, false);
            show(btnDelete, false);

            showError("Unable to load concept note.", e);
        }
    }

    // Display document information

    private void render() {

        boolean exists = note != null;

        show(emptyState, !exists);
        show(noteContent, exists);
        show(btnEdit, exists);
        show(btnDelete, exists);

        if (!exists) {
            return;
        }

        lblProjectName.setText(
                safe(project.getProjectName()));

        lblReference.setText(
                safe(project.getReference()));

        lblIntroduction.setText(
                safe(note.getIntroduction()));

        lblObjectives.setText(
                safe(note.getObjectives()));

        lblDescription.setText(
                safe(note.getProjectDescription()));

        lblActivities.setText(
                safe(note.getProposedActivities()));

        lblOutputs.setText(
                safe(note.getExpectedOutputs()));

        lblOutcomes.setText(
                safe(note.getExpectedOutcomes()));

        lblReviewStatus.setText(
                safe(note.getReviewStatus()));

        lblApprovalStatus.setText(
                safe(note.getApprovalStatus()));

        styleStatus(
                lblReviewStatus, note.getReviewStatus());

        styleStatus(
                lblApprovalStatus, note.getApprovalStatus());

        lblDonorReference.setText(
                safe(note.getDonorReferenceNumber()));

        lblReviewNotes.setText(
                safe(note.getReviewNotes()));

        lblPreparationDate.setText(
                date(note.getPreparationDate()));

        lblSubmissionDate.setText(
                date(note.getSubmissionDate()));

        if (note.getEstimatedCost() == null) {

            lblEstimatedCost.setText("Not specified");

        } else {

            lblEstimatedCost.setText(
                    String.format(
                            Locale.US,
                            "%,.2f",
                            note.getEstimatedCost())
                    + " "
                    + safe(project.getBudgetCurrency()));
        }

        String attachment = note.getAttachmentPath();

        lblAttachment.setText(
                blank(attachment)
                ? "No attachment available"
                : attachment);

        btnOpenAttachment.setDisable(
                blank(attachment));
    }

    // Status styling

    private void styleStatus(Label label, String status) {

        String value = safe(status)
                .toLowerCase(Locale.ROOT);

        String background = "#F1F5F9";
        String foreground = "#64748B";

        if (value.equals("approved")
                || value.equals("reviewed")) {

            background = "#E7F4EF";
            foreground = "#168B70";

        } else if (value.contains("pending")
                || value.contains("progress")
                || value.contains("revision")
                || value.contains("under review")) {

            background = "#FFF3D6";
            foreground = "#B7791F";

        } else if (value.contains("rejected")) {

            background = "#FEE2E2";
            foreground = "#DC2626";
        }

        label.setStyle(
                "-fx-background-color: " + background + ";"
                + "-fx-text-fill: " + foreground + ";");
    }

    // Create and edit

    @FXML
    private void handleCreate() {

        if (project != null && note == null) {

            showForm(null);
        }
    }

    @FXML
    private void handleEdit() {

        if (note != null) {

            showForm(note);
        }
    }

    private void showForm(ConceptNote existing) {

        boolean editing = existing != null;

        Dialog<ButtonType> dialog = new Dialog<>();

        dialog.setTitle(
                editing
                ? "Edit Concept Note"
                : "Create Concept Note");

        dialog.initOwner(
                emptyState.getScene().getWindow());

        dialog.setResizable(true);

        DialogPane pane = dialog.getDialogPane();

        pane.getStylesheets().add(
                getClass().getResource(
                        "/com/energy/pmu/styles/theme.css")
                        .toExternalForm());

        pane.getStyleClass().add("org-dialog");

        ButtonType saveType = new ButtonType(
                editing ? "Save Changes" : "Create Concept Note",
                ButtonBar.ButtonData.OK_DONE);

        pane.getButtonTypes().addAll(
                saveType, ButtonType.CANCEL);

        // Document content

        TextArea introduction = area(
                "Introduce the proposed project...");

        TextArea objectives = area(
                "Define the project objectives...");

        TextArea description = area(
                "Describe the proposed project...");

        TextArea activities = area(
                "List the proposed activities...");

        TextArea outputs = area(
                "Describe the expected outputs...");

        TextArea outcomes = area(
                "Describe the expected outcomes...");

        // Financial information

        TextField cost = new TextField();

        cost.setPromptText("Estimated project cost");

        // Document dates

        DatePicker preparation = new DatePicker();

        preparation.setValue(LocalDate.now());

        DatePicker submission = new DatePicker();

        // Review and approval

        ComboBox<String> review = new ComboBox<>();

        review.getItems().addAll(
                "Not Reviewed",
                "Under Review",
                "Reviewed",
                "Revision Required");

        review.setEditable(true);

        review.setValue("Not Reviewed");

        ComboBox<String> approval = new ComboBox<>();

        approval.getItems().addAll(
                "Pending",
                "Approved",
                "Rejected");

        approval.setEditable(true);

        approval.setValue("Pending");

        TextField donorReference = new TextField();

        donorReference.setPromptText(
                "Donor reference number");

        TextArea reviewNotes = area(
                "Review notes and feedback...");

        // Attachment

        TextField attachment = new TextField();

        attachment.setPromptText(
                "Select supporting document...");

        Button browse = new Button("Browse");

        browse.getStyleClass().add(
                "secondary-button");

        browse.setOnAction(event -> {

            FileChooser chooser = new FileChooser();

            chooser.setTitle(
                    "Select Concept Note Attachment");

            File file = chooser.showOpenDialog(
                    pane.getScene().getWindow());

            if (file != null) {

                attachment.setText(
                        file.getAbsolutePath());
            }
        });

        Button removeAttachment = new Button("Clear");

        removeAttachment.getStyleClass().add(
                "secondary-button");

        removeAttachment.setOnAction(
                event -> attachment.clear());

        HBox attachmentBox = new HBox(
                8, attachment, browse, removeAttachment);

        HBox.setHgrow(attachment, Priority.ALWAYS);

        // Fill existing values when editing

        if (editing) {

            introduction.setText(
                    existing.getIntroduction());

            objectives.setText(
                    existing.getObjectives());

            description.setText(
                    existing.getProjectDescription());

            activities.setText(
                    existing.getProposedActivities());

            outputs.setText(
                    existing.getExpectedOutputs());

            outcomes.setText(
                    existing.getExpectedOutcomes());

            cost.setText(
                    existing.getEstimatedCost() == null
                    ? ""
                    : existing.getEstimatedCost()
                            .toPlainString());

            preparation.setValue(
                    existing.getPreparationDate());

            submission.setValue(
                    existing.getSubmissionDate());

            review.setValue(
                    existing.getReviewStatus());

            approval.setValue(
                    existing.getApprovalStatus());

            donorReference.setText(
                    existing.getDonorReferenceNumber());

            reviewNotes.setText(
                    existing.getReviewNotes());

            attachment.setText(
                    existing.getAttachmentPath());
        }

        Label error = new Label();

        error.setWrapText(true);

        error.setStyle(
                "-fx-text-fill: #DC2626;");

        // Form sections

        VBox form = new VBox(
                14,

                section(project.getProjectName()),

                new Separator(),

                section("01 — Project Proposal"),

                field("Introduction", introduction),

                field("Project Objectives", objectives),

                field("Project Description", description),

                field("Proposed Activities", activities),

                field("Expected Outputs", outputs),

                field("Expected Outcomes", outcomes),

                new Separator(),

                section("02 — Financial Information"),

                field(
                        "Estimated Cost ("
                        + safe(project.getBudgetCurrency())
                        + ")",
                        cost),

                new Separator(),

                section("03 — Document Timeline"),

                pair(
                        field("Preparation Date", preparation),
                        field("Submission Date", submission)),

                new Separator(),

                section("04 — Review & Approval"),

                pair(
                        field("Review Status", review),
                        field("Approval Status", approval)),

                field("Donor Reference Number",
                        donorReference),

                field("Review Notes", reviewNotes),

                new Separator(),

                section("05 — Supporting Document"),

                field("Attachment", attachmentBox),

                error
        );

        form.setPadding(new Insets(18));

        ScrollPane scroll = new ScrollPane(form);

        scroll.setFitToWidth(true);

        scroll.setPrefViewportWidth(650);

        scroll.setPrefViewportHeight(500);

        pane.setContent(scroll);

        Button save = (Button) pane.lookupButton(saveType);

        save.getStyleClass().add("primary-button");

        // Validate and save

        save.addEventFilter(
                javafx.event.ActionEvent.ACTION, event -> {

            try {

                BigDecimal estimatedCost = null;

                if (!blank(cost.getText())) {

                    try {

                        estimatedCost = new BigDecimal(
                                cost.getText().trim());

                    } catch (NumberFormatException e) {

                        throw new IllegalArgumentException(
                                "Enter a valid estimated cost.");
                    }

                    if (estimatedCost.signum() < 0
                            || estimatedCost.scale() > 2
                            || estimatedCost.compareTo(
                                    new BigDecimal(
                                            "9999999999.99")) > 0) {

                        throw new IllegalArgumentException(
                                "Estimated cost must be positive or zero "
                                + "with up to two decimal places.");
                    }

                    if (blank(project.getBudgetCurrency())) {

                        throw new IllegalArgumentException(
                                "Set the project budget currency first.");
                    }
                }

                LocalDate preparationDate =
                        preparation.getValue();

                LocalDate submissionDate =
                        submission.getValue();

                if (preparationDate != null
                        && submissionDate != null
                        && submissionDate.isBefore(
                                preparationDate)) {

                    throw new IllegalArgumentException(
                            "Submission date cannot be before "
                            + "preparation date.");
                }

                String reviewStatus = nullable(
                        review.getEditor().getText());

                String approvalStatus = nullable(
                        approval.getEditor().getText());

                String reference = nullable(
                        donorReference.getText());

                if (reference != null
                        && reference.length() > 100) {

                    throw new IllegalArgumentException(
                            "Donor reference cannot exceed "
                            + "100 characters.");
                }

                if ((reviewStatus != null
                        && reviewStatus.length() > 50)
                        || (approvalStatus != null
                        && approvalStatus.length() > 50)) {

                    throw new IllegalArgumentException(
                            "Status cannot exceed 50 characters.");
                }

                ConceptNote updated = new ConceptNote(

                        editing
                        ? existing.getConceptNoteId() : 0,

                        project,

                        nullable(introduction.getText()),

                        nullable(objectives.getText()),

                        nullable(description.getText()),

                        nullable(activities.getText()),

                        nullable(outputs.getText()),

                        nullable(outcomes.getText()),

                        estimatedCost,

                        nullable(attachment.getText()),

                        preparationDate,

                        submissionDate,

                        reviewStatus,

                        approvalStatus,

                        reference,

                        nullable(reviewNotes.getText())
                );

                if (editing) {

                    dao.updateConceptNote(updated);

                } else {

                    dao.addConceptNote(updated);
                }

                reload();

            } catch (Exception e) {

                error.setText(
                        e.getMessage() == null
                        ? "Unable to save concept note."
                        : e.getMessage());

                event.consume();
            }
        });

        dialog.showAndWait();
    }

    // Delete concept note

    @FXML
    private void handleDelete() {

        if (note == null) {
            return;
        }

        Alert alert = new Alert(
                Alert.AlertType.CONFIRMATION);

        alert.setTitle("Delete Concept Note");

        alert.setHeaderText(
                "Delete this project's concept note?");

        alert.setContentText(
                "The concept note record will be permanently deleted.");

        boolean confirmed = alert.showAndWait()
                .filter(button -> button == ButtonType.OK)
                .isPresent();

        if (!confirmed) {
            return;
        }

        try {

            dao.deleteConceptNote(
                    note.getConceptNoteId());

            reload();

        } catch (Exception e) {

            showError(
                    "Unable to delete concept note.", e);
        }
    }

    // Open supporting document

    @FXML
    private void handleOpenAttachment() {

        if (note == null
                || blank(note.getAttachmentPath())) {

            return;
        }

        try {

            File file = new File(
                    note.getAttachmentPath().trim());

            if (!file.isFile()) {

                throw new IllegalArgumentException(
                        "Attachment file was not found.");
            }

            if (!Desktop.isDesktopSupported()
                    || !Desktop.getDesktop()
                            .isSupported(Desktop.Action.OPEN)) {

                throw new IllegalArgumentException(
                        "Opening attachments is not supported.");
            }

            Desktop.getDesktop().open(file);

        } catch (Exception e) {

            showError("Unable to open attachment.", e);
        }
    }

    // Helpers

    private FontIcon icon(
            Feather feather, String color, int size) {

        FontIcon icon = new FontIcon(feather);

        icon.setIconColor(Color.web(color));

        icon.setIconSize(size);

        return icon;
    }

    private void show(Node node, boolean visible) {

        node.setVisible(visible);

        node.setManaged(visible);
    }

    private boolean blank(String value) {

        return value == null
                || value.trim().isEmpty();
    }

    private String safe(String value) {

        return blank(value)
                ? "Not specified" : value;
    }

    private String nullable(String value) {

        return blank(value)
                ? null : value.trim();
    }

    private String date(LocalDate value) {

        return value == null
                ? "Not specified"
                : value.format(dateFormat);
    }

    private TextArea area(String prompt) {

        TextArea area = new TextArea();

        area.setPromptText(prompt);

        area.setWrapText(true);

        area.setPrefRowCount(3);

        return area;
    }

    private Label section(String text) {

        Label label = new Label(text);

        label.getStyleClass().add("section-title");

        label.setWrapText(true);

        return label;
    }

    private VBox field(String title, Node control) {

        Label label = new Label(title);

        label.getStyleClass().add("form-label");

        if (control instanceof Region) {

            ((Region) control)
                    .setMaxWidth(Double.MAX_VALUE);
        }

        return new VBox(6, label, control);
    }

    private HBox pair(VBox first, VBox second) {

        HBox box = new HBox(12, first, second);

        HBox.setHgrow(first, Priority.ALWAYS);

        HBox.setHgrow(second, Priority.ALWAYS);

        first.setPrefWidth(300);

        second.setPrefWidth(300);

        return box;
    }

    private void showError(
            String message, Exception e) {

        Alert alert = new Alert(
                Alert.AlertType.ERROR);

        alert.setTitle("Concept Note");

        alert.setHeaderText(message);

        alert.setContentText(e.getMessage());

        alert.showAndWait();

        e.printStackTrace();
    }
}
