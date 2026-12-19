
package com.energy.pmu.controllers;

import com.energy.pmu.model.Notification;
import com.energy.pmu.services.NotificationService;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;

import org.kordamp.ikonli.javafx.FontIcon;
import org.kordamp.ikonli.feather.Feather;

public class NotificationsController {

    @FXML private Label lblBellIcon;

    @FXML private Label lblTotal;
    @FXML private Label lblUnread;
    @FXML private Label lblUrgent;
    @FXML private Label lblUpcoming;
    @FXML private Label lblMessage;

    @FXML private Button btnRefresh;

    @FXML private TextField txtSearch;

    @FXML private ComboBox<String> cmbCategory;
    @FXML private ComboBox<String> cmbStatus;
    @FXML private ComboBox<String> cmbPriority;

    @FXML private VBox notificationList;

    private final NotificationService service =
            new NotificationService();

    private List<Notification> notifications =
            new ArrayList<>();

    @FXML
    private void initialize() {

        lblBellIcon.setGraphic(
                createIcon(Feather.BELL, "#FFFFFF", 23));

        btnRefresh.setGraphic(
                createIcon(Feather.REFRESH_CW,
                        "#168B70", 15));

        setupFilters();

        refreshNotifications();
    }

    private void setupFilters() {

        cmbCategory.getItems().setAll(
                "All Categories",
                "Project",
                "Tender",
                "Funding",
                "Activity");

        cmbStatus.getItems().setAll(
                "All Status",
                "Unread",
                "Read");

        cmbPriority.getItems().setAll(
                "All Priorities",
                "Urgent",
                "Warning",
                "Information");

        cmbCategory.getSelectionModel().selectFirst();
        cmbStatus.getSelectionModel().selectFirst();
        cmbPriority.getSelectionModel().selectFirst();

        cmbCategory.setOnAction(e -> renderNotifications());

        cmbStatus.setOnAction(e -> renderNotifications());

        cmbPriority.setOnAction(e -> renderNotifications());

        txtSearch.textProperty().addListener(
                (obs, oldValue, newValue)
                -> renderNotifications());
    }

    @FXML
    public void refreshNotifications() {

        try {

            notifications = service.getNotifications();

            lblMessage.setText("");

            updateStatistics();

            renderNotifications();

            refreshBell();

        } catch (SQLException e) {

            lblMessage.setText(
                    "Unable to load notifications.");

            lblMessage.setStyle(
                    "-fx-text-fill: #DC2626;");

            e.printStackTrace();
        }
    }

    private void updateStatistics() {

        long unread = notifications.stream()
                .filter(n -> !service.isRead(n))
                .count();

        long urgent = notifications.stream()
                .filter(n -> n.getDaysRemaining() < 0)
                .count();

        long upcoming = notifications.stream()
                .filter(n -> n.getDaysRemaining() >= 0)
                .count();

        lblTotal.setText(
                String.valueOf(notifications.size()));

        lblUnread.setText(String.valueOf(unread));

        lblUrgent.setText(String.valueOf(urgent));

        lblUpcoming.setText(String.valueOf(upcoming));
    }

    private void renderNotifications() {

        notificationList.getChildren().clear();

        String search = txtSearch.getText()
                .trim().toLowerCase(Locale.ROOT);

        String category = cmbCategory.getValue();
        String status = cmbStatus.getValue();
        String priority = cmbPriority.getValue();

        int visibleCount = 0;

        for (Notification notification : notifications) {

            boolean read = service.isRead(notification);

            String searchable =
                    (notification.getTitle()
                    + " "
                    + notification.getProjectName()
                    + " "
                    + notification.getCategory())
                    .toLowerCase(Locale.ROOT);

            if (!searchable.contains(search)) {
                continue;
            }

            if (category != null
                    && !category.equals("All Categories")
                    && !category.equals(
                            notification.getCategory())) {
                continue;
            }

            if ("Unread".equals(status) && read) {
                continue;
            }

            if ("Read".equals(status) && !read) {
                continue;
            }

            if (priority != null
                    && !priority.equals("All Priorities")
                    && !priority.equals(
                            notification.getPriority())) {
                continue;
            }

            notificationList.getChildren().add(
                    createNotificationCard(notification));

            visibleCount++;
        }

        if (visibleCount == 0) {

            notificationList.getChildren().add(
                    createEmptyState());
        }
    }

    private HBox createNotificationCard(
        Notification notification) {

    boolean read = service.isRead(notification);

    String color;
    String priorityClass;
    Feather icon;

    switch (notification.getPriority()) {

        case "Urgent":
            color = "#AD3633";
            priorityClass = "notice-urgent";
            icon = Feather.ALERT_CIRCLE;
            break;

        case "Warning":
            color = "#895B16";
            priorityClass = "notice-warning";
            icon = Feather.CLOCK;
            break;

        default:
            color = "#356D8B";
            priorityClass = "notice-info";
            icon = Feather.INFO;
            break;
    }

    HBox card = new HBox(11);

    card.setAlignment(Pos.CENTER_LEFT);

    card.getStyleClass().add("notification-item");

    if (!read) {
        card.getStyleClass().add("notification-unread");
    }

    StackPane iconBox = new StackPane();

    iconBox.setMinSize(36, 36);
    iconBox.setPrefSize(36, 36);
    iconBox.setMaxSize(36, 36);

    iconBox.getStyleClass().addAll(
            "notice-icon-box",
            priorityClass);

    iconBox.getChildren().add(
            createIcon(icon, color, 19));

    Label title = new Label(
            notification.getTitle());

    title.getStyleClass().add(
            "notification-item-title");

    title.setWrapText(true);

    Label project = new Label(
            notification.getProjectName());

    project.getStyleClass().add(
            "notification-item-description");

    project.setWrapText(true);

    Label date = new Label(
            notification.getMessage()
            + " | "
            + notification.getDueDate());

    date.getStyleClass().addAll(
            "notification-date",
            priorityClass);

    date.setWrapText(true);

    Label category = new Label(
            notification.getCategory());

    category.getStyleClass().add(
            "notification-category");

    HBox metadata = new HBox(
            7, category, date);

    metadata.setAlignment(Pos.CENTER_LEFT);

    VBox details = new VBox(
            3, title, project, metadata);

    HBox.setHgrow(details, Priority.ALWAYS);

    Button btnRead = new Button(
            read ? "Mark unread" : "Mark read");

    btnRead.getStyleClass().add(
            "notification-action");

    btnRead.setOnAction(e -> {

        if (service.isRead(notification)) {

            service.markAsUnread(notification);

        } else {

            service.markAsRead(notification);
        }

        updateStatistics();

        renderNotifications();

        refreshBell();
    });

    Button btnOpen = new Button("View Project");

    btnOpen.getStyleClass().add(
            "notification-action");

    btnOpen.setGraphic(
            createIcon(Feather.ARROW_RIGHT,
                    "#168B70", 12));

    btnOpen.setOnAction(e -> {

        MainLayoutController main =
                MainLayoutController.getInstance();

        if (main != null) {

            service.markAsRead(notification);

            updateStatistics();

            renderNotifications();

            refreshBell();

            main.openProjectWorkspace(
                    notification.getProjectId());
        }
    });

    VBox actions = new VBox(
            2, btnOpen, btnRead);

    actions.setAlignment(Pos.CENTER_RIGHT);

    card.getChildren().addAll(
            iconBox, details, actions);

    return card;
}

    private VBox createEmptyState() {

        FontIcon icon = createIcon(
                Feather.BELL, "#94A3B8", 36);

        Label title = new Label(
                "No notifications found");

        title.getStyleClass().add(
                "account-section-title");

        Label description = new Label(
                "You are all caught up, or no alerts match your filters.");

        description.getStyleClass().add(
                "section-subtitle");

        description.setWrapText(true);

        VBox empty = new VBox(
                12, icon, title, description);

        empty.setAlignment(Pos.CENTER);

        empty.setMinHeight(180);

        return empty;
    }

    @FXML
    private void markAllAsRead() {

        service.markAllAsRead(notifications);

        updateStatistics();

        renderNotifications();

        refreshBell();
    }

    private void refreshBell() {

        MainLayoutController main =
                MainLayoutController.getInstance();

        if (main != null) {

            main.refreshNotificationCount();
        }
    }

    private FontIcon createIcon(
            Feather icon,
            String color,
            int size) {

        FontIcon fontIcon = new FontIcon(icon);

        fontIcon.setIconSize(size);

        fontIcon.setIconColor(Color.web(color));

        return fontIcon;
    }
}
