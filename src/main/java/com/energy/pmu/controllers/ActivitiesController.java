
package com.energy.pmu.controllers;

import com.energy.pmu.dao.ActivityDAO;
import com.energy.pmu.models.ProjectActivity;
import com.energy.pmu.models.Project;
import com.energy.pmu.models.AppUser;
import com.energy.pmu.security.UserSession;

import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.stage.FileChooser;
import javafx.util.StringConverter;

import org.kordamp.ikonli.javafx.FontIcon;
import org.kordamp.ikonli.feather.Feather;

import java.awt.Desktop;
import java.io.File;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

public class ActivitiesController {

    @FXML private Label lblActivityCount;
    @FXML private TextField txtSearch;
    @FXML private ComboBox<String> cmbType;
    @FXML private ComboBox<Project> cmbProject;

    @FXML private SplitPane splitWorkspace;
    @FXML private ScrollPane timelineScroll;
    @FXML private VBox timelineContainer;

    @FXML private Label lblTimelineIcon;
    @FXML private Label lblEmptyIcon;

    @FXML private VBox emptyDetails;
    @FXML private VBox detailsContent;

    @FXML private Label lblDetailType;
    @FXML private Label lblDetailStatus;
    @FXML private Label lblDetailName;
    @FXML private Label lblDetailProject;
    @FXML private Label lblDetailDate;
    @FXML private Label lblRecordedBy;
    @FXML private Label lblDescription;

    @FXML private VBox siteVisitSection;
    @FXML private Label lblResponsiblePerson;
    @FXML private Label lblFindings;

    @FXML private VBox assessmentSection;
    @FXML private Label lblAssessmentOutcome;

    @FXML private VBox progressSection;
    @FXML private Label lblAchievement;
    @FXML private Label lblIndicatorValues;
    @FXML private ProgressBar achievementBar;
    @FXML private Label lblTargetIndicator;
    @FXML private Label lblAchievedValue;

    @FXML private VBox handoverSection;
    @FXML private Label lblHandoverDate;

    @FXML private Label lblRecommendations;
    @FXML private Label lblAttachments;

    @FXML private Button btnAddActivity;
    @FXML private Button btnEditActivity;
    @FXML private Button btnDeleteActivity;
    @FXML private Button btnOpenProject;
    @FXML private Button btnOpenAttachment;
    @FXML private VBox activitiesHero;

private Project workspaceProject;

    private final ActivityDAO dao = new ActivityDAO();

    private List<ProjectActivity> allActivities =
            new ArrayList<>();

    private List<Project> projects = new ArrayList<>();

    private ProjectActivity selectedActivity;

    private HBox selectedRow;

    private boolean loading;

    private final DateTimeFormatter dateFormat =
            DateTimeFormatter.ofPattern(
                    "dd MMM yyyy", Locale.ENGLISH);

    private final DateTimeFormatter monthFormat =
            DateTimeFormatter.ofPattern(
                    "MMMM yyyy", Locale.ENGLISH);

    private static final String[] ACTIVITY_TYPES = {
        "Site Visit",
        "Assessment",
        "Progress",
        "Handover"
    };

    @FXML
    public void initialize() {

        setupIcons();
        setupFilters();
        reload();
    }

    // Icons

    private FontIcon icon(
            Feather feather, String color, int size) {

        FontIcon icon = new FontIcon(feather);

        icon.setIconColor(Color.web(color));
        icon.setIconSize(size);

        return icon;
    }

    private void setupIcons() {

        lblTimelineIcon.setGraphic(
                icon(Feather.ACTIVITY, "#168B70", 23));

        lblEmptyIcon.setGraphic(
                icon(Feather.CLIPBOARD, "#CBD5E1", 55));

        btnEditActivity.setGraphic(
                icon(Feather.EDIT_2, "#FFFFFF", 14));

        btnDeleteActivity.setGraphic(
                icon(Feather.TRASH_2, "#DC2626", 14));

        btnOpenProject.setGraphic(
                icon(Feather.EXTERNAL_LINK, "#142D49", 14));

        btnOpenAttachment.setGraphic(
                icon(Feather.PAPERCLIP, "#142D49", 14));
    }

    private Feather activityIcon(String type) {

        switch (safe(type)) {

            case "Site Visit":
                return Feather.MAP_PIN;

            case "Assessment":
                return Feather.CLIPBOARD;

            case "Progress":
                return Feather.TRENDING_UP;

            case "Handover":
                return Feather.CHECK_CIRCLE;

            default:
                return Feather.ACTIVITY;
        }
    }

   private String activityColor(String type) {

    switch (safe(type)) {

        case "Site Visit":
            return "#3977B8";

        case "Assessment":
            return "#B58A42";

        case "Progress":
            return "#398F7E";

        case "Handover":
            return "#9271B5";

        default:
            return "#84949A";
    }
}

    // Filters

    private void setupFilters() {

        cmbType.getItems().add("All Types");

        cmbType.getItems().addAll(ACTIVITY_TYPES);

        cmbType.setValue("All Types");

        cmbProject.setConverter(projectConverter());

        txtSearch.textProperty().addListener(
                (obs, oldValue, newValue) -> applyFilters());

        cmbType.valueProperty().addListener(
                (obs, oldValue, newValue) -> applyFilters());

        cmbProject.valueProperty().addListener(
                (obs, oldValue, newValue) -> applyFilters());
    }

    private StringConverter<Project> projectConverter() {

        return new StringConverter<Project>() {

            @Override
            public String toString(Project project) {

                return project == null
                        ? ""
                        : project.getProjectName();
            }

            @Override
            public Project fromString(String value) {

                return null;
            }
        };
    }

    
private void reload() {

    int previousId = selectedActivity == null
            ? -1 : selectedActivity.getActivityId();

    Project previousProject = cmbProject.getValue();

    loading = true;

    try {

        if (workspaceProject == null) {

            allActivities = dao.getAllActivities();

            projects = dao.getProjects();

        } else {

            allActivities = dao.getActivitiesByProjectId(
                    workspaceProject.getProjectId());

            projects = Collections.singletonList(
                    workspaceProject);
        }

        cmbProject.getItems().setAll(projects);

        cmbProject.setValue(null);

        if (workspaceProject != null) {

            cmbProject.setValue(workspaceProject);

        } else if (previousProject != null) {

            for (Project project : projects) {

                if (project.getProjectId()
                        == previousProject.getProjectId()) {

                    cmbProject.setValue(project);

                    break;
                }
            }
        }

        btnAddActivity.setDisable(false);

    } catch (Exception e) {

        allActivities = new ArrayList<>();

        projects = new ArrayList<>();

        cmbProject.getItems().clear();

        btnAddActivity.setDisable(true);

        showError("Unable to load activities.", e);

    } finally {

        loading = false;
    }

    applyFilters(previousId);
}


    private void applyFilters() {

        if (loading) {
            return;
        }

        int id = selectedActivity == null
                ? -1 : selectedActivity.getActivityId();

        applyFilters(id);
    }

    private void applyFilters(int preferredId) {

        String search = txtSearch.getText() == null
                ? ""
                : txtSearch.getText().trim()
                        .toLowerCase(Locale.ROOT);

        String type = cmbType.getValue();

        Project project = cmbProject.getValue();

        List<ProjectActivity> filtered =
                allActivities.stream()

                .filter(activity -> {

                    boolean matchesType =
                            type == null
                            || "All Types".equals(type)
                            || type.equals(
                                    activity.getActivityType());

                    boolean matchesProject =
                            project == null
                            || (activity.getProject() != null
                            && activity.getProject().getProjectId()
                            == project.getProjectId());

                    String searchable =
                            safe(activity.getActivityName()) + " "
                            + safe(activity.getActivityType()) + " "
                            + projectName(activity) + " "
                            + safe(activity.getDescription());

                    boolean matchesSearch =
                            searchable.toLowerCase(Locale.ROOT)
                                    .contains(search);

                    return matchesType
                            && matchesProject
                            && matchesSearch;

                }).collect(Collectors.toList());

        lblActivityCount.setText(
                "Showing " + filtered.size()
                + " of " + allActivities.size()
                + " activities");

        renderTimeline(filtered, preferredId);
    }

    @FXML
private void handleReset() {

    loading = true;

    txtSearch.clear();

    cmbType.setValue("All Types");

    cmbProject.setValue(workspaceProject);

    loading = false;

    applyFilters();
}

    // Timeline

    private void renderTimeline(
            List<ProjectActivity> activities,
            int preferredId) {

        timelineContainer.getChildren().clear();

        selectedActivity = null;
        selectedRow = null;

        String previousMonth = "";

        HBox firstRow = null;
        ProjectActivity firstActivity = null;

        HBox preferredRow = null;
        ProjectActivity preferredActivity = null;

        for (ProjectActivity activity : activities) {

            String month = activity.getActivityDate() == null
                    ? "Undated Activities"
                    : activity.getActivityDate()
                            .format(monthFormat);

            if (!month.equals(previousMonth)) {

                Label monthLabel = new Label(month);

                monthLabel.getStyleClass().add(
                        "activity-timeline-date");

                timelineContainer.getChildren()
                        .add(monthLabel);

                previousMonth = month;
            }

            HBox row = createTimelineRow(activity);

            timelineContainer.getChildren().add(row);

            if (firstRow == null) {

                firstRow = row;
                firstActivity = activity;
            }

            if (activity.getActivityId() == preferredId) {

                preferredRow = row;
                preferredActivity = activity;
            }
        }

        if (activities.isEmpty()) {

            Label empty = new Label(
                    "No matching activities found.");

            empty.setWrapText(true);

            empty.getStyleClass().add("small-text");

            empty.setPadding(new Insets(20));

            timelineContainer.getChildren().add(empty);

            showEmptyDetails();

        } else if (preferredActivity != null) {

            selectActivity(preferredActivity, preferredRow);

        } else {

            selectActivity(firstActivity, firstRow);
        }
    }

    private HBox createTimelineRow(
            ProjectActivity activity) {

        String type = activity.getActivityType();

        String color = activityColor(type);

        StackPane iconBox = new StackPane(
                icon(activityIcon(type), color, 18));

        iconBox.setMinSize(38, 38);
        iconBox.setPrefSize(38, 38);
        iconBox.setMaxSize(38, 38);

        iconBox.setStyle(
                "-fx-background-color: " + color + "18;"
                + "-fx-background-radius: 20;");

        Label name = new Label(
                safe(activity.getActivityName()));

        name.setWrapText(true);

        name.getStyleClass().add(
                "activity-timeline-name");

        Label project = new Label(projectName(activity));

        project.setWrapText(true);

        project.getStyleClass().add(
                "activity-timeline-project");

        Label meta = new Label(
                safe(type) + "  •  "
                + date(activity.getActivityDate()));

        meta.setWrapText(true);

        meta.getStyleClass().add(
                "activity-timeline-meta");

        VBox information = new VBox(
                5, name, project, meta);

        HBox.setHgrow(information, Priority.ALWAYS);

        HBox row = new HBox(
                12, iconBox, information);

        row.setAlignment(Pos.CENTER_LEFT);

        row.getStyleClass().add(
                "activity-timeline-item");

        row.setCursor(Cursor.HAND);

        row.setOnMouseClicked(event ->
                selectActivity(activity, row));

        return row;
    }

    private void selectActivity(
            ProjectActivity activity, HBox row) {

        if (selectedRow != null) {

            selectedRow.getStyleClass().remove(
                    "activity-timeline-item-selected");
        }

        selectedActivity = activity;

        selectedRow = row;

        row.getStyleClass().add(
                "activity-timeline-item-selected");

        showActivityDetails(activity);
    }

    // Details

    private void showEmptyDetails() {

        selectedActivity = null;

        showSection(emptyDetails, true);

        showSection(detailsContent, false);
    }

    private void showSection(Node node, boolean show) {

        node.setVisible(show);

        node.setManaged(show);
    }

    private void showActivityDetails(
            ProjectActivity activity) {

        showSection(emptyDetails, false);

        showSection(detailsContent, true);

        String type = activity.getActivityType();

        lblDetailType.setText(safe(type));

        lblDetailType.setStyle("");

lblDetailType.getStyleClass().removeAll(
        "activity-site-visit",
        "activity-assessment",
        "activity-progress",
        "activity-handover"
);

switch (safe(type)) {

    case "Site Visit":
        lblDetailType.getStyleClass().add("activity-site-visit");
        break;

    case "Assessment":
        lblDetailType.getStyleClass().add("activity-assessment");
        break;

    case "Progress":
        lblDetailType.getStyleClass().add("activity-progress");
        break;

    case "Handover":
        lblDetailType.getStyleClass().add("activity-handover");
        break;
}

        lblDetailStatus.setText(
                safe(activity.getActivityStatus()));

        lblDetailName.setText(
                safe(activity.getActivityName()));

        lblDetailProject.setText(projectName(activity));

        lblDetailDate.setText(
                date(activity.getActivityDate()));

        lblRecordedBy.setText(
                activity.getUser() == null
                ? "-"
                : safe(activity.getUser().getFullName()));

        lblDescription.setText(
                safe(activity.getDescription()));

        lblRecommendations.setText(
                safe(activity.getRecommendations()));

        lblAttachments.setText(
                safe(activity.getRelevantAttachments()));

        btnOpenAttachment.setDisable(
                blank(activity.getRelevantAttachments()));

        showSection(siteVisitSection,
                "Site Visit".equals(type));

        showSection(assessmentSection,
                "Assessment".equals(type));

        showSection(progressSection,
                "Progress".equals(type));

        showSection(handoverSection,
                "Handover".equals(type));

        lblResponsiblePerson.setText(
                safe(activity.getResponsiblePerson()));

        lblFindings.setText(
                safe(activity.getFindings()));

        lblAssessmentOutcome.setText(
                safe(activity.getAssessmentOutcome()));

        lblHandoverDate.setText(
                date(activity.getActivityDate()));

        if ("Progress".equals(type)) {

            updateProgress(activity);
        }

        btnEditActivity.setDisable(
                !canModify(activity));

        btnDeleteActivity.setDisable(
                !canModify(activity));
    }

    private void updateProgress(
            ProjectActivity activity) {

        BigDecimal target =
                activity.getTargetIndicator();

        BigDecimal achieved =
                activity.getAchievedIndicatorValue();

        lblTargetIndicator.setText(number(target));

        lblAchievedValue.setText(number(achieved));

        lblIndicatorValues.setText(
                number(achieved) + " / " + number(target));

        if (target == null
                || target.signum() <= 0
                || achieved == null) {

            lblAchievement.setText("N/A");

            achievementBar.setProgress(0);

            return;
        }

        BigDecimal percentage = achieved

                .multiply(BigDecimal.valueOf(100))

                .divide(target, 1, RoundingMode.HALF_UP);

        lblAchievement.setText(
                number(percentage) + "%");

        achievementBar.setProgress(
                Math.max(0, Math.min(1,
                        percentage.doubleValue() / 100)));
    }

    // Permissions

    private boolean canModify(ProjectActivity activity) {

        if (!UserSession.isLoggedIn()) {
            return false;
        }

        if ("Monitoring and Evaluation".equals(
                UserSession.getCurrentUser().getRole())) {

            return true;
        }

        return activity.getUser() != null

                && activity.getUser().getUserId()
                == UserSession.getCurrentUser().getUserId();
    }

    // Add and Edit

    @FXML
    private void handleAddActivity() {

        if (UserSession.isLoggedIn()) {

            showActivityForm(null);
        }
    }

    @FXML
    private void handleEditActivity() {

        if (selectedActivity != null
                && canModify(selectedActivity)) {

            showActivityForm(selectedActivity);
        }
    }

    private void showActivityForm(
            ProjectActivity existing) {

        boolean editing = existing != null;

        Dialog<ButtonType> dialog = new Dialog<>();

        dialog.setTitle(
                editing ? "Edit Activity" : "New Activity");

        dialog.initOwner(
                timelineContainer.getScene().getWindow());

        dialog.setResizable(true);

        DialogPane pane = dialog.getDialogPane();

        pane.getStylesheets().add(
                getClass().getResource(
                        "/com/energy/pmu/styles/theme.css")
                        .toExternalForm());

        pane.getStyleClass().add("org-dialog");

        ButtonType saveType = new ButtonType(
                editing ? "Save Changes" : "Create Activity",
                ButtonBar.ButtonData.OK_DONE);

        pane.getButtonTypes().addAll(
                saveType, ButtonType.CANCEL);

        ComboBox<Project> project = new ComboBox<>();

        project.getItems().addAll(projects);

        project.setConverter(projectConverter());

        ComboBox<String> type = new ComboBox<>();

        type.getItems().addAll(ACTIVITY_TYPES);

        type.setValue("Site Visit");

        TextField name = new TextField();

        name.setPromptText("Activity name");

        DatePicker activityDate = new DatePicker();

        activityDate.setValue(LocalDate.now());

        ComboBox<String> status = new ComboBox<>();

        status.getItems().addAll(
                "Planned",
                "In Progress",
                "Completed",
                "Cancelled");

        status.setValue("Completed");

        TextArea description = area(
                "Describe the activity...", 3);

        TextField responsible = new TextField();

        responsible.setPromptText("Responsible person");

        TextArea findings = area(
                "Field visit findings...", 3);

        ComboBox<String> outcome = new ComboBox<>();

        outcome.getItems().addAll(
                "Suitable",
                "Suitable subject to modifications",
                "Requires further information",
                "Unsuitable");

        TextField target = new TextField();

        target.setPromptText("Target value");

        TextField achieved = new TextField();

        achieved.setPromptText("Achieved value");

        Label preview = new Label(
                "Achievement: —");

        preview.setStyle(
                "-fx-text-fill: #168B70;"
                + "-fx-font-weight: bold;");

        Runnable updatePreview = () -> {

            try {

                BigDecimal t = decimal(target.getText());

                BigDecimal a = decimal(achieved.getText());

                if (t.signum() <= 0 || a.signum() < 0) {

                    preview.setText("Achievement: —");

                    return;
                }

                BigDecimal result = a

                        .multiply(BigDecimal.valueOf(100))

                        .divide(t, 1, RoundingMode.HALF_UP);

                preview.setText(
                        "Achievement: "
                        + number(result) + "%");

            } catch (Exception e) {

                preview.setText("Achievement: —");
            }
        };

        target.textProperty().addListener(
                (obs, oldValue, newValue) ->
                        updatePreview.run());

        achieved.textProperty().addListener(
                (obs, oldValue, newValue) ->
                        updatePreview.run());

        TextArea recommendations = area(
                "Recommendations and next steps...", 3);

        TextField attachment = new TextField();

        attachment.setPromptText(
                "Select a relevant document...");

        Button browse = new Button("Browse");

        browse.getStyleClass().add("secondary-button");

        browse.setOnAction(event -> {

            FileChooser chooser = new FileChooser();

            chooser.setTitle("Select Activity Attachment");

            File file = chooser.showOpenDialog(
                    pane.getScene().getWindow());

            if (file != null) {

                attachment.setText(
                        file.getAbsolutePath());
            }
        });

        HBox attachmentBox = new HBox(
                8, attachment, browse);

        HBox.setHgrow(attachment, Priority.ALWAYS);

        VBox siteFields = new VBox(
                10,
                section("Site Visit Information"),
                field("Responsible Person *", responsible),
                field("Findings *", findings));

        VBox assessmentFields = new VBox(
                10,
                section("Assessment Information"),
                field("Assessment Outcome *", outcome));

        VBox progressFields = new VBox(
                10,
                section("Progress Indicators"),
                pair(
                        field("Target Indicator *", target),
                        field("Achieved Value *", achieved)),
                preview);

        Label handoverInfo = new Label(
                "The activity date represents "
                + "the project handover date.");

        handoverInfo.setWrapText(true);

        handoverInfo.getStyleClass().add("small-text");

        Runnable updateType = () -> {

            String selectedType = type.getValue();

            showSection(siteFields,
                    "Site Visit".equals(selectedType));

            showSection(assessmentFields,
                    "Assessment".equals(selectedType));

            showSection(progressFields,
                    "Progress".equals(selectedType));

            showSection(handoverInfo,
                    "Handover".equals(selectedType));
        };

        type.valueProperty().addListener(
                (obs, oldValue, newValue) ->
                        updateType.run());

        if (editing) {

            for (Project p : projects) {

                if (p.getProjectId()
                        == existing.getProject().getProjectId()) {

                    project.setValue(p);

                    break;
                }
            }

            type.setValue(existing.getActivityType());

            name.setText(existing.getActivityName());

            activityDate.setValue(
                    existing.getActivityDate());

            String oldStatus =
                    existing.getActivityStatus();

            if (oldStatus != null
                    && !status.getItems().contains(oldStatus)) {

                status.getItems().add(oldStatus);
            }

            status.setValue(oldStatus);

            description.setText(existing.getDescription());

            responsible.setText(
                    existing.getResponsiblePerson());

            findings.setText(existing.getFindings());

            outcome.setValue(
                    existing.getAssessmentOutcome());

            target.setText(
                    existing.getTargetIndicator() == null
                    ? ""
                    : number(existing.getTargetIndicator()));

            achieved.setText(
                    existing.getAchievedIndicatorValue() == null
                    ? ""
                    : number(
                            existing.getAchievedIndicatorValue()));

            recommendations.setText(
                    existing.getRecommendations());

            attachment.setText(
                    existing.getRelevantAttachments());

        } else if (cmbProject.getValue() != null) {

            project.setValue(cmbProject.getValue());
        }
if (workspaceProject != null) {

    project.setValue(workspaceProject);

    project.setDisable(true);
}
        updateType.run();

        Label error = new Label();

        error.setWrapText(true);

        error.setStyle("-fx-text-fill: #DC2626;");

        VBox form = new VBox(
                12,

                section("General Information"),

                field("Project *", project),

                field("Activity Name *", name),

                pair(
                        field("Activity Type *", type),
                        field("Activity Status *", status)),

                field("Activity Date *", activityDate),

                field("Description", description),

                new Separator(),

                siteFields,
                assessmentFields,
                progressFields,
                handoverInfo,

                new Separator(),

                field("Recommendations", recommendations),

                field("Relevant Attachment", attachmentBox),

                error
        );

        form.setPadding(new Insets(16));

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

                if (project.getValue() == null
                        || blank(name.getText())
                        || type.getValue() == null
                        || activityDate.getValue() == null
                        || status.getValue() == null) {

                    throw new IllegalArgumentException(
                            "Please complete all required fields.");
                }

                if (name.getText().trim().length() > 200) {

                    throw new IllegalArgumentException(
                            "Activity name cannot exceed "
                            + "200 characters.");
                }

                String selectedType = type.getValue();

                String person = null;
                String visitFindings = null;
                String assessment = null;

                BigDecimal targetValue = null;
                BigDecimal achievedValue = null;

                if ("Site Visit".equals(selectedType)) {

                    if (blank(responsible.getText())
                            || blank(findings.getText())) {

                        throw new IllegalArgumentException(
                                "Responsible person and findings "
                                + "are required for site visits.");
                    }

                    if (responsible.getText().trim()
                            .length() > 150) {

                        throw new IllegalArgumentException(
                                "Responsible person cannot exceed "
                                + "150 characters.");
                    }

                    person = nullable(responsible.getText());

                    visitFindings =
                            nullable(findings.getText());
                }

                if ("Assessment".equals(selectedType)) {

                    if (outcome.getValue() == null) {

                        throw new IllegalArgumentException(
                                "Select an assessment outcome.");
                    }

                    assessment = outcome.getValue();
                }

                if ("Progress".equals(selectedType)) {

                    targetValue = decimal(target.getText());

                    achievedValue = decimal(achieved.getText());

                    if (targetValue.signum() <= 0
                            || achievedValue.signum() < 0) {

                        throw new IllegalArgumentException(
                                "Target must be greater than zero "
                                + "and achieved value cannot be negative.");
                    }
                }

                AppUser user = editing

                        ? existing.getUser()

                        : dao.getUserById(
                                UserSession.getCurrentUser()
                                        .getUserId());

                if (user == null) {

                    throw new IllegalArgumentException(
                            "The activity user could not be found.");
                }

                if (editing && !canModify(existing)) {

                    throw new IllegalArgumentException(
                            "You cannot modify this activity.");
                }

                ProjectActivity activity = new ProjectActivity(

                        editing ? existing.getActivityId() : 0,

                        project.getValue(),

                        user,

                        name.getText().trim(),

                        selectedType,

                        activityDate.getValue(),

                        nullable(description.getText()),

                        status.getValue(),

                        person,

                        visitFindings,

                        nullable(recommendations.getText()),

                        assessment,

                        nullable(attachment.getText()),

                        targetValue,

                        achievedValue
                );

                if (editing) {

                    dao.updateActivity(activity);

                } else {

                    dao.addActivity(activity);
                }

                reload();

            } catch (Exception e) {

                error.setText(
                        e.getMessage() == null
                        ? "Unable to save activity."
                        : e.getMessage());

                event.consume();
            }
        });

        dialog.showAndWait();
    }

    // Delete

    @FXML
    private void handleDeleteActivity() {

        if (selectedActivity == null
                || !canModify(selectedActivity)) {

            return;
        }

        Alert alert = new Alert(
                Alert.AlertType.CONFIRMATION);

        alert.setTitle("Delete Activity");

        alert.setHeaderText("Delete selected activity?");

        alert.setContentText(
                "This will permanently delete "
                + safe(selectedActivity.getActivityName())
                + ".");

        boolean confirmed = alert.showAndWait()

                .filter(button -> button == ButtonType.OK)

                .isPresent();

        if (!confirmed) {
            return;
        }

        try {

            dao.deleteActivity(
                    selectedActivity.getActivityId());

            selectedActivity = null;

            reload();

        } catch (Exception e) {

            showError("Unable to delete activity.", e);
        }
    }

    // Open Project

    @FXML
    private void handleOpenProject() {

        if (selectedActivity == null
                || selectedActivity.getProject() == null) {

            return;
        }

        MainLayoutController.getInstance()

                .openProjectWorkspace(
                        selectedActivity.getProject()
                                .getProjectId());
    }

    // Open Attachment

    @FXML
    private void handleOpenAttachment() {

        if (selectedActivity == null
                || blank(selectedActivity
                        .getRelevantAttachments())) {

            return;
        }

        try {

            File file = new File(
                    selectedActivity
                            .getRelevantAttachments().trim());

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

    // Project Workspace Integration

    public void setProjectFilter(int projectId) {

        loading = true;

        txtSearch.clear();

        cmbType.setValue("All Types");

        cmbProject.setValue(null);

        for (Project project : projects) {

            if (project.getProjectId() == projectId) {

                cmbProject.setValue(project);

                break;
            }
        }

        loading = false;

        applyFilters();
    }

    // Helpers

    private String projectName(ProjectActivity activity) {

        return activity.getProject() == null
                ? "-"
                : safe(activity.getProject().getProjectName());
    }

    private String date(LocalDate date) {

        return date == null
                ? "-"
                : date.format(dateFormat);
    }

    private boolean blank(String value) {

        return value == null || value.trim().isEmpty();
    }

    private String safe(String value) {

        return blank(value) ? "-" : value;
    }

    private String nullable(String value) {

        return blank(value) ? null : value.trim();
    }

    private String number(BigDecimal value) {

        return value == null
                ? "-"
                : value.stripTrailingZeros().toPlainString();
    }

    private BigDecimal decimal(String value) {

        BigDecimal result;

        try {

            result = new BigDecimal(value.trim());

        } catch (Exception e) {

            throw new IllegalArgumentException(
                    "Enter valid numeric indicator values.");
        }

        if (result.scale() > 2
                || result.abs().compareTo(
                        new BigDecimal("9999999999.99")) > 0) {

            throw new IllegalArgumentException(
                    "Indicator values must have "
                    + "up to two decimal places "
                    + "and fit the allowed numeric range.");
        }

        return result;
    }

    private TextArea area(String prompt, int rows) {

        TextArea area = new TextArea();

        area.setPromptText(prompt);

        area.setPrefRowCount(rows);

        area.setWrapText(true);

        return area;
    }

    private Label section(String text) {

        Label label = new Label(text);

        label.getStyleClass().add("section-title");

        return label;
    }

    private VBox field(String title, Node control) {

        Label label = new Label(title);

        label.getStyleClass().add("form-label");

        if (control instanceof Region) {

            ((Region) control).setMaxWidth(Double.MAX_VALUE);
        }

        return new VBox(5, label, control);
    }

    private HBox pair(VBox first, VBox second) {

        HBox box = new HBox(12, first, second);

        HBox.setHgrow(first, Priority.ALWAYS);

        HBox.setHgrow(second, Priority.ALWAYS);

        first.setPrefWidth(280);

        second.setPrefWidth(280);

        return box;
    }

    private void showError(String message, Exception e) {

        Alert alert = new Alert(Alert.AlertType.ERROR);

        alert.setTitle("Activities & Monitoring");

        alert.setHeaderText(message);

        alert.setContentText(e.getMessage());

        alert.showAndWait();

        e.printStackTrace();
    }
    public void loadProject(Project project) {

    workspaceProject = project;

    showSection(activitiesHero, false);

    showSection(cmbProject, false);

    showSection(btnOpenProject, false);

    splitWorkspace.setPrefHeight(520);

    loading = true;

    txtSearch.clear();

    cmbType.setValue("All Types");

    loading = false;

    reload();
}
}
