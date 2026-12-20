package datastructures;

import model.Transaction;

public class AVLNode {

    Transaction transaction;

    AVLNode left;
    AVLNode right;

    int height;

    public AVLNode(Transaction transaction) {

        this.transaction = transaction;

        this.left = null;
        this.right = null;

        this.height = 1;
    }
}