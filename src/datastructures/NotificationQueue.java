package datastructures;

import model.Notification;
import java.util.ArrayList;

public class NotificationQueue {

    private Node front;
    private Node rear;

    private static class Node {

        Notification data;
        Node next;

        Node(Notification data) {
            this.data = data;
            this.next = null;
        }
    }

    public void enqueue(Notification notification) {

        Node newNode = new Node(notification);

        if (rear == null) {
            front = newNode;
            rear = newNode;
        } else {
            rear.next = newNode;
            rear = newNode;
        }
    }

    public Notification dequeue() {

        if (front == null) {
            return null;
        }

        Notification notification = front.data;

        front = front.next;

        if (front == null) {
            rear = null;
        }

        return notification;
    }

    public ArrayList<Notification> getAllNotifications() {

        ArrayList<Notification> notifications = new ArrayList<>();

        Node current = front;

        while (current != null) {
            notifications.add(current.data);
            current = current.next;
        }

        return notifications;
    }

    public boolean removeNotification(int id) {

        if (front == null) {
            return false;
        }

        if (front.data.getId() == id) {

            front = front.next;

            if (front == null) {
                rear = null;
            }

            return true;
        }

        Node current = front;

        while (current.next != null) {

            if (current.next.data.getId() == id) {

                if (current.next == rear) {
                    rear = current;
                }

                current.next = current.next.next;

                return true;
            }

            current = current.next;
        }

        return false;
    }

    public void clear() {
        front = null;
        rear = null;
    }

    public boolean isEmpty() {
        return front == null;
    }
}
