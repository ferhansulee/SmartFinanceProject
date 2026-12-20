package datastructures;

import model.Transaction;

public class TransactionStack {

    private static class Node {
        Transaction transaction;
        Node next;

        Node(Transaction transaction) {
            this.transaction = transaction;
            this.next = null;
        }
    }

    private Node top;

    public TransactionStack() {
        top = null;
    }

    public void push(Transaction transaction) {
        Node newNode = new Node(transaction);

        newNode.next = top;
        top = newNode;
    }

    public Transaction pop() {

        if (top == null) {
            return null;
        }

        Transaction transaction = top.transaction;
        top = top.next;

        return transaction;
    }

    public void removeById(int id) {

        Node current = top;
        Node previous = null;

        while (current != null) {

            if (current.transaction.getId() == id) {

                if (previous == null) {
                    top = current.next;
                } else {
                    previous.next = current.next;
                }

                return;
            }

            previous = current;
            current = current.next;
        }
    }

    public boolean isEmpty() {
        return top == null;
    }
}