package model;

import java.time.LocalDate;

public class Transaction {

    private int id;
    private String description;
    private double amount;
    private Category category;
    private TransactionType type;
    private LocalDate date;
    private String accountName;

    public Transaction(int id, String description, double amount,
                       Category category, TransactionType type, LocalDate date) {

        this(id, description, amount, category, type, date, null);
    }

    public Transaction(int id, String description, double amount,
                       Category category, TransactionType type,
                       LocalDate date, String accountName) {

        this.id = id;
        this.description = description;
        this.amount = amount;
        this.category = category;
        this.type = type;
        this.date = date;
        this.accountName = accountName;
    }

    public int getId() {
        return id;
    }

    public String getDescription() {
        return description;
    }

    public double getAmount() {
        return amount;
    }

    public Category getCategory() {
        return category;
    }

    public TransactionType getType() {
        return type;
    }

    public LocalDate getDate() {
        return date;
    }

    public String getAccountName() {
        return accountName;
    }
}