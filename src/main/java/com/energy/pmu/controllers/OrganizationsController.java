package com.energy.pmu.controllers;

import com.energy.pmu.dao.OrganizationsDAO;
import com.energy.pmu.models.Organization;

import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.paint.Color;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import org.kordamp.ikonli.javafx.FontIcon;
import org.kordamp.ikonli.feather.Feather;

import java.util.*;
import java.sql.SQLException;
import java.util.stream.Collectors;

public class OrganizationsController {

    @FXML private ToggleButton all;
    @FXML private ToggleButton donors;
    @FXML private ToggleButton beneficiaries;
    @FXML private ToggleButton contractors;

    @FXML private TextField search;
    @FXML private ComboBox<String> category;
    @FXML private Label resultCount;
    @FXML private TilePane cards;
    @FXML private ScrollPane directoryScroll;

    private final OrganizationsDAO dao =
            new OrganizationsDAO();

    private final ToggleGroup roles =
            new ToggleGroup();

    private List<Organization> organizations =
            new ArrayList<>();

    // ==============================
    // INITIALIZATION
    // ==============================

    @FXML
    private void initialize() {

        for (ToggleButton b : Arrays.asList(
                all, donors, beneficiaries, contractors)) {

            b.setToggleGroup(roles);
        }

        all.setSelected(true);

        all.setGraphic(icon(Feather.BRIEFCASE));
        donors.setGraphic(icon(Feather.DOLLAR_SIGN));
        beneficiaries.setGraphic(icon(Feather.USERS));
        contractors.setGraphic(icon(Feather.TOOL));

        directoryScroll.viewportBoundsProperty()
                .addListener((obs, old, bounds) -> {

            double w = bounds.getWidth() - 4;

            int n = Math.max(
                    1, (int) ((w + 12) / 270));

            cards.setPrefTileWidth(
                    Math.max(100,
                            (w - (n - 1) * 12) / n));
        });

        roles.selectedToggleProperty()
                .addListener((obs, old, value) -> {

            if (value == null) {
                all.setSelected(true);
            }

            render();
        });

        search.textProperty().addListener(
                (obs, old, value) -> render());

        category.valueProperty().addListener(
                (obs, old, value) -> render());

        reload();
    }

    // ==============================
    // LOAD ORGANIZATIONS
    // ==============================

    private void reload() {

        try {

            organizations = dao.getAllOrganizations();

            String previous = category.getValue();

            category.getItems().setAll("All Categories");

            category.getItems().addAll(
                    organizations.stream()
                            .map(Organization::getOrganizationCategory)
                            .filter(Objects::nonNull)
                            .distinct()
                            .sorted()
                            .collect(Collectors.toList()));

            category.setValue(
                    category.getItems().contains(previous)
                            ? previous : "All Categories");

            all.setText(
                    "All Partners  " + organizations.size());

            donors.setText(
                    "Donors  " + organizations.stream()
                            .filter(Organization::isDonor)
                            .count());

            beneficiaries.setText(
                    "Beneficiaries  " + organizations.stream()
                            .filter(Organization::isBeneficiary)
                            .count());

            contractors.setText(
                    "Contractors  " + organizations.stream()
                            .filter(Organization::isContractor)
                            .count());

            render();

        } catch (SQLException e) {
            error(e);
        }
    }

    @FXML
    private void reset() {

        search.clear();

        category.setValue("All Categories");

        all.setSelected(true);

        render();
    }

    // ==============================
    // FILTER AND RENDER CARDS
    // ==============================

    private void render() {

        cards.getChildren().clear();

        String q = search.getText()
                .trim().toLowerCase(Locale.ROOT);

        int count = 0;

        for (Organization o : organizations) {

            if (donors.isSelected() && !o.isDonor()
                    || beneficiaries.isSelected()
                    && !o.isBeneficiary()
                    || contractors.isSelected()
                    && !o.isContractor()) {

                continue;
            }

            String c = category.getValue();

            if (c != null
                    && !c.equals("All Categories")
                    && !c.equals(o.getOrganizationCategory())) {

                continue;
            }

            String text = String.join(" ",
                    safe(o.getOrganizationName()),
                    safe(o.getOrganizationCategory()),
                    safe(o.getContactPerson()),
                    safe(o.getEmailAddress()),
                    safe(o.getPhoneNumber()),
                    safe(o.getAddress()));

            if (!text.toLowerCase(Locale.ROOT)
                    .contains(q)) {

                continue;
            }

            cards.getChildren().add(card(o));

            count++;
        }

        directoryScroll.setVvalue(0);

        resultCount.setText(
                count + " organizations found");

        if (count == 0) {

            cards.getChildren().add(
                    new Label("No matching organizations."));
        }
    }

    // ==============================
    // ORGANIZATION CARD
    // ==============================

    private VBox card(Organization o) {

        Label name = new Label(o.getOrganizationName());

        name.setWrapText(true);
        name.getStyleClass().add("org-name");

        Label type =
                new Label(o.getOrganizationCategory());

        type.getStyleClass().add("small-text");

        FlowPane badges = new FlowPane(5, 5);

        if (o.isDonor()) {

            badges.getChildren().add(
                    badge("Donor", "status-success"));
        }

        if (o.isBeneficiary()) {

            badges.getChildren().add(
                    badge("Beneficiary", "status-info"));
        }

        if (o.isContractor()) {

            badges.getChildren().add(
                    badge("Contractor", "status-warning"));
        }

        Label contact = contactLine(
                Feather.USER,
                display(o.getContactPerson()));

        Label email = contactLine(
                Feather.MAIL,
                display(o.getEmailAddress()));

        Label phone = contactLine(
                Feather.PHONE,
                display(o.getPhoneNumber()));

        Region spacer = new Region();

        VBox.setVgrow(spacer, Priority.ALWAYS);

        Button view = new Button(
                "View Profile", icon(Feather.EYE));

        view.getStyleClass().add("text-button");

        view.setOnAction(e -> profile(o));

        Button edit = new Button(
                "Edit", icon(Feather.EDIT_2));

        edit.getStyleClass().add("secondary-button");

        edit.setOnAction(e -> form(o));

        VBox heading = new VBox(2, name, type);

        HBox.setHgrow(heading, Priority.ALWAYS);

        Label avatar = new Label(
                "", icon(Feather.BRIEFCASE));

        avatar.getStyleClass().add("org-avatar");

        HBox header = new HBox(10, avatar, heading);

        header.setAlignment(Pos.CENTER_LEFT);

        Region line = new Region();

        line.getStyleClass().add("org-divider");

        VBox box = new VBox(
                5,
                header,
                badges,
                line,
                contact,
                email,
                phone,
                spacer,
                new HBox(6, view, edit));

        box.getStyleClass().add("org-partner-card");

        box.setMinWidth(0);
        box.setMaxWidth(Double.MAX_VALUE);
        box.setMaxHeight(Double.MAX_VALUE);

        return box;
    }

    // ==============================
    // UI HELPERS
    // ==============================

    private FontIcon icon(Feather glyph) {

        FontIcon i = new FontIcon(glyph);

        i.setIconSize(16);
        i.setIconColor(Color.web("#168B70"));

        return i;
    }

    private Label contactLine(
            Feather glyph, String value) {

        Label l = new Label(value, icon(glyph));

        l.setWrapText(true);

        l.getStyleClass().add("small-text");

        return l;
    }

    private void styleDialog(Dialog<?> d) {

    d.initOwner(cards.getScene().getWindow());

    DialogPane pane = d.getDialogPane();

    pane.getStylesheets().add(
            getClass().getResource(
                    "/com/energy/pmu/styles/theme.css")
                    .toExternalForm());

    pane.getStyleClass().add("org-dialog");

    if (com.energy.pmu.App.isDarkMode()) {
        pane.getStyleClass().add("dark-mode");
    }

    d.setResizable(true);
}

    private Label heading(String s) {

        Label l = new Label(s);

        l.getStyleClass().add("section-title");

        return l;
    }

    private VBox field(String label, Node input) {

        Label l = new Label(label);

        l.getStyleClass().add("form-label");

        return new VBox(5, l, input);
    }

    private Label badge(String text, String style) {

        Label l = new Label(text);

        l.getStyleClass().addAll(
                "status-badge", style);

        return l;
    }

    // ==============================
    // ADD ORGANIZATION
    // ==============================

    @FXML
    private void addOrganization() {

        form(null);
    }

    // ==============================
    // ORGANIZATION PROFILE
    // ==============================

    private void profile(Organization o) {

        Dialog<ButtonType> d = new Dialog<>();

        d.setTitle("Organization Profile");

        styleDialog(d);

        Label name = heading(o.getOrganizationName());

        name.setWrapText(true);

        VBox content = new VBox(
                12,
                name,
                new Label(o.getOrganizationCategory()),

                new Label(
                        (o.isDonor() ? "Donor  " : "")
                        + (o.isBeneficiary()
                                ? "Beneficiary  " : "")
                        + (o.isContractor()
                                ? "Contractor" : "")),

                heading("Contact information"),

                contactLine(
                        Feather.USER,
                        display(o.getContactPerson())),

                contactLine(
                        Feather.PHONE,
                        display(o.getPhoneNumber())),

                contactLine(
                        Feather.MAIL,
                        display(o.getEmailAddress())),

                contactLine(
                        Feather.MAP_PIN,
                        display(o.getAddress())),

                heading("Linked projects"));

        boolean linked = true;

        try {

            List<Object[]> links =
                    dao.getLinkedProjects(o.getOrgId());

            linked = !links.isEmpty();

            if (!linked) {

                content.getChildren().add(
                        new Label("No linked projects."));
            }

            for (Object[] row : links) {

                Button project = new Button(
                        row[1] + " — " + row[2]);

                project.setWrapText(true);

                project.getStyleClass().add(
                        "text-button");

                project.setOnAction(e -> {

                    d.close();

                    MainLayoutController.getInstance()
                            .openProjectWorkspace(
                                    ((Number) row[0])
                                            .intValue());
                });

                content.getChildren().add(project);
            }

        } catch (SQLException ex) {

            content.getChildren().add(
                    new Label(
                            "Unable to load linked projects."));

            ex.printStackTrace();
        }

        Button delete = new Button(
                "Delete Organization");

        delete.getStyleClass().add("danger-button");

        delete.setDisable(linked);

        delete.setOnAction(e -> {

            Alert confirm = new Alert(
                    Alert.AlertType.CONFIRMATION,
                    "Delete " + o.getOrganizationName()
                            + " permanently?",
                    ButtonType.YES,
                    ButtonType.NO);

            confirm.initOwner(
                    d.getDialogPane()
                            .getScene().getWindow());

            if (confirm.showAndWait()
                    .orElse(ButtonType.NO)
                    == ButtonType.YES) {

                try {

                    dao.deleteOrganization(o.getOrgId());

                    d.close();

                    reload();

                } catch (SQLException ex) {
                    error(ex);
                }
            }
        });

        content.getChildren().add(delete);

        if (linked) {

            Label message = new Label(
                    "Deletion unavailable while linked records exist or cannot be verified.");

            message.setWrapText(true);

            message.getStyleClass().add("small-text");

            content.getChildren().add(message);
        }
Region cover = new Region();

cover.getStyleClass().add("organization-profile-cover");

cover.setMinHeight(125);
cover.setPrefHeight(125);

content.getChildren().add(0, cover);
        ScrollPane scroll = new ScrollPane(content);

        scroll.setFitToWidth(true);
        scroll.setPrefViewportHeight(420);
        scroll.setPrefViewportWidth(500);

        d.getDialogPane().setContent(scroll);

        d.getDialogPane().getButtonTypes().add(
                ButtonType.CLOSE);

        d.showAndWait();
    }

    // ==============================
    // ADD / EDIT FORM
    // ==============================

    private void form(Organization o) {

        Dialog<ButtonType> d = new Dialog<>();

        d.setTitle(o == null
                ? "Add Organization"
                : "Edit Organization");

        TextField name = new TextField(
                o == null ? ""
                        : safe(o.getOrganizationName()));

        ComboBox<String> cat = new ComboBox<>();

        cat.setEditable(true);

        cat.setMaxWidth(Double.MAX_VALUE);

        cat.getItems().addAll(
                category.getItems().stream()
                        .filter(x -> !x.equals("All Categories"))
                        .collect(Collectors.toList()));

        cat.setValue(o == null
                ? null : o.getOrganizationCategory());

        cat.setPromptText("Select or enter category");

        TextField person = new TextField(
                o == null ? ""
                        : safe(o.getContactPerson()));

        TextField phone = new TextField(
                o == null ? ""
                        : safe(o.getPhoneNumber()));

        TextField email = new TextField(
                o == null ? ""
                        : safe(o.getEmailAddress()));

        TextArea address = new TextArea(
                o == null ? ""
                        : safe(o.getAddress()));

        address.setPrefRowCount(2);

        CheckBox donor = new CheckBox("Donor");

        CheckBox beneficiary =
                new CheckBox("Beneficiary");

        CheckBox contractor =
                new CheckBox("Contractor");

        if (o != null) {

            donor.setSelected(o.isDonor());

            beneficiary.setSelected(o.isBeneficiary());

            contractor.setSelected(o.isContractor());
        }

        styleDialog(d);

        name.setPromptText("Organization name");
        person.setPromptText("Full name");
        phone.setPromptText("Phone number");
        email.setPromptText("Email address");
        address.setPromptText("Organization address");

        HBox roleBox = new HBox(
                16, donor, beneficiary, contractor);

        roleBox.getStyleClass().add("org-role-box");

        VBox left = field("Phone number", phone);

        VBox right = field("Email address", email);

        HBox.setHgrow(left, Priority.ALWAYS);

        HBox.setHgrow(right, Priority.ALWAYS);

        Label warning = new Label();

        warning.getStyleClass().add("field-error");

        warning.setWrapText(true);

        VBox grid = new VBox(
                10,

                heading(o == null
                        ? "Register a new partner"
                        : "Update partner information"),

                field("Organization name *", name),

                field("Category *", cat),

                field("Roles * — select one or more",
                        roleBox),

                heading("Contact information"),

                field("Contact person", person),

                new HBox(12, left, right),

                field("Address", address),

                warning);

        grid.setPadding(new Insets(8));

        ScrollPane scroll = new ScrollPane(grid);

        scroll.setFitToWidth(true);

        scroll.setPrefViewportWidth(540);

        scroll.setPrefViewportHeight(490);

        d.getDialogPane().setContent(scroll);

        ButtonType save = new ButtonType(
                o == null
                        ? "Save Organization"
                        : "Save Changes",

                ButtonBar.ButtonData.OK_DONE);

        d.getDialogPane().getButtonTypes().addAll(
                save, ButtonType.CANCEL);

        d.getDialogPane().lookupButton(save)
                .getStyleClass().add("primary-button");

        d.getDialogPane().lookupButton(ButtonType.CANCEL)
                .getStyleClass().add("secondary-button");

        // Validation and saving

        d.getDialogPane().lookupButton(save)
                .addEventFilter(
                        javafx.event.ActionEvent.ACTION,
                        e -> {

            if (name.getText().trim().isEmpty()

                    || cat.getEditor().getText()
                            .trim().isEmpty()

                    || !(donor.isSelected()
                            || beneficiary.isSelected()
                            || contractor.isSelected())

                    || name.getText().trim().length() > 150

                    || cat.getEditor().getText()
                            .trim().length() > 50

                    || person.getText().trim().length() > 100

                    || phone.getText().trim().length() > 30

                    || email.getText().trim().length() > 150) {

                warning.setText(
                        "Enter required fields, select a role, and check field lengths.");

                e.consume();

                return;
            }

            if (!email.getText().trim().isEmpty()

                    && !email.getText().trim().matches(
                            "[^\\s@]+@[^\\s@]+\\.[^\\s@]+")) {

                warning.setText(
                        "Enter a valid email address.");

                e.consume();

                return;
            }

            try {

                Organization updated = new Organization(

                        o == null ? 0 : o.getOrgId(),

                        name.getText().trim(),

                        cat.getEditor().getText().trim(),

                        beneficiary.isSelected(),

                        donor.isSelected(),

                        contractor.isSelected(),

                        person.getText().trim(),

                        phone.getText().trim(),

                        email.getText().trim(),

                        address.getText().trim());

                if (o == null) {

                    dao.addOrganization(updated);

                } else {

                    dao.updateOrganization(updated);
                }

                reload();

            } catch (SQLException ex) {

                warning.setText(
                        "Unable to save. Check organization data and linked records.");

                ex.printStackTrace();

                e.consume();
            }
        });

        d.showAndWait();
    }

    // ==============================
    // UTILITY METHODS
    // ==============================

    private String safe(String s) {

        return s == null ? "" : s;
    }

    private String display(String s) {

        return safe(s).trim().isEmpty()
                ? "Not provided" : s;
    }

    private void error(Exception e) {

        e.printStackTrace();

        new Alert(
                Alert.AlertType.ERROR,
                e.getMessage()).showAndWait();
    }
}