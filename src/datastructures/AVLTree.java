package datastructures;
import java.util.ArrayList;
import model.Transaction;

public class AVLTree {

    private AVLNode root;

    public AVLTree() {
        root = null;
    }

    private int height(AVLNode node) {

        if (node == null) {
            return 0;
        }

        return node.height;
    }

    private int getBalance(AVLNode node) {

        if (node == null) {
            return 0;
        }

        return height(node.left) - height(node.right);
    }

    private void updateHeight(AVLNode node) {

        node.height = 1 + Math.max(
                height(node.left),
                height(node.right)
        );
    }

    private AVLNode rightRotate(AVLNode y) {

        AVLNode x = y.left;
        AVLNode T2 = x.right;

        x.right = y;
        y.left = T2;

        updateHeight(y);
        updateHeight(x);

        return x;
    }

    private AVLNode leftRotate(AVLNode x) {

        AVLNode y = x.right;
        AVLNode T2 = y.left;

        y.left = x;
        x.right = T2;

        updateHeight(x);
        updateHeight(y);

        return y;
    }

    private AVLNode balance(AVLNode node) {

        updateHeight(node);

        int balanceFactor = getBalance(node);

        if (balanceFactor > 1 && getBalance(node.left) >= 0) {
            return rightRotate(node);
        }

        if (balanceFactor < -1 && getBalance(node.right) <= 0) {
            return leftRotate(node);
        }

        if (balanceFactor > 1 && getBalance(node.left) < 0) {
            node.left = leftRotate(node.left);
            return rightRotate(node);
        }

        if (balanceFactor < -1 && getBalance(node.right) > 0) {
            node.right = rightRotate(node.right);
            return leftRotate(node);
        }

        return node;
    }

    public void insert(Transaction transaction) {
        root = insert(root, transaction);
    }

    private AVLNode insert(AVLNode node, Transaction transaction) {

        if (node == null) {
            return new AVLNode(transaction);
        }

        if (transaction.getId() < node.transaction.getId()) {

            node.left = insert(node.left, transaction);

        } else if (transaction.getId() > node.transaction.getId()) {

            node.right = insert(node.right, transaction);

        } else {

            return node;
        }

        updateHeight(node);

        return balance(node);
    }
    
public Transaction search(int id) {

    return search(root, id);
}

private Transaction search(AVLNode node, int id) {

    if (node == null) {
        return null;
    }

    if (id == node.transaction.getId()) {
        return node.transaction;
    }

    if (id < node.transaction.getId()) {
        return search(node.left, id);
    }

    return search(node.right, id);
}


public ArrayList<Transaction> getAllTransactions() {

    ArrayList<Transaction> result = new ArrayList<>();

    inorderTraversal(root, result);

    return result;
}

private void inorderTraversal(AVLNode node, ArrayList<Transaction> result) {

    if (node == null) {
        return;
    }

    inorderTraversal(node.left, result);

    result.add(node.transaction);

    inorderTraversal(node.right, result);
}
private AVLNode minValueNode(AVLNode node) {

    AVLNode current = node;

    while (current.left != null) {
        current = current.left;
    }

    return current;
}
public void delete(int id) {

    root = delete(root, id);
}

private AVLNode delete(AVLNode node, int id) {

    if (node == null) {
        return null;
    }

    if (id < node.transaction.getId()) {

        node.left = delete(node.left, id);

    } else if (id > node.transaction.getId()) {

        node.right = delete(node.right, id);

    } else {

        if (node.left == null) {
            return node.right;
        }

        else if (node.right == null) {
            return node.left;
        }

        AVLNode successor = minValueNode(node.right);

        node.transaction = successor.transaction;

        node.right = delete(node.right, successor.transaction.getId());
    }

    return balance(node);
}
}