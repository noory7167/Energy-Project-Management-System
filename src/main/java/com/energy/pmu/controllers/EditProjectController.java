
package com.energy.pmu.controllers;

import com.energy.pmu.dao.ProjectDAO;
import com.energy.pmu.models.Project;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Locale;
import java.util.Objects;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.paint.Color;

import org.kordamp.ikonli.feather.Feather;
import org.kordamp.ikonli.javafx.FontIcon;

public class EditProjectController {

    // Navigation and Actions

    @FXML private Button btnBack;
    @FXML private Button btnCancel;
    @FXML private Button btnSave;
    @FXML private Button btnClearActualDate;

    @FXML private Label lblEditReference;
    @FXML private Label lblProjectTitle;

    // Basic Information

    @FXML private TextField txtReference;
    @FXML private TextField txtProjectName;

    @FXML private ComboBox<String> cmbProjectType;
    @FXML private ComboBox<String> cmbArea;

    @FXML private TextArea txtDescription;
    @FXML private Label lblDescriptionCount;

    // Budget Information

    @FXML private TextField txtInitialBudget;
    @FXML private TextField txtAdjustedBudget;
    @FXML private ComboBox<String> cmbCurrency;

    @FXML private Label lblEffectiveBudget;

    // Timeline and Status

    @FXML private DatePicker dpStartDate;
    @FXML private DatePicker dpExpectedDate;
    @FXML private DatePicker dpActualDate;

    @FXML private ComboBox<String> cmbStatus;
    @FXML private Label lblDuration;

    // Icons

    @FXML private Label lblBasicIcon;
    @FXML private Label lblBudgetIcon;
    @FXML private Label lblTimelineIcon;
    @FXML private Label lblEffectiveBudgetIcon;
    @FXML private Label lblDurationIcon;

    // Validation Labels

    @FXML private Label errReference;
    @FXML private Label errProjectName;
    @FXML private Label errProjectType;
    @FXML private Label errArea;

    @FXML private Label errInitialBudget;
    @FXML private Label errAdjustedBudget;
    @FXML private Label errCurrency;

    @FXML private Label errStartDate;
    @FXML private Label errExpectedDate;
    @FXML private Label errActualDate;
    @FXML private Label errStatus;

    // Data

    private final ProjectDAO projectDAO = new ProjectDAO();

    private Project originalProject;

    private boolean loading = false;
    private boolean projectSaved = false;

    private final BigDecimal MAX_BUDGET =
            new BigDecimal("9999999999999.99");

    // =========================================
    // Initialization
    // =========================================

    @FXML
    public void initialize() {

        setupIcons();
        setupFields();
        setupErrorLabels();
        setupListeners();
        setupButtons();
        loadProjectOptions();

        btnSave.setDisable(true);
    }

    // =========================================
    // Icons
    // =========================================

    private void setupIcons() {

        btnBack.setGraphic(
                createIcon(Feather.ARROW_LEFT, 14, "#142D49")
        );

        btnCancel.setGraphic(
                createIcon(Feather.X, 14, "#64748B")
        );

        btnSave.setGraphic(
                createIcon(Feather.SAVE, 14, "#FFFFFF")
        );

        lblBasicIcon.setGraphic(
                createIcon(Feather.FILE_TEXT, 15, "#168B70")
        );

        lblBudgetIcon.setGraphic(
                createIcon(Feather.DOLLAR_SIGN, 15, "#168B70")
        );

        lblTimelineIcon.setGraphic(
                createIcon(Feather.CALENDAR, 15, "#168B70")
        );

        lblEffectiveBudgetIcon.setGraphic(
                createIcon(Feather.DOLLAR_SIGN, 18, "#168B70")
        );

        lblDurationIcon.setGraphic(
                createIcon(Feather.CALENDAR, 18, "#168B70")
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
    // Form Fields
    // =========================================

    private void setupFields() {

        cmbProjectType.setEditable(true);
        cmbArea.setEditable(true);

        cmbCurrency.getItems().setAll(
                "USD", "ILS", "EUR"
        );

        cmbStatus.getItems().setAll(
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

        dpStartDate.setEditable(false);
        dpExpectedDate.setEditable(false);
        dpActualDate.setEditable(false);
    }

    private void loadProjectOptions() {

        try {

            cmbProjectType.getItems().setAll(
                    projectDAO.getProjectTypes()
            );

            cmbArea.getItems().setAll(
                    projectDAO.getProjectAreas()
            );

        } catch (SQLException e) {

            e.printStackTrace();

            Alert alert = new Alert(Alert.AlertType.WARNING);

            alert.setTitle("Database Warning");
            alert.setHeaderText("Unable to load project options");

            alert.setContentText(
                    "You can still enter project type "
                    + "and area manually."
            );

            alert.showAndWait();
        }
    }

    // =========================================
    // Load Existing Project
    // =========================================

    public void loadProject(int projectId) {

        try {

            originalProject =
                    projectDAO.getProjectById(projectId);

            if (originalProject == null) {

                showError(
                        "Project Not Found",
                        "The selected project no longer exists."
                );

                MainLayoutController.getInstance()
                        .openProjects();

                return;
            }

            loading = true;
            projectSaved = false;

            lblEditReference.setText(
                    safeText(originalProject.getReference())
            );

            lblProjectTitle.setText(
                    originalProject.getProjectName()
            );

            txtReference.setText(
                    safeText(originalProject.getReference())
            );

            txtProjectName.setText(
                    originalProject.getProjectName()
            );

            cmbProjectType.setValue(
                    originalProject.getProjectType()
            );

            cmbArea.setValue(
                    originalProject.getArea()
            );

            cmbProjectType.getEditor().setText(
                    safeText(originalProject.getProjectType())
            );

            cmbArea.getEditor().setText(
                    safeText(originalProject.getArea())
            );

            txtDescription.setText(
                    safeText(originalProject.getDescription())
            );

            txtInitialBudget.setText(
                    budgetText(
                            originalProject.getInitialEstimatedBudget()
                    )
            );

            txtAdjustedBudget.setText(
                    budgetText(
                            originalProject.getAdjustedBudget()
                    )
            );

            cmbCurrency.setValue(
                    originalProject.getBudgetCurrency()
            );
            boolean currencyLocked = projectDAO.hasConceptNote(
        projectId
);

cmbCurrency.setDisable(currencyLocked);

if (currencyLocked) {

    cmbCurrency.setTooltip(new Tooltip(
            "Currency cannot be changed because "
            + "this project has a linked Concept Note."
    ));

} else {

    cmbCurrency.setTooltip(null);
}

            dpStartDate.setValue(
                    originalProject.getStartDate()
            );

            dpExpectedDate.setValue(
                    originalProject.getExpectedCompletionDate()
            );

            dpActualDate.setValue(
                    originalProject.getActualCompletionDate()
            );

            cmbStatus.setValue(
                    originalProject.getStatus()
            );

            loading = false;

            updateEffectiveBudget();
            updateDuration();
            updateSaveButton();

        } catch (SQLException e) {

            e.printStackTrace();

            showError(
                    "Database Error",
                    "Unable to load project information.\n"
                    + e.getMessage()
            );
        }
    }

    // =========================================
    // Error Labels
    // =========================================

    private void setupErrorLabels() {

        Label[] errors = {

            errReference,
            errProjectName,
            errProjectType,
            errArea,
            errInitialBudget,
            errAdjustedBudget,
            errCurrency,
            errStartDate,
            errExpectedDate,
            errActualDate,
            errStatus
        };

        for (Label error : errors) {

            error.visibleProperty().bind(
                    error.textProperty().isNotEmpty()
            );

            error.managedProperty().bind(
                    error.visibleProperty()
            );
        }
    }

    private void showFieldError(
            Control field, Label error, String message) {

        error.setText(message);

        if (!field.getStyleClass()
                .contains("wizard-input-error")) {

            field.getStyleClass().add(
                    "wizard-input-error"
            );
        }
    }

    private void clearError(Control field, Label error) {

        error.setText("");

        field.getStyleClass().remove(
                "wizard-input-error"
        );
    }

    // =========================================
    // Listeners
    // =========================================

    private void setupListeners() {

        txtReference.textProperty().addListener(
                (obs, oldValue, newValue) -> {

            clearError(txtReference, errReference);
            updateSaveButton();
        });

        txtProjectName.textProperty().addListener(
                (obs, oldValue, newValue) -> {

            clearError(txtProjectName, errProjectName);
            updateSaveButton();
        });

        cmbProjectType.getEditor().textProperty().addListener(
                (obs, oldValue, newValue) -> {

            clearError(cmbProjectType, errProjectType);
            updateSaveButton();
        });

        cmbArea.getEditor().textProperty().addListener(
                (obs, oldValue, newValue) -> {

            clearError(cmbArea, errArea);
            updateSaveButton();
        });

        txtDescription.textProperty().addListener(
                (obs, oldValue, newValue) -> {

            lblDescriptionCount.setText(
                    newValue.length() + " characters"
            );

            updateSaveButton();
        });

        txtInitialBudget.textProperty().addListener(
                (obs, oldValue, newValue) -> {

            clearError(txtInitialBudget, errInitialBudget);

            updateEffectiveBudget();
            updateSaveButton();
        });

        txtAdjustedBudget.textProperty().addListener(
                (obs, oldValue, newValue) -> {

            clearError(txtAdjustedBudget, errAdjustedBudget);

            updateEffectiveBudget();
            updateSaveButton();
        });

        cmbCurrency.valueProperty().addListener(
                (obs, oldValue, newValue) -> {

            clearError(cmbCurrency, errCurrency);

            updateEffectiveBudget();
            updateSaveButton();
        });

        dpStartDate.valueProperty().addListener(
                (obs, oldValue, newValue) -> {

            clearError(dpStartDate, errStartDate);
            clearError(dpExpectedDate, errExpectedDate);
            clearError(dpActualDate, errActualDate);

            updateDuration();
            updateSaveButton();
        });

        dpExpectedDate.valueProperty().addListener(
                (obs, oldValue, newValue) -> {

            clearError(dpExpectedDate, errExpectedDate);

            updateDuration();
            updateSaveButton();
        });

        dpActualDate.valueProperty().addListener(
                (obs, oldValue, newValue) -> {

            clearError(dpActualDate, errActualDate);

            updateSaveButton();
        });

        cmbStatus.valueProperty().addListener(
                (obs, oldValue, newValue) -> {

            clearError(cmbStatus, errStatus);

            updateSaveButton();
        });
    }

    // =========================================
    // Live Budget Preview
    // =========================================

    private void updateEffectiveBudget() {

        if (loading) {
            return;
        }

        try {

            BigDecimal initial = parseBudget(
                    txtInitialBudget.getText()
            );

            BigDecimal adjusted = parseBudget(
                    txtAdjustedBudget.getText()
            );

            BigDecimal effective =
                    adjusted != null ? adjusted : initial;

            if (effective == null) {

                lblEffectiveBudget.setText("Not provided");

                return;
            }

            if (!isValidBudget(initial)
                    || !isValidBudget(adjusted)) {

                lblEffectiveBudget.setText("Invalid budget");

                return;
            }

            String currency = cmbCurrency.getValue();

            String formatted = String.format(
                    Locale.US, "%,.2f", effective
            );

            if (currency != null) {

                formatted += " " + currency;
            }

            lblEffectiveBudget.setText(formatted);

        } catch (NumberFormatException e) {

            lblEffectiveBudget.setText("Invalid budget");
        }
    }

    // =========================================
    // Live Duration Preview
    // =========================================

    private void updateDuration() {

        if (loading) {
            return;
        }

        LocalDate start = dpStartDate.getValue();

        LocalDate end = dpExpectedDate.getValue();

        if (start == null || end == null) {

            lblDuration.setText("Not available");

        } else if (end.isBefore(start)) {

            lblDuration.setText("Invalid date range");

        } else {

            long days = ChronoUnit.DAYS.between(
                    start, end
            );

            lblDuration.setText(days + " days");
        }
    }

    // =========================================
    // Validation
    // =========================================

    private boolean validateForm() {

        boolean valid = true;

        String reference = txtReference.getText().trim();
        String name = txtProjectName.getText().trim();
        String type = getComboText(cmbProjectType);
        String area = getComboText(cmbArea);

        if (reference.length() > 50) {

            showFieldError(
                    txtReference, errReference,
                    "Maximum 50 characters allowed."
            );

            valid = false;
        }

        if (name.isEmpty()) {

            showFieldError(
                    txtProjectName, errProjectName,
                    "Project name is required."
            );

            valid = false;

        } else if (name.length() > 200) {

            showFieldError(
                    txtProjectName, errProjectName,
                    "Maximum 200 characters allowed."
            );

            valid = false;
        }

        if (type.length() > 100) {

            showFieldError(
                    cmbProjectType, errProjectType,
                    "Maximum 100 characters allowed."
            );

            valid = false;
        }

        if (area.length() > 150) {

            showFieldError(
                    cmbArea, errArea,
                    "Maximum 150 characters allowed."
            );

            valid = false;
        }

        if (!validateBudgetField(
                txtInitialBudget, errInitialBudget)) {

            valid = false;
        }

        if (!validateBudgetField(
                txtAdjustedBudget, errAdjustedBudget)) {

            valid = false;
        }

        if ((!txtInitialBudget.getText().trim().isEmpty()
                || !txtAdjustedBudget.getText().trim().isEmpty())
                && cmbCurrency.getValue() == null) {

            showFieldError(
                    cmbCurrency, errCurrency,
                    "Please select a currency."
            );

            valid = false;
        }

        LocalDate start = dpStartDate.getValue();
        LocalDate expected = dpExpectedDate.getValue();
        LocalDate actual = dpActualDate.getValue();

        if (start != null && expected != null
                && expected.isBefore(start)) {

            showFieldError(
                    dpExpectedDate, errExpectedDate,
                    "Completion date cannot be before start date."
            );

            valid = false;
        }

        if (start != null && actual != null
                && actual.isBefore(start)) {

            showFieldError(
                    dpActualDate, errActualDate,
                    "Actual completion cannot be before start date."
            );

            valid = false;
        }

        if (actual != null
                && actual.isAfter(LocalDate.now())) {

            showFieldError(
                    dpActualDate, errActualDate,
                    "Actual completion cannot be in the future."
            );

            valid = false;
        }

        if (cmbStatus.getValue() == null) {

            showFieldError(
                    cmbStatus, errStatus,
                    "Project status is required."
            );

            valid = false;
        }

        return valid;
    }

    private boolean validateBudgetField(
            TextField field, Label error) {

        try {

            BigDecimal budget = parseBudget(
                    field.getText()
            );

            if (!isValidBudget(budget)) {

                showFieldError(
                        field, error,
                        "Enter a non-negative budget within "
                        + "the allowed limit and two decimal places."
                );

                return false;
            }

            return true;

        } catch (NumberFormatException e) {

            showFieldError(
                    field, error,
                    "Enter a valid budget amount."
            );

            return false;
        }
    }

    private boolean isValidBudget(BigDecimal budget) {

        if (budget == null) {
            return true;
        }

        return budget.compareTo(BigDecimal.ZERO) >= 0
                && budget.compareTo(MAX_BUDGET) <= 0
                && budget.stripTrailingZeros().scale() <= 2;
    }

    // =========================================
    // Save Changes
    // =========================================

    private void saveProject() {

        if (originalProject == null || !validateForm()) {

            return;
        }

        Project updatedProject = new Project(

                originalProject.getProjectId(),

                nullableText(txtReference.getText()),

                txtProjectName.getText().trim(),

                nullableText(getComboText(cmbProjectType)),

                nullableText(getComboText(cmbArea)),

                nullableText(txtDescription.getText()),

                dpStartDate.getValue(),

                dpExpectedDate.getValue(),

                dpActualDate.getValue(),

                parseBudget(txtInitialBudget.getText()),

                parseBudget(txtAdjustedBudget.getText()),

                cmbCurrency.getValue(),

                cmbStatus.getValue()
        );

        btnSave.setDisable(true);

        try {

            boolean updated =
                    projectDAO.updateProject(updatedProject);

            if (updated) {

                projectSaved = true;

                Alert alert = new Alert(
                        Alert.AlertType.INFORMATION
                );

                alert.setTitle("Project Updated");

                alert.setHeaderText(
                        "Project updated successfully!"
                );

                alert.setContentText(
                        "All changes have been saved."
                );

                alert.showAndWait();

                MainLayoutController.getInstance()
                        .openProjectWorkspace(
                                updatedProject.getProjectId()
                        );

            } else {

                showError(
                        "Update Failed",
                        "The project could not be updated."
                );

                updateSaveButton();
            }

        } catch (SQLException e) {

            e.printStackTrace();

            showError(
                    "Database Error",
                    "Unable to save project changes.\n"
                    + e.getMessage()
            );

            updateSaveButton();
        }
    }

    // =========================================
    // Detect Unsaved Changes
    // =========================================

    private boolean hasUnsavedChanges() {

        if (originalProject == null || projectSaved) {

            return false;
        }

        return !Objects.equals(
                    nullableText(txtReference.getText()),
                    nullableText(originalProject.getReference())
                )

                || !Objects.equals(
                    txtProjectName.getText().trim(),
                    originalProject.getProjectName()
                )

                || !Objects.equals(
                    nullableText(getComboText(cmbProjectType)),
                    nullableText(originalProject.getProjectType())
                )

                || !Objects.equals(
                    nullableText(getComboText(cmbArea)),
                    nullableText(originalProject.getArea())
                )

                || !Objects.equals(
                    nullableText(txtDescription.getText()),
                    nullableText(originalProject.getDescription())
                )

                || budgetChanged(
                    txtInitialBudget.getText(),
                    originalProject.getInitialEstimatedBudget()
                )

                || budgetChanged(
                    txtAdjustedBudget.getText(),
                    originalProject.getAdjustedBudget()
                )

                || !Objects.equals(
                    cmbCurrency.getValue(),
                    originalProject.getBudgetCurrency()
                )

                || !Objects.equals(
                    dpStartDate.getValue(),
                    originalProject.getStartDate()
                )

                || !Objects.equals(
                    dpExpectedDate.getValue(),
                    originalProject.getExpectedCompletionDate()
                )

                || !Objects.equals(
                    dpActualDate.getValue(),
                    originalProject.getActualCompletionDate()
                )

                || !Objects.equals(
                    cmbStatus.getValue(),
                    originalProject.getStatus()
                );
    }

    private boolean budgetChanged(
            String text, BigDecimal original) {

        try {

            BigDecimal current = parseBudget(text);

            if (current == null || original == null) {

                return current != original;
            }

            return current.compareTo(original) != 0;

        } catch (NumberFormatException e) {

            return true;
        }
    }

    private void updateSaveButton() {

        if (!loading) {

            btnSave.setDisable(!hasUnsavedChanges());
        }
    }

    public boolean confirmLeavePage() {

        if (!hasUnsavedChanges()) {

            return true;
        }

        Alert alert = new Alert(
                Alert.AlertType.CONFIRMATION
        );

        alert.setTitle("Unsaved Changes");

        alert.setHeaderText("Discard project changes?");

        alert.setContentText(
                "Your changes have not been saved. "
                + "Leaving this page will discard them."
        );

        ButtonType discard = new ButtonType(
                "Discard Changes",
                ButtonBar.ButtonData.OK_DONE
        );

        ButtonType stay = new ButtonType(
                "Stay on Page",
                ButtonBar.ButtonData.CANCEL_CLOSE
        );

        alert.getButtonTypes().setAll(discard, stay);

        return alert.showAndWait().orElse(stay) == discard;
    }

    // =========================================
    // Buttons
    // =========================================

    private void setupButtons() {

        btnSave.setOnAction(event -> saveProject());

        btnBack.setOnAction(event -> returnToProject());

        btnCancel.setOnAction(event -> returnToProject());

        btnClearActualDate.setOnAction(event -> {

            dpActualDate.setValue(null);
        });
    }

    private void returnToProject() {

        if (originalProject != null) {

            MainLayoutController.getInstance()
                    .openProjectWorkspace(
                            originalProject.getProjectId()
                    );

        } else {

            MainLayoutController.getInstance()
                    .openProjects();
        }
    }

    // =========================================
    // Helper Methods
    // =========================================

    private String getComboText(ComboBox<String> comboBox) {

        return comboBox.getEditor().getText().trim();
    }

    private String safeText(String value) {

        return value == null ? "" : value;
    }

    private String nullableText(String value) {

        if (value == null || value.trim().isEmpty()) {

            return null;
        }

        return value.trim();
    }

    private String budgetText(BigDecimal budget) {

        return budget == null
                ? ""
                : budget.toPlainString();
    }

    private BigDecimal parseBudget(String text) {

        if (text == null || text.trim().isEmpty()) {

            return null;
        }

        return new BigDecimal(text.trim());
    }

    private void showError(String title, String message) {

        Alert alert = new Alert(Alert.AlertType.ERROR);

        alert.setTitle(title);
        alert.setHeaderText(title);
        alert.setContentText(message);

        alert.showAndWait();
    }
}
