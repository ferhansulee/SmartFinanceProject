package persistence;

import model.Transaction;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

public class TransactionFileManager {

    private static final String FILE_NAME = "transactions.csv";

    public void saveTransactions(ArrayList<Transaction> transactions) {

        List<String> lines = new ArrayList<>();

        for (Transaction transaction : transactions) {

            String description = Base64.getEncoder().encodeToString(
                    transaction.getDescription().getBytes(StandardCharsets.UTF_8)
            );

            String accountName = "-";

            if (transaction.getAccountName() != null) {
                accountName = Base64.getEncoder().encodeToString(
                        transaction.getAccountName().getBytes(StandardCharsets.UTF_8)
                );
            }

            String line =
                    transaction.getId() + ";" +
                    description + ";" +
                    transaction.getAmount() + ";" +
                    transaction.getCategory() + ";" +
                    transaction.getType() + ";" +
                    transaction.getDate() + ";" +
                    accountName;

            lines.add(line);
        }

        try {
            Files.write(
                    Path.of(FILE_NAME),
                    lines,
                    StandardCharsets.UTF_8
            );

            System.out.println("Veriler başarıyla kaydedildi!");

        } catch (IOException e) {
            System.out.println("Dosyaya kayıt yapılırken hata oluştu!");
            e.printStackTrace();
        }
    }

    public ArrayList<Transaction> loadTransactions() {

        ArrayList<Transaction> transactions = new ArrayList<>();

        Path path = Path.of(FILE_NAME);

        if (!Files.exists(path)) {
            return transactions;
        }

        try {

            List<String> lines = Files.readAllLines(
                    path,
                    StandardCharsets.UTF_8
            );

            for (String line : lines) {

                String[] parts = line.split(";", -1);

                int id = Integer.parseInt(parts[0]);

                String description = new String(
                        Base64.getDecoder().decode(parts[1]),
                        StandardCharsets.UTF_8
                );

                double amount = Double.parseDouble(parts[2]);

                model.Category category =
                        model.Category.valueOf(parts[3]);

                model.TransactionType type =
                        model.TransactionType.valueOf(parts[4]);

                java.time.LocalDate date =
                        java.time.LocalDate.parse(parts[5]);

                String accountName = null;

                if (parts.length > 6 && !parts[6].equals("-")) {
                    accountName = new String(
                            Base64.getDecoder().decode(parts[6]),
                            StandardCharsets.UTF_8
                    );
                }

                Transaction transaction = new Transaction(
                        id,
                        description,
                        amount,
                        category,
                        type,
                        date,
                        accountName
                );

                transactions.add(transaction);
            }

        } catch (Exception e) {
            System.out.println("Dosya okunurken hata oluştu!");
            e.printStackTrace();
        }

        return transactions;
    }
}