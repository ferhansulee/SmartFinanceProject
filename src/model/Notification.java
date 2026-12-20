package model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Notification {

    private int id;
    private String message;
    private String type;
    private LocalDateTime date;
    private boolean read;

    public Notification(int id, String message, String type) {
        this(id, message, type, LocalDateTime.now(), false);
    }

    public Notification(
            int id,
            String message,
            String type,
            LocalDateTime date,
            boolean read) {

        this.id = id;
        this.message = message;
        this.type = type;
        this.date = date;
        this.read = read;
    }

    public int getId() {
        return id;
    }

    public String getMessage() {
        return message;
    }

    public String getType() {
        return type;
    }

    public LocalDateTime getDate() {
        return date;
    }

    public String getFormattedDate() {
        DateTimeFormatter formatter =
                DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

        return date.format(formatter);
    }

    public boolean isRead() {
        return read;
    }

    public void markAsRead() {
        read = true;
    }
}