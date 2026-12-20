package service;

import model.Transaction;
import model.TransactionType;
import model.Category;
import model.Budget;
import model.Notification;
import datastructures.AVLTree;
import datastructures.TransactionStack;
import datastructures.NotificationQueue;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import persistence.NotificationFileManager;

public class FinanceService {

    private AVLTree transactions;
    private ArrayList<Budget> budgets;
    private TransactionStack undoStack;
    private NotificationQueue notificationQueue;
    private int nextId = 1;
    private int nextNotificationId = 1;
    private NotificationFileManager notificationFileManager;

    public FinanceService() {
    transactions = new AVLTree();
    budgets = new ArrayList<>();
    undoStack = new TransactionStack();
    notificationQueue = new NotificationQueue();

    notificationFileManager = new NotificationFileManager();

    loadNotifications();
}

    public int generateId() {
        return nextId++;
    }

    public Transaction createTransaction(
            String description,
            double amount,
            Category category,
            TransactionType type) {

        return createTransaction(description, amount, category, type, null);
    }

    public Transaction createTransaction(
            String description,
            double amount,
            Category category,
            TransactionType type,
            String accountName) {

        if (description == null || description.isBlank()) {
            throw new IllegalArgumentException("Aciklama bos olamaz.");
        }

        if (amount <= 0) {
            throw new IllegalArgumentException("Tutar sifirdan buyuk olmalidir.");
        }

        if (category == null || type == null) {
            throw new IllegalArgumentException("Kategori ve islem turu secilmelidir.");
        }

        int id = generateId();

        Transaction transaction = new Transaction(
                id,
                description,
                amount,
                category,
                type,
                LocalDate.now(),
                accountName
        );

        addTransaction(transaction);

        if (type == TransactionType.GELIR) {

            addNotification(
                    "Gelir eklendi: " + description
                            + " - " + amount + " TL",
                    "GELIR"
            );

        } else {

            addNotification(
                    "Gider eklendi: " + description
                            + " - " + amount + " TL",
                    "GIDER"
            );

        }

        checkBudgetNotification(category, type);

        return transaction;
    }

    private void checkBudgetNotification(
            Category category,
            TransactionType type) {

        if (type == TransactionType.GIDER) {

            YearMonth currentMonth = YearMonth.now();

            for (Budget budget : budgets) {

                if (budget.getCategory() == category
                        && budget.getPeriod().equals(currentMonth)) {

                    double spent = calculateCategoryExpense(
                            category,
                            currentMonth
                    );

                    double limit = budget.getLimit();

                    if (spent > limit) {

                        double exceededAmount = spent - limit;

                        addNotification(
                                category + " kategorisindeki butcenizi "
                                + exceededAmount + " TL astiniz. "
                                + "Toplam harcamaniz: " + spent
                                + " TL. Butce limitiniz: " + limit + " TL.",
                                "BUTCE"
                        );
                    }

                    break;
                }
            }
        }
    }

    public void addTransaction(Transaction transaction) {

        if (transaction == null) {
            throw new IllegalArgumentException("Islem bos olamaz.");
        }

        if (transactions.search(transaction.getId()) != null) {
            throw new IllegalArgumentException("Bu ID zaten kullaniliyor.");
        }

        transactions.insert(transaction);

        if (transaction.getId() >= nextId) {
            nextId = transaction.getId() + 1;
        }
    }

    public ArrayList<Transaction> getTransactions() {
        return transactions.getAllTransactions();
    }

    public Transaction searchTransaction(int id) {
        return transactions.search(id);
    }

    public void deleteTransaction(int id) {

    Transaction transaction = transactions.search(id);

    if (transaction == null) {
        System.out.println("Islem bulunamadi!");
        return;
    }

    transactions.delete(id);
    undoStack.removeById(id);
}

    public void updateTransaction(
            int id,
            Transaction updatedTransaction) {

        if (updatedTransaction == null) {
            throw new IllegalArgumentException(
                    "Guncellenecek islem bos olamaz."
            );
        }

        Transaction existingTransaction = transactions.search(id);

        if (existingTransaction == null) {
            System.out.println("Islem bulunamadi!");
            return;
        }

        if (updatedTransaction.getId() != id) {
            throw new IllegalArgumentException(
                    "Guncellenen islemin ID'si ayni kalmalidir."
            );
        }

        transactions.delete(id);
        transactions.insert(updatedTransaction);
        undoStack.removeById(id);
    }

    public double calculateIncome() {

        double total = 0;

        for (Transaction transaction : getTransactions()) {

            if (transaction.getType() == TransactionType.GELIR) {
                total += transaction.getAmount();
            }
        }

        return total;
    }

    public double calculateExpense() {

        double total = 0;

        for (Transaction transaction : getTransactions()) {

            if (transaction.getType() == TransactionType.GIDER) {
                total += transaction.getAmount();
            }
        }

        return total;
    }

    public double calculateBalance() {
        return calculateIncome() - calculateExpense();
    }

    public double calculateMonthlyIncome(YearMonth period) {

        double total = 0;

        for (Transaction transaction : getTransactions()) {

            if (transaction.getType() == TransactionType.GELIR
                    && YearMonth.from(transaction.getDate()).equals(period)) {

                total += transaction.getAmount();
            }
        }

        return total;
    }

    public double calculateMonthlyExpense(YearMonth period) {

        double total = 0;

        for (Transaction transaction : getTransactions()) {

            if (transaction.getType() == TransactionType.GIDER
                    && YearMonth.from(transaction.getDate()).equals(period)) {

                total += transaction.getAmount();
            }
        }

        return total;
    }

    public void addBudget(Budget budget) {

        if (budget.getLimit() <= 0) {
            throw new IllegalArgumentException(
                    "Butce sifirdan buyuk olmalidir."
            );
        }

        for (Budget existingBudget : budgets) {

            if (existingBudget.getCategory() == budget.getCategory()
                    && existingBudget.getPeriod().equals(budget.getPeriod())) {

                existingBudget.setLimit(budget.getLimit());
                return;
            }
        }

        budgets.add(budget);
    }

    public ArrayList<Budget> getBudgets() {
        return budgets;
    }

    public double calculateCategoryExpense(
            Category category,
            YearMonth period) {

        double total = 0;

        for (Transaction transaction : getTransactions()) {

            if (transaction.getType() == TransactionType.GIDER
                    && transaction.getCategory() == category
                    && YearMonth.from(transaction.getDate()).equals(period)) {

                total += transaction.getAmount();
            }
        }

        return total;
    }

    public double calculateRemainingBudget(
            Category category,
            YearMonth period) {

        for (Budget budget : budgets) {

            if (budget.getCategory() == category
                    && budget.getPeriod().equals(period)) {

                double spent = calculateCategoryExpense(category, period);

                return budget.getLimit() - spent;
            }
        }

        return 0;
    }

    public boolean isBudgetExceeded(
            Category category,
            YearMonth period) {

        for (Budget budget : budgets) {

            if (budget.getCategory() == category
                    && budget.getPeriod().equals(period)) {

                double spent = calculateCategoryExpense(category, period);

                return spent > budget.getLimit();
            }
        }

        return false;
    }

    public void recordAddedTransaction(Transaction transaction) {
        undoStack.push(transaction);
    }

    public Transaction undoLastAddedTransaction() {

        if (undoStack.isEmpty()) {
            return null;
        }

        Transaction transaction = undoStack.pop();

        deleteTransaction(transaction.getId());

        return transaction;
    }

    public void addNotification(String message, String type) {

    Notification notification = new Notification(
            nextNotificationId++,
            message,
            type
    );

    notificationQueue.enqueue(notification);

    saveNotifications();
}

    public String getNextNotification() {

    Notification notification = notificationQueue.dequeue();

    if (notification == null) {
        return null;
    }

    saveNotifications();

    return notification.getMessage();
}

    public ArrayList<Notification> getAllNotifications() {
        return notificationQueue.getAllNotifications();
    }

    public boolean hasNotifications() {
        return !notificationQueue.isEmpty();
    }

    public boolean removeNotification(int id) {

    boolean removed = notificationQueue.removeNotification(id);

    if (removed) {
        saveNotifications();
    }

    return removed;
}

    public void clearNotifications() {

    notificationQueue.clear();

    saveNotifications();
}

    public boolean markNotificationAsRead(int id) {

    for (Notification notification :
            notificationQueue.getAllNotifications()) {

        if (notification.getId() == id) {

            notification.markAsRead();

            saveNotifications();

            return true;
        }
    }

    return false;
}
    public int getUnreadNotificationCount() {

        int count = 0;

        for (Notification notification :
                notificationQueue.getAllNotifications()) {

            if (!notification.isRead()) {
                count++;
            }
        }

        return count;
    }

    public void removeBudget(Budget budget) {
        budgets.remove(budget);
    }

    private void loadNotifications() {

    ArrayList<Notification> notifications =
            notificationFileManager.loadNotifications();

    for (Notification notification : notifications) {

        notificationQueue.enqueue(notification);

        if (notification.getId() >= nextNotificationId) {
            nextNotificationId = notification.getId() + 1;
        }
    }
}

private void saveNotifications() {

    notificationFileManager.saveNotifications(
            notificationQueue.getAllNotifications()
    );
}
}