package persistence;

import model.Budget;
import model.Category;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.YearMonth;
import java.util.ArrayList;

public class BudgetFileManager {

    private final Path filePath = Path.of("budgets.csv");

    // Bütçeleri CSV dosyasına kaydetme
    public void saveBudgets(ArrayList<Budget> budgets) {

        ArrayList<String> lines = new ArrayList<>();

        for (Budget budget : budgets) {

            String line = budget.getCategory() + ";"
                    + budget.getLimit() + ";"
                    + budget.getPeriod();

            lines.add(line);
        }

        try {
            Files.write(filePath, lines, StandardCharsets.UTF_8);
            System.out.println("Butceler basariyla kaydedildi.");

        } catch (IOException e) {
            System.out.println("Butceler kaydedilirken hata olustu!");
        }
    }

    // CSV dosyasından bütçeleri yükleme
    public ArrayList<Budget> loadBudgets() {

        ArrayList<Budget> budgets = new ArrayList<>();

        if (!Files.exists(filePath)) {
            return budgets;
        }

        try {
            for (String line : Files.readAllLines(filePath, StandardCharsets.UTF_8)) {

                String[] parts = line.split(";");

                Category category = Category.valueOf(parts[0]);
                double limit = Double.parseDouble(parts[1]);
                YearMonth period = YearMonth.parse(parts[2]);

                Budget budget = new Budget(category, limit, period);

                budgets.add(budget);
            }

        } catch (Exception e) {
            System.out.println("Butceler yuklenirken hata olustu!");
        }

        return budgets;
    }
}
