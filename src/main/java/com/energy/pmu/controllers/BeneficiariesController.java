
package com.energy.pmu.controllers;

import com.energy.pmu.dao.BeneficiaryDAO;
import com.energy.pmu.models.Organization;
import com.energy.pmu.models.Project;

import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.paint.Color;
import javafx.util.StringConverter;

import org.kordamp.ikonli.feather.Feather;
import org.kordamp.ikonli.javafx.FontIcon;

import java.sql.SQLException;
import java.util.List;

public class BeneficiariesController {

    @FXML private Label lblCount;

    @FXML private Button btnAdd;
    @FXML private Button btnRemove;

    @FXML private TableView<Organization> tblBeneficiaries;

    @FXML private TableColumn<Organization, String> colName;
    @FXML private TableColumn<Organization, String> colCategory;
    @FXML private TableColumn<Organization, String> colContact;
    @FXML private TableColumn<Organization, String> colPhone;
    @FXML private TableColumn<Organization, String> colEmail;

    private final BeneficiaryDAO dao =
            new BeneficiaryDAO();

    private Project currentProject;

    @FXML
    public void initialize() {

        setupTable();
        setupIcons();

        btnAdd.setDisable(true);
        btnRemove.setDisable(true);

        tblBeneficiaries.getSelectionModel()
                .selectedItemProperty()
                .addListener((obs, oldValue, newValue) -> {

                    btnRemove.setDisable(
                            newValue == null
                            || currentProject == null);
                });
    }

    private void setupTable() {

        colName.setCellValueFactory(c ->
                new ReadOnlyStringWrapper(
                        display(c.getValue()
                                .getOrganizationName())));

        colCategory.setCellValueFactory(c ->
                new ReadOnlyStringWrapper(
                        display(c.getValue()
                                .getOrganizationCategory())));

        colContact.setCellValueFactory(c ->
                new ReadOnlyStringWrapper(
                        display(c.getValue()
                                .getContactPerson())));

        colPhone.setCellValueFactory(c ->
                new ReadOnlyStringWrapper(
                        display(c.getValue()
                                .getPhoneNumber())));

        colEmail.setCellValueFactory(c ->
                new ReadOnlyStringWrapper(
                        display(c.getValue()
                                .getEmailAddress())));

        tblBeneficiaries.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY);
    }

    private void setupIcons() {

        btnAdd.setGraphic(
                icon(Feather.PLUS, "#FFFFFF"));

        btnRemove.setGraphic(
                icon(Feather.TRASH_2, "#DC2626"));
    }

    // Load selected project's beneficiaries

    public void loadProject(Project project) {

        currentProject = project;

        reload();
    }

    private void reload() {

        tblBeneficiaries.getItems().clear();

        btnAdd.setDisable(true);
        btnRemove.setDisable(true);

        if (currentProject == null) {

            lblCount.setText("0 Beneficiaries");

            return;
        }

        try {

            List<Organization> organizations =
                    dao.getProjectBeneficiaries(
                            currentProject.getProjectId());

            tblBeneficiaries.setItems(
                    FXCollections.observableArrayList(
                            organizations));

            int count = organizations.size();

            lblCount.setText(
                    count + (count == 1
                            ? " Beneficiary"
                            : " Beneficiaries"));

            btnAdd.setDisable(false);

        } catch (SQLException e) {

            lblCount.setText("Unable to load beneficiaries");

            showError(e.getMessage());
        }
    }

    // Add beneficiary association

    @FXML
    private void handleAdd() {

        if (currentProject == null) {
            return;
        }

        try {

            List<Organization> available =
                    dao.getAvailableBeneficiaries(
                            currentProject.getProjectId());

            if (available.isEmpty()) {

                Alert alert = new Alert(
                        Alert.AlertType.INFORMATION);

                alert.setTitle("Add Beneficiary");

                alert.setHeaderText(
                        "No available beneficiaries");

                alert.setContentText(
                        "All eligible organizations are already "
                        + "associated, or no beneficiary "
                        + "organizations are available.");

                alert.showAndWait();

                return;
            }

            ChoiceDialog<Organization> dialog =
                    new ChoiceDialog<>(
                            available.get(0), available);

            dialog.setTitle("Add Beneficiary");

            dialog.setHeaderText(
                    currentProject.getProjectName());

            dialog.setContentText(
                    "Select an organization:");

            for (javafx.scene.Node node :
                    dialog.getDialogPane()
                            .lookupAll(".combo-box")) {

                if (node instanceof ComboBox) {

                    @SuppressWarnings("unchecked")
                    ComboBox<Organization> combo =
                            (ComboBox<Organization>) node;

                    combo.setConverter(
                            new StringConverter<Organization>() {

                        @Override
                        public String toString(Organization org) {

                            return org == null
                                    ? ""
                                    : org.getOrganizationName();
                        }

                        @Override
                        public Organization fromString(String text) {
                            return null;
                        }
                    });
                }
            }

            dialog.showAndWait().ifPresent(org -> {

                try {

                    dao.addBeneficiary(
                            currentProject.getProjectId(),
                            org.getOrgId());

                    reload();

                } catch (SQLException e) {

                    showError(e.getMessage());
                }
            });

        } catch (SQLException e) {

            showError(e.getMessage());
        }
    }

    // Remove beneficiary association

    @FXML
    private void handleRemove() {

        Organization selected =
                tblBeneficiaries.getSelectionModel()
                        .getSelectedItem();

        if (selected == null
                || currentProject == null) {

            return;
        }

        Alert alert = new Alert(
                Alert.AlertType.CONFIRMATION);

        alert.setTitle("Remove Beneficiary");

        alert.setHeaderText(
                "Remove " + selected.getOrganizationName()
                + " from this project?");

        alert.setContentText(
                "Only the association will be removed. "
                + "The organization will remain in the system.");

        boolean confirmed = alert.showAndWait()
                .filter(button -> button == ButtonType.OK)
                .isPresent();

        if (!confirmed) {
            return;
        }

        try {

            dao.removeBeneficiary(
                    currentProject.getProjectId(),
                    selected.getOrgId());

            reload();

        } catch (SQLException e) {

            showError(e.getMessage());
        }
    }

    // Helpers

    private String display(String value) {

        return value == null || value.trim().isEmpty()
                ? "Not provided"
                : value;
    }

    private FontIcon icon(Feather feather, String color) {

        FontIcon icon = new FontIcon(feather);

        icon.setIconSize(14);

        icon.setIconColor(Color.web(color));

        return icon;
    }

    private void showError(String message) {

        Alert alert = new Alert(
                Alert.AlertType.ERROR);

        alert.setTitle("Beneficiaries");

        alert.setHeaderText(
                "Unable to complete operation");

        alert.setContentText(message);

        alert.showAndWait();
    }
}
