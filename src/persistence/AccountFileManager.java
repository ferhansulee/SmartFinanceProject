package persistence;

import model.AccountType;
import model.FinancialAccount;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Base64;

public class AccountFileManager {

    private final Path filePath = Path.of("accounts.csv");

    public void saveAccounts(ArrayList<FinancialAccount> accounts) {

        ArrayList<String> lines = new ArrayList<>();

        for (FinancialAccount account : accounts) {

            String name = Base64.getEncoder().encodeToString(
                    account.getAccountName().getBytes(StandardCharsets.UTF_8)
            );

            String line = name + ";" +
                    account.getAccountType() + ";" +
                    account.getBalance();

            lines.add(line);
        }

        try {
            Files.write(filePath, lines, StandardCharsets.UTF_8);
            System.out.println("Hesaplar basariyla kaydedildi.");

        } catch (IOException e) {
            System.out.println("Hesaplar kaydedilirken hata olustu!");
        }
    }

    public ArrayList<FinancialAccount> loadAccounts() {

        ArrayList<FinancialAccount> accounts = new ArrayList<>();

        if (!Files.exists(filePath)) {
            return accounts;
        }

        try {
            for (String line : Files.readAllLines(filePath, StandardCharsets.UTF_8)) {

                String[] parts = line.split(";");

                String name = new String(
                        Base64.getDecoder().decode(parts[0]),
                        StandardCharsets.UTF_8
                );

                AccountType type = AccountType.valueOf(parts[1]);
                double balance = Double.parseDouble(parts[2]);

                FinancialAccount account =
                        new FinancialAccount(name, type, balance);

                accounts.add(account);
            }

        } catch (Exception e) {
            System.out.println("Hesaplar yuklenirken hata olustu!");
        }

        return accounts;
    }
}