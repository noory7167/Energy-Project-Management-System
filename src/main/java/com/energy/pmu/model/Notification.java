
package com.energy.pmu.model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class Notification {

    private final String id;
    private final int projectId;
    private final String projectName;
    private final String category;
    private final String title;
    private final LocalDate dueDate;

    public Notification(String id,
                        int projectId,
                        String projectName,
                        String category,
                        String title,
                        LocalDate dueDate) {

        this.id = id;
        this.projectId = projectId;
        this.projectName = projectName;
        this.category = category;
        this.title = title;
        this.dueDate = dueDate;
    }

    public String getId() {
        return id;
    }

    public int getProjectId() {
        return projectId;
    }

    public String getProjectName() {
        return projectName;
    }

    public String getCategory() {
        return category;
    }

    public String getTitle() {
        return title;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public long getDaysRemaining() {

        return ChronoUnit.DAYS.between(
                LocalDate.now(), dueDate);
    }

    public String getPriority() {

        if (getDaysRemaining() < 0) {
            return "Urgent";
        }

        if (getDaysRemaining() <= 7) {
            return "Warning";
        }

        return "Information";
    }

    public String getMessage() {

        long days = getDaysRemaining();

        if (days < 0) {
            return "Overdue by " + Math.abs(days)
                    + " day(s)";
        }

        if (days == 0) {
            return "Due today";
        }

        return "Due in " + days + " day(s)";
    }
}
