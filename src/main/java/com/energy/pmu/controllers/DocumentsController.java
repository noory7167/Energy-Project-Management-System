
package com.energy.pmu.controllers;

import com.energy.pmu.dao.ConceptNoteDAO;
import com.energy.pmu.dao.TenderDAO;
import com.energy.pmu.dao.ActivityDAO;

import com.energy.pmu.models.ConceptNote;
import com.energy.pmu.models.Tender;
import com.energy.pmu.models.Project;
import com.energy.pmu.models.ProjectActivity;

import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.paint.Color;

import org.kordamp.ikonli.feather.Feather;
import org.kordamp.ikonli.javafx.FontIcon;

import java.awt.Desktop;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class DocumentsController {

    @FXML private Label lblCount;

    @FXML private Button btnRefresh;
    @FXML private Button btnOpen;

    @FXML private TableView<DocumentRow> tblDocuments;

    @FXML private TableColumn<DocumentRow, String> colName;
    @FXML private TableColumn<DocumentRow, String> colSource;
    @FXML private TableColumn<DocumentRow, String> colDescription;
    @FXML private TableColumn<DocumentRow, String> colStatus;

    private final ConceptNoteDAO conceptNoteDAO =
            new ConceptNoteDAO();

    private final TenderDAO tenderDAO =
            new TenderDAO();

    private final ActivityDAO activityDAO =
            new ActivityDAO();

    private Project currentProject;

    @FXML
    public void initialize() {

        setupTable();
        setupIcons();

        btnOpen.setDisable(true);
        btnRefresh.setDisable(true);

        tblDocuments.getSelectionModel()
                .selectedItemProperty()
                .addListener((obs, oldValue, newValue) -> {

                    btnOpen.setDisable(
                            newValue == null);
                });

        tblDocuments.setRowFactory(table -> {

            TableRow<DocumentRow> row = new TableRow<>();

            row.setOnMouseClicked(event -> {

                if (event.getClickCount() == 2
                        && !row.isEmpty()) {

                    openDocument(row.getItem());
                }
            });

            return row;
        });
    }

    private void setupTable() {

        colName.setCellValueFactory(c ->
                new ReadOnlyStringWrapper(
                        c.getValue().getName()));

        colSource.setCellValueFactory(c ->
                new ReadOnlyStringWrapper(
                        c.getValue().getSource()));

        colDescription.setCellValueFactory(c ->
                new ReadOnlyStringWrapper(
                        c.getValue().getDescription()));

        colStatus.setCellValueFactory(c ->
                new ReadOnlyStringWrapper(
                        c.getValue().getStatus()));

        colStatus.setCellFactory(column ->
                new TableCell<DocumentRow, String>() {

            @Override
            protected void updateItem(
                    String status, boolean empty) {

                super.updateItem(status, empty);

                if (empty || status == null) {

                    setText(null);
                    setStyle("");

                } else {

                    setText(status);

                    if ("Available".equals(status)) {

                        setStyle(
                            "-fx-text-fill: #168B70;"
                            + "-fx-font-weight: bold;");

                    } else {

                        setStyle(
                            "-fx-text-fill: #D97706;"
                            + "-fx-font-weight: bold;");
                    }
                }
            }
        });
    }

    private void setupIcons() {

        btnRefresh.setGraphic(
                icon(Feather.REFRESH_CW, "#142D49"));

        btnOpen.setGraphic(
                icon(Feather.EXTERNAL_LINK, "#FFFFFF"));
    }

    // Load documents of the selected project

    public void loadProject(Project project) {

        currentProject = project;

        btnRefresh.setDisable(project == null);

        reload();
    }

    private void reload() {

        tblDocuments.getItems().clear();

        btnOpen.setDisable(true);

        if (currentProject == null) {

            lblCount.setText("0 Documents");

            return;
        }

        try {

            int projectId =
                    currentProject.getProjectId();

            List<DocumentRow> documents =
                    new ArrayList<>();

            // Concept Note attachment

            ConceptNote note =
                    conceptNoteDAO.getByProjectId(projectId);

            if (note != null) {

                addDocument(
                        documents,
                        note.getAttachmentPath(),
                        "Concept Note",
                        currentProject.getProjectName());
            }

            // Tender documents

            Tender tender =
                    tenderDAO.getTenderByProjectId(projectId);

            if (tender != null) {

                addDocument(
                        documents,
                        tender.getRelevantDocuments(),
                        "Tender",
                        tender.getTenderTitle());
            }

            // Activity attachments

            List<ProjectActivity> activities =
                    activityDAO.getActivitiesByProjectId(
                            projectId);

            for (ProjectActivity activity : activities) {

                addDocument(
                        documents,
                        activity.getRelevantAttachments(),
                        "Activity",
                        activity.getActivityName());
            }

            tblDocuments.getItems().setAll(documents);

            int count = documents.size();

            lblCount.setText(
                    count + (count == 1
                            ? " Document"
                            : " Documents"));

        } catch (Exception e) {

            lblCount.setText("Unable to load documents");

            showError(
                    "Unable to load project documents.",
                    e.getMessage());
        }
    }

    private void addDocument(
            List<DocumentRow> documents,
            String path,
            String source,
            String description) {

        if (path == null || path.trim().isEmpty()) {

            return;
        }

        documents.add(
                new DocumentRow(
                        path.trim(),
                        source,
                        description));
    }

    // Refresh documents

    @FXML
    private void handleRefresh() {

        reload();
    }

    // Open selected document

    @FXML
    private void handleOpen() {

        DocumentRow selected =
                tblDocuments.getSelectionModel()
                        .getSelectedItem();

        if (selected != null) {

            openDocument(selected);
        }
    }

    private void openDocument(DocumentRow document) {

        try {

            File file = new File(document.getPath());

            if (!file.isFile()) {

                showError(
                        "Document not found.",
                        "The document is not available at:\n"
                        + document.getPath());

                return;
            }

            if (!Desktop.isDesktopSupported()
                    || !Desktop.getDesktop()
                            .isSupported(Desktop.Action.OPEN)) {

                showError(
                        "Unable to open document.",
                        "Opening files is not supported.");

                return;
            }

            Desktop.getDesktop().open(file);

        } catch (Exception e) {

            showError(
                    "Unable to open document.",
                    e.getMessage());
        }
    }

    private FontIcon icon(
            Feather feather, String color) {

        FontIcon icon = new FontIcon(feather);

        icon.setIconSize(14);

        icon.setIconColor(Color.web(color));

        return icon;
    }

    private void showError(
            String title, String message) {

        Alert alert = new Alert(
                Alert.AlertType.ERROR);

        alert.setTitle("Project Documents");

        alert.setHeaderText(title);

        alert.setContentText(message);

        alert.showAndWait();
    }

    // Internal model for the documents table

    public static class DocumentRow {

        private final String path;
        private final String source;
        private final String description;

        public DocumentRow(
                String path,
                String source,
                String description) {

            this.path = path;
            this.source = source;
            this.description = description;
        }

        public String getName() {

            return new File(path).getName();
        }

        public String getPath() {

            return path;
        }

        public String getSource() {

            return source;
        }

        public String getDescription() {

            return description == null
                    ? "-" : description;
        }

        public String getStatus() {

            return new File(path).isFile()
                    ? "Available"
                    : "Not Found";
        }
    }
}
