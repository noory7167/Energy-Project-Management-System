
package com.energy.pmu.controllers;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import org.kordamp.ikonli.feather.Feather;
import org.kordamp.ikonli.javafx.FontIcon;
import com.energy.pmu.dao.ProjectDAO;
import java.sql.SQLException;
import javafx.scene.layout.Region;

public class NewProjectController {

    // Wizard Steps
    @FXML private VBox stepBasic;
    @FXML private VBox stepBudget;
    @FXML private VBox stepReview;

    @FXML private Label lblStep1;
    @FXML private Label lblStep2;
    @FXML private Label lblStep3;

    // Basic Information
    @FXML private TextField txtReference;
    @FXML private TextField txtProjectName;
    @FXML private ComboBox<String> cmbProjectType;
    @FXML private ComboBox<String> cmbArea;
    @FXML private TextArea txtDescription;
    @FXML private Label lblDescriptionCount;

    // Budget and Timeline
    @FXML private TextField txtInitialBudget;
    @FXML private ComboBox<String> cmbCurrency;
    @FXML private DatePicker dpStartDate;
    @FXML private DatePicker dpExpectedDate;

    @FXML private Label lblDuration;
    @FXML private Label lblDurationIcon;
    @FXML private Label lblStatusIcon;

    // Validation Messages
    @FXML private Label errReference;
    @FXML private Label errProjectName;
    @FXML private Label errProjectType;
    @FXML private Label errArea;
    @FXML private Label errBudget;
    @FXML private Label errCurrency;
    @FXML private Label errStartDate;
    @FXML private Label errExpectedDate;

    // Review Information
    @FXML private Label reviewReference;
    @FXML private Label reviewName;
    @FXML private Label reviewType;
    @FXML private Label reviewArea;
    @FXML private Label reviewDescription;
    @FXML private Label reviewBudget;
    @FXML private Label reviewStartDate;
    @FXML private Label reviewExpectedDate;
    @FXML private Label reviewDuration;

    @FXML private CheckBox chkConfirm;
    @FXML private Region lineStep1, lineStep2;
    // Navigation Buttons
    @FXML private Button btnCancel;
    @FXML private Button btnBack;
    @FXML private Button btnNext;
    @FXML private Button btnSave;

    private int currentStep = 1;
    private boolean projectSaved = false;
    private final ProjectDAO projectDAO = new ProjectDAO();

    @FXML
    public void initialize() {

        setupIcons();
        setupFields();
        loadProjectOptions();
        setupListeners();
        setupButtons();

        showStep(1);
        setupErrorLabels();
        
    }

    private void setupIcons() {

        lblDurationIcon.setGraphic(
                createIcon(Feather.CALENDAR, 26, "#168B70"));

        lblStatusIcon.setGraphic(
                createIcon(Feather.INFO, 26, "#168B70"));

        btnNext.setGraphic(
                createIcon(Feather.ARROW_RIGHT, 16, "#FFFFFF"));

        btnBack.setGraphic(
                createIcon(Feather.ARROW_LEFT, 16, "#142D49"));

        btnSave.setGraphic(
                createIcon(Feather.CHECK, 16, "#FFFFFF"));

        btnCancel.setGraphic(
                createIcon(Feather.X, 16, "#64748B"));
    }

    private FontIcon createIcon(Feather icon, int size, String color) {

        FontIcon fontIcon = new FontIcon(icon);

        fontIcon.setIconSize(size);
        fontIcon.setIconColor(
                javafx.scene.paint.Color.web(color));

        return fontIcon;
    }

    private void setupFields() {

        cmbCurrency.getItems().setAll(
                "USD", "ILS", "EUR"
        );

        cmbProjectType.setEditable(true);
        cmbArea.setEditable(true);

        dpStartDate.setEditable(false);
        dpExpectedDate.setEditable(false);

        btnSave.setDisable(true);
    }

    private void setupListeners() {

        txtDescription.textProperty().addListener(
                (observable, oldValue, newValue) -> {

            lblDescriptionCount.setText(
                    newValue.length() + " characters");
        });

        dpStartDate.valueProperty().addListener(
        (observable, oldValue, newValue) -> {

    clearError(dpStartDate, errStartDate);
    clearError(dpExpectedDate, errExpectedDate);
    updateDuration();
});

dpExpectedDate.valueProperty().addListener(
        (observable, oldValue, newValue) -> {

    clearError(dpExpectedDate, errExpectedDate);
    updateDuration();
});

        dpExpectedDate.valueProperty().addListener(
                (observable, oldValue, newValue) -> {

            updateDuration();
            clearError(dpExpectedDate, errExpectedDate);
        });

        txtReference.textProperty().addListener(
                (observable, oldValue, newValue) ->
                        clearError(txtReference, errReference));

        txtProjectName.textProperty().addListener(
                (observable, oldValue, newValue) ->
                        clearError(txtProjectName, errProjectName));

        cmbProjectType.getEditor().textProperty().addListener(
                (observable, oldValue, newValue) ->
                        clearError(cmbProjectType, errProjectType));

        cmbArea.getEditor().textProperty().addListener(
                (observable, oldValue, newValue) ->
                        clearError(cmbArea, errArea));

        txtInitialBudget.textProperty().addListener(
                (observable, oldValue, newValue) ->
                        clearError(txtInitialBudget, errBudget));

        cmbCurrency.valueProperty().addListener(
                (observable, oldValue, newValue) ->
                        clearError(cmbCurrency, errCurrency));

        chkConfirm.selectedProperty().addListener(
                (observable, oldValue, newValue) ->
                        btnSave.setDisable(!newValue));
    }

    private void setupButtons() {

    btnNext.setOnAction(event -> nextStep());

    btnBack.setOnAction(event -> previousStep());

    btnCancel.setOnAction(event -> cancelProject());

    btnSave.setOnAction(event -> saveProject());

    btnSave.setDisable(true);
}

    private void showStep(int step) {

        currentStep = step;
        

        setVisible(stepBasic, step == 1);
        setVisible(stepBudget, step == 2);
        setVisible(stepReview, step == 3);

        setVisible(btnBack, step > 1);
        setVisible(btnNext, step < 3);
        setVisible(btnSave, step == 3);

        updateStepStyle(lblStep1, 1);
        updateStepStyle(lblStep2, 2);
        updateStepStyle(lblStep3, 3);
        updateProgressLines();
    }

    private void setVisible(javafx.scene.Node node,
                            boolean visible) {

        node.setVisible(visible);
        node.setManaged(visible);
    }

    private void updateStepStyle(Label label, int stepNumber) {

        label.getStyleClass().removeAll(
                "wizard-step",
                "wizard-step-active",
                "wizard-step-completed"
        );

        if (stepNumber < currentStep) {

            label.getStyleClass().add(
                    "wizard-step-completed");

            label.setText("✓");

        } else if (stepNumber == currentStep) {

            label.getStyleClass().add(
                    "wizard-step-active");

            label.setText(String.valueOf(stepNumber));

        } else {

            label.getStyleClass().add("wizard-step");

            label.setText(String.valueOf(stepNumber));
        }
    }

    private void nextStep() {

        if (currentStep == 1) {

            if (validateBasicInformation()) {
                showStep(2);
            }

        } else if (currentStep == 2) {

            if (validateBudgetAndTimeline()) {

                populateReview();
                chkConfirm.setSelected(false);
                showStep(3);
            }
        }
    }

    private void previousStep() {

        if (currentStep > 1) {
            showStep(currentStep - 1);
        }
    }

    private String getComboText(ComboBox<String> comboBox) {

        return comboBox.getEditor().getText().trim();
    }

    
private boolean validateBasicInformation() {

    boolean valid = true;

    String reference = txtReference.getText().trim();
    String name = txtProjectName.getText().trim();
    String type = getComboText(cmbProjectType);
    String area = getComboText(cmbArea);

    if (reference.isEmpty()) {
        showError(txtReference, errReference,
                "Project reference is required.");
        valid = false;

    } else if (reference.length() > 50) {
        showError(txtReference, errReference,
                "Maximum 50 characters allowed.");
        valid = false;
    }

    if (name.isEmpty()) {
        showError(txtProjectName, errProjectName,
                "Project name is required.");
        valid = false;

    } else if (name.length() > 200) {
        showError(txtProjectName, errProjectName,
                "Maximum 200 characters allowed.");
        valid = false;
    }

    if (type.isEmpty()) {
        showError(cmbProjectType, errProjectType,
                "Project type is required.");
        valid = false;

    } else if (type.length() > 100) {
        showError(cmbProjectType, errProjectType,
                "Maximum 100 characters allowed.");
        valid = false;
    }

    if (area.isEmpty()) {
        showError(cmbArea, errArea,
                "Project area is required.");
        valid = false;

    } else if (area.length() > 150) {
        showError(cmbArea, errArea,
                "Maximum 150 characters allowed.");
        valid = false;
    }

    return valid;
}


    

private boolean validateBudgetAndTimeline() {

    boolean valid = true;

    String budgetText = txtInitialBudget.getText().trim();

    errBudget.setText("");
    errCurrency.setText("");
    errStartDate.setText("");
    errExpectedDate.setText("");

    // Budget validation

    if (!budgetText.isEmpty()) {

        try {

            BigDecimal budget = new BigDecimal(budgetText);

            BigDecimal maxBudget =
                    new BigDecimal("9999999999999.99");

            if (budget.compareTo(BigDecimal.ZERO) < 0) {

                errBudget.setText(
                        "Budget cannot be negative."
                );

                valid = false;

            } else if (budget.compareTo(maxBudget) > 0) {

                errBudget.setText(
                        "Budget exceeds the allowed limit."
                );

                valid = false;

            } else if (budget.stripTrailingZeros().scale() > 2) {

                errBudget.setText(
                        "Maximum two decimal places allowed."
                );

                valid = false;
            }

        } catch (NumberFormatException e) {

            errBudget.setText(
                    "Enter a valid budget amount."
            );

            valid = false;
        }

        if (cmbCurrency.getValue() == null) {

            errCurrency.setText(
                    "Please select a currency."
            );

            valid = false;
        }
    }

    // Timeline validation

    LocalDate start = dpStartDate.getValue();

    LocalDate expected = dpExpectedDate.getValue();

    if (start == null) {

        errStartDate.setText(
                "Start date is required."
        );

        valid = false;
    }

    if (expected == null) {

        errExpectedDate.setText(
                "Expected completion date is required."
        );

        valid = false;

    } else if (start != null && expected.isBefore(start)) {

        errExpectedDate.setText(
                "Completion date cannot be before start date."
        );

        valid = false;
    }

    return valid;
}



    private void showError(Control field,
                           Label errorLabel,
                           String message) {

        errorLabel.setText(message);

        if (!field.getStyleClass().contains(
                "wizard-input-error")) {

            field.getStyleClass().add(
                    "wizard-input-error");
        }
    }

    private void clearError(Control field, Label errorLabel) {

        errorLabel.setText("");

        field.getStyleClass().remove(
                "wizard-input-error");
    }

    private void updateDuration() {

        LocalDate start = dpStartDate.getValue();
        LocalDate end = dpExpectedDate.getValue();

        if (start == null || end == null) {

            lblDuration.setText(
                    "Select both dates to calculate duration");

        } else if (end.isBefore(start)) {

            lblDuration.setText(
                    "Invalid date range");

            showError(dpExpectedDate, errExpectedDate,
                    "Completion date cannot be before start date.");

        } else {

            long days = ChronoUnit.DAYS.between(start, end);

            lblDuration.setText(days + " days");
        }
    }

    private void populateReview() {

        reviewReference.setText(
                txtReference.getText().trim());

        reviewName.setText(
                txtProjectName.getText().trim());

        reviewType.setText(getComboText(cmbProjectType));

        reviewArea.setText(getComboText(cmbArea));

        String description = txtDescription.getText().trim();

        reviewDescription.setText(
                description.isEmpty()
                        ? "Not provided" : description);

        BigDecimal budget = getBudgetValue();

if (budget == null) {

    reviewBudget.setText("Not provided");

} else {

    reviewBudget.setText(
            String.format("%,.2f", budget)
                    + " " + cmbCurrency.getValue());
}

reviewStartDate.setText(
        dpStartDate.getValue().toString());

reviewExpectedDate.setText(
        dpExpectedDate.getValue().toString());

reviewDuration.setText(lblDuration.getText());
    }

    private boolean hasUnsavedChanges() {
if (projectSaved) {
    return false;
}
        return !txtReference.getText().trim().isEmpty()
                || !txtProjectName.getText().trim().isEmpty()
                || !getComboText(cmbProjectType).isEmpty()
                || !getComboText(cmbArea).isEmpty()
                || !txtDescription.getText().trim().isEmpty()
                || !txtInitialBudget.getText().trim().isEmpty()
                || cmbCurrency.getValue() != null
                || dpStartDate.getValue() != null
                || dpExpectedDate.getValue() != null;
    }

    private void cancelProject() {

    MainLayoutController.getInstance().openProjects();

}
    

private void saveProject() {

    if (!validateBasicInformation()) {
        showStep(1);
        return;
    }

    if (!validateBudgetAndTimeline()) {
        showStep(2);
        return;
    }

    if (!chkConfirm.isSelected()) {
        return;
    }

    btnSave.setDisable(true);

    try {

        boolean saved = projectDAO.createProject(
                txtReference.getText().trim(),
                txtProjectName.getText().trim(),
                getComboText(cmbProjectType),
                getComboText(cmbArea),
                txtDescription.getText().trim(),
                dpStartDate.getValue(),
                dpExpectedDate.getValue(),
                getBudgetValue(),
                cmbCurrency.getValue()
        );

        if (saved) {

            projectSaved = true;

            Alert alert = new Alert(
                    Alert.AlertType.INFORMATION);

            alert.setTitle("Project Registered");

            alert.setHeaderText(
                    "Project created successfully!");

            alert.setContentText(
                    "Project: " + txtProjectName.getText()
                    + "\nReference: " + txtReference.getText()
                    + "\nStatus: Registered");

            alert.showAndWait();

            MainLayoutController.getInstance().openProjects();

        } else {

            showSaveError("The project could not be saved.");
            btnSave.setDisable(false);
        }

    } catch (SQLException e) {

        e.printStackTrace();

        showSaveError(e.getMessage());

        btnSave.setDisable(false);
    }
}

private void showSaveError(String message) {

    Alert alert = new Alert(Alert.AlertType.ERROR);

    alert.setTitle("Database Error");

    alert.setHeaderText("Unable to save project");

    alert.setContentText(message);

    alert.showAndWait();
}
private void setupErrorLabels() {

    Label[] errors = {
        errReference,
        errProjectName,
        errProjectType,
        errArea,
        errBudget,
        errCurrency,
        errStartDate,
        errExpectedDate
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
private void updateProgressLines() {

    lineStep1.setStyle(
        currentStep >= 2
        ? "-fx-background-color: #168B70;"
        : "-fx-background-color: #DCE4EC;"
    );

    lineStep2.setStyle(
        currentStep >= 3
        ? "-fx-background-color: #168B70;"
        : "-fx-background-color: #DCE4EC;"
    );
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
                "You can still enter project type and area manually."
        );

        alert.showAndWait();
    }
}

public boolean confirmLeavePage() {

    if (!hasUnsavedChanges()) {
        return true;
    }

    Alert alert = new Alert(
            Alert.AlertType.CONFIRMATION);

    alert.setTitle("Unsaved Changes");

    alert.setHeaderText("Leave this page?");

    alert.setContentText(
            "You have unsaved project information. "
            + "All unsaved changes will be lost "
            + "if you leave this page."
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
private BigDecimal getBudgetValue() {

    String text = txtInitialBudget.getText().trim();

    if (text.isEmpty()) {

        return null;
    }

    return new BigDecimal(text);
}
}
