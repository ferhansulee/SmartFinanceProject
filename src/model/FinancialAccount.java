
package model;

public class FinancialAccount {

    private String accountName;
    private AccountType accountType;
    private double balance;

    public FinancialAccount(String accountName, AccountType accountType, double balance) {

        if (accountName == null || accountName.isBlank()) {
            throw new IllegalArgumentException("Hesap adi bos olamaz.");
        }

        if (accountType == null) {
            throw new IllegalArgumentException("Hesap turu secilmelidir.");
        }

        if (balance < 0) {
            throw new IllegalArgumentException("Bakiye negatif olamaz.");
        }

        this.accountName = accountName;
        this.accountType = accountType;
        this.balance = balance;
    }

    public String getAccountName() {
        return accountName;
    }

    public AccountType getAccountType() {
        return accountType;
    }

    public double getBalance() {
        return balance;
    }

    public void setBalance(double balance) {

        if (balance < 0) {
            throw new IllegalArgumentException("Bakiye negatif olamaz.");
        }

        this.balance = balance;
    }
}
