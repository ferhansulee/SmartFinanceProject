package persistence;

import model.Notification;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Base64;

public class NotificationFileManager {

    private final Path filePath = Paths.get("notifications.csv");

    public void saveNotifications(ArrayList<Notification> notifications) {

        try (BufferedWriter writer = Files.newBufferedWriter(
                filePath, StandardCharsets.UTF_8)) {

            for (Notification notification : notifications) {

                String message = Base64.getEncoder().encodeToString(
                        notification.getMessage().getBytes(StandardCharsets.UTF_8)
                );

                String type = Base64.getEncoder().encodeToString(
                        notification.getType().getBytes(StandardCharsets.UTF_8)
                );

                writer.write(
                        notification.getId() + ";"
                        + message + ";"
                        + type + ";"
                        + notification.getDate() + ";"
                        + notification.isRead()
                );

                writer.newLine();
            }

        } catch (IOException e) {
            throw new RuntimeException("Bildirimler kaydedilemedi.", e);
        }
    }

    public ArrayList<Notification> loadNotifications() {

        ArrayList<Notification> notifications = new ArrayList<>();

        if (!Files.exists(filePath)) {
            return notifications;
        }

        try (BufferedReader reader = Files.newBufferedReader(
                filePath, StandardCharsets.UTF_8)) {

            String line;

            while ((line = reader.readLine()) != null) {

                String[] parts = line.split(";", -1);

                if (parts.length != 5) {
                    continue;
                }

                int id = Integer.parseInt(parts[0]);

                String message = new String(
                        Base64.getDecoder().decode(parts[1]),
                        StandardCharsets.UTF_8
                );

                String type = new String(
                        Base64.getDecoder().decode(parts[2]),
                        StandardCharsets.UTF_8
                );

                LocalDateTime date = LocalDateTime.parse(parts[3]);
                boolean read = Boolean.parseBoolean(parts[4]);

                notifications.add(
                        new Notification(id, message, type, date, read)
                );
            }

        } catch (IOException | IllegalArgumentException e) {
            throw new RuntimeException("Bildirimler yüklenemedi.", e);
        }

        return notifications;
    }
}