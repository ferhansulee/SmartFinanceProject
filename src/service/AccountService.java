package service;

import model.FinancialAccount;
import java.util.ArrayList;

public class AccountService {

    private ArrayList<FinancialAccount> accounts;

    public AccountService() {
        accounts = new ArrayList<>();
    }

    public void addAccount(FinancialAccount account) {

        if (account == null) {
            throw new IllegalArgumentException("Hesap bos olamaz.");
        }

        if (findAccount(account.getAccountName()) != null) {
            throw new IllegalArgumentException("Bu hesap adi zaten kullaniliyor.");
        }

        accounts.add(account);
    }

    public ArrayList<FinancialAccount> getAccounts() {
        return accounts;
    }

    public FinancialAccount findAccount(String accountName) {

        for (FinancialAccount account : accounts) {

            if (account.getAccountName().equalsIgnoreCase(accountName)) {
                return account;
            }
        }

        return null;
    }

    public void deleteAccount(FinancialAccount account) {

        if (account == null) {
            throw new IllegalArgumentException("Silinecek hesap bulunamadi.");
        }

        if (!accounts.remove(account)) {
            throw new IllegalArgumentException("Hesap bulunamadi.");
        }
    }

    public void transferMoney(
            FinancialAccount source,
            FinancialAccount destination,
            double amount,
            double fee) {

        if (source == null || destination == null) {
            throw new IllegalArgumentException("Hesap bulunamadi.");
        }

        if (source == destination) {
            throw new IllegalArgumentException("Ayni hesaplara transfer yapilamaz.");
        }

        if (amount <= 0) {
            throw new IllegalArgumentException("Transfer tutari pozitif olmalidir.");
        }

        if (fee < 0) {
            throw new IllegalArgumentException("Transfer ucreti negatif olamaz.");
        }

        double totalAmount = amount + fee;

        if (source.getBalance() < totalAmount) {
            throw new IllegalArgumentException("Yetersiz bakiye!");
        }

        source.setBalance(source.getBalance() - totalAmount);
        destination.setBalance(destination.getBalance() + amount);
    }
}