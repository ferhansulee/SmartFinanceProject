package app;

import model.Transaction;
import model.TransactionType;
import model.Category;
import model.Budget;
import model.FinancialAccount;
import model.AccountType;

import service.FinanceService;
import service.AccountService;

import persistence.TransactionFileManager;
import persistence.AccountFileManager;
import persistence.BudgetFileManager;
import persistence.RouteFileManager;
import java.io.IOException;
import algorithms.QuickSort;
import algorithms.MergeSort;
import algorithms.BinarySearch;
import algorithms.FinancialRouteGraph;

import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Scanner;

public class Main {

    static Scanner scanner = new Scanner(System.in);

    static FinanceService service = new FinanceService();
    static TransactionFileManager fileManager = new TransactionFileManager();

    static AccountService accountService = new AccountService();
    static FinancialRouteGraph routeGraph = new FinancialRouteGraph();

    static AccountFileManager accountFileManager = new AccountFileManager();
    static BudgetFileManager budgetFileManager = new BudgetFileManager();
    static RouteFileManager routeFileManager = new RouteFileManager();

    public static void main(String[] args) throws IOException{

        ArrayList<Transaction> loadedTransactions =
                fileManager.loadTransactions();

        ArrayList<FinancialAccount> loadedAccounts =
                accountFileManager.loadAccounts();

        for (FinancialAccount account : loadedAccounts) {
            accountService.addAccount(account);
            routeGraph.addAccount(account.getAccountName());
        }

        System.out.println(loadedAccounts.size() + " hesap yüklendi.");

        routeFileManager.loadConnections(routeGraph);

        for (Transaction transaction : loadedTransactions) {
            service.addTransaction(transaction);
        }

        System.out.println(loadedTransactions.size() + " işlem yüklendi.");

        ArrayList<Budget> loadedBudgets =
                budgetFileManager.loadBudgets();

        for (Budget budget : loadedBudgets) {
            service.addBudget(budget);
        }

        System.out.println(loadedBudgets.size() + " bütçe yüklendi.");

        boolean devam = true;

        while (devam) {

            System.out.println("\n===== SMART FINANCE =====");
            System.out.println("1. Gelir Ekle");
            System.out.println("2. Gider Ekle");
            System.out.println("3. İşlemleri Listele");
            System.out.println("4. İşlem Sil");
            System.out.println("5. İşlem Güncelle");
            System.out.println("6. Toplam Geliri Göster");
            System.out.println("7. Toplam Gideri Göster");
            System.out.println("8. Bakiyeyi Göster");
            System.out.println("9. Aylık Bütçe Belirle");
            System.out.println("10. Bütçeleri Listele");
            System.out.println("11. Aylık Özeti Göster");
            System.out.println("12. İşlemleri Tutara Göre Sırala");
            System.out.println("13. İşlemleri Tarihe Göre Sırala");
            System.out.println("14. ID ile İşlem Ara");
            System.out.println("15. Son İşlemi Geri Al");
            System.out.println("16. Bildirimleri Görüntüle");
            System.out.println("17. Yeni Hesap Oluştur");
            System.out.println("18. Hesapları Listele");
            System.out.println("19. Hesaplar Arasında Bağlantı Oluştur");
            System.out.println("20. En Düşük Maliyetli Transfer Yolunu Bul");
            System.out.println("21. Hesaplar Arası Para Transferi");
            System.out.println("0. Çıkış");

            int secim = readIntInRange("Seçiminiz: ", 0, 21);

            switch (secim) {

                case 1:
                    addTransaction(TransactionType.GELIR);
                    break;

                case 2:
                    addTransaction(TransactionType.GIDER);
                    break;

                case 3:
                    listTransactions();
                    waitForEnter();
                    break;

                case 4:
                    deleteTransaction();
                    break;

                case 5:
                    updateTransaction();
                    break;

                case 6:
                    System.out.println("Toplam Gelir: " +
                            service.calculateIncome() + " TL");
                    break;

                case 7:
                    System.out.println("Toplam Gider: " +
                            service.calculateExpense() + " TL");
                    break;

                case 8:
                    System.out.println("Mevcut Bakiye: " +
                            service.calculateBalance() + " TL");
                    break;

                case 9:
                    addBudget();
                    break;

                case 10:
                    showBudgets();
                    break;

                case 11:
                    showMonthlySummary();
                    break;

                case 12:
                    sortTransactionsByAmount();
                    break;

                case 13:
                    sortTransactionsByDate();
                    break;

                case 14:
                    searchTransactionById();
                    break;

                case 15:
                    undoLastTransaction();
                    break;

                case 16:
                    showNotifications();
                    break;

                case 17:
                    addAccount();
                    break;

                case 18:
                    showAccounts();
                    break;

                case 19:
                    addAccountConnection();
                    break;

                case 20:
                    findCheapestRoute();
                    break;

                case 21:
                    transferBetweenAccounts();
                    break;

                case 0:
                    devam = false;
                    System.out.println("Programdan çıkılıyor...");
                    break;
            }
        }

        fileManager.saveTransactions(service.getTransactions());
        accountFileManager.saveAccounts(accountService.getAccounts());
        budgetFileManager.saveBudgets(service.getBudgets());
        routeFileManager.saveConnections(routeGraph);

        scanner.close();
    }

    public static void addTransaction(TransactionType type) {

    System.out.print("Açıklama: ");
    String description = scanner.nextLine();

    while (description.trim().isEmpty()) {
        System.out.println("Açıklama boş bırakılamaz!");
        System.out.print("Açıklama: ");
        description = scanner.nextLine();
    }

    double amount = readPositiveDouble("Tutar: ");

    Category category = selectCategory(type);

    try {

        Transaction transaction = service.createTransaction(
                description,
                amount,
                category,
                type
        );

        service.recordAddedTransaction(transaction);

        fileManager.saveTransactions(service.getTransactions());

        System.out.println("İşlem başarıyla eklendi!");
        System.out.println("İşlem numarası: " + transaction.getId());

    } catch (IllegalArgumentException e) {
        System.out.println("Hata: " + e.getMessage());
    }
}

    public static Category selectCategory(TransactionType type) {

        Category[] categories;

        if (type == TransactionType.GELIR) {

            categories = new Category[]{
                    Category.MAAS,
                    Category.BURS,
                    Category.HARCLIK,
                    Category.YATIRIM,
                    Category.DIGER_GELIR
            };

        } else {

            categories = new Category[]{
                    Category.YIYECEK,
                    Category.ULASIM,
                    Category.EGITIM,
                    Category.FATURALAR,
                    Category.ALISVERIS,
                    Category.EGLENCE,
                    Category.SAGLIK,
                    Category.DIGER_GIDER
            };
        }

        System.out.println("\nKategoriler:");

        for (int i = 0; i < categories.length; i++) {
            System.out.println((i + 1) + ". " + categories[i]);
        }

        int secim = readIntInRange(
                "Kategori seçiniz: ",
                1,
                categories.length
        );

        return categories[secim - 1];
    }

    public static void listTransactions() {

        ArrayList<Transaction> transactions = service.getTransactions();

        if (transactions.isEmpty()) {
            System.out.println("Henüz kayıtlı işlem bulunmuyor.");
            return;
        }

        System.out.println("\n===== İŞLEMLER =====");

        for (Transaction transaction : transactions) {

            System.out.println("--------------------");
            System.out.println("ID: " + transaction.getId());
            System.out.println("Açıklama: " + transaction.getDescription());
            System.out.println("Tutar: " + transaction.getAmount() + " TL");
            System.out.println("Kategori: " + transaction.getCategory());
            System.out.println("Tür: " + transaction.getType());
            System.out.println("Tarih: " + transaction.getDate());
        }
    }

    public static void deleteTransaction() {

    int id = readInt("Silmek istediğiniz işlem ID'si: ");

    Transaction transaction = service.searchTransaction(id);

    if (transaction == null) {
        System.out.println("İşlem bulunamadı!");
        return;
    }

    service.deleteTransaction(id);

    fileManager.saveTransactions(service.getTransactions());

    System.out.println("İşlem başarıyla silindi.");
}

    public static void updateTransaction() {

    int id = readInt("Güncellemek istediğiniz işlem ID'si: ");

    Transaction oldTransaction = service.searchTransaction(id);

    if (oldTransaction == null) {
        System.out.println("İşlem bulunamadı!");
        return;
    }

    System.out.print("Yeni açıklama: ");
    String description = scanner.nextLine();

    while (description.trim().isEmpty()) {
        System.out.println("Açıklama boş bırakılamaz!");
        System.out.print("Yeni açıklama: ");
        description = scanner.nextLine();
    }

    double amount = readPositiveDouble("Yeni tutar: ");

    Transaction updatedTransaction = new Transaction(
            id,
            description,
            amount,
            oldTransaction.getCategory(),
            oldTransaction.getType(),
            oldTransaction.getDate()
    );

    try {

        service.updateTransaction(id, updatedTransaction);

        fileManager.saveTransactions(service.getTransactions());

        System.out.println("İşlem başarıyla güncellendi!");

    } catch (IllegalArgumentException e) {
        System.out.println("Hata: " + e.getMessage());
    }
}
    public static void addBudget() {

        Category[] categories = {
                Category.YIYECEK,
                Category.ULASIM,
                Category.EGITIM,
                Category.FATURALAR,
                Category.ALISVERIS,
                Category.EGLENCE,
                Category.SAGLIK,
                Category.DIGER_GIDER
        };

        System.out.println("\nGider kategorileri:");

        for (int i = 0; i < categories.length; i++) {
            System.out.println((i + 1) + ". " + categories[i]);
        }

        int secim = readIntInRange(
                "Kategori seçiniz: ",
                1,
                categories.length
        );

        Category category = categories[secim - 1];

        double limit = readPositiveDouble("Aylık bütçe limiti: ");

        int month = readIntInRange("Ay (1-12): ", 1, 12);

        try {

            int year = YearMonth.now().getYear();

            YearMonth period = YearMonth.of(year, month);

            Budget budget = new Budget(category, limit, period);

            service.addBudget(budget);

            budgetFileManager.saveBudgets(service.getBudgets());

            System.out.println("Bütçe başarıyla kaydedildi!");

        } catch (IllegalArgumentException e) {
            System.out.println("Hata: " + e.getMessage());
        }
    }

    public static void showBudgets() {

        ArrayList<Budget> budgets = service.getBudgets();

        if (budgets.isEmpty()) {
            System.out.println("Henüz bütçe belirlenmemiş.");
            return;
        }

        System.out.println("\n===== BÜTÇELER =====");

        for (Budget budget : budgets) {

            double spent = service.calculateCategoryExpense(
                    budget.getCategory(),
                    budget.getPeriod()
            );

            double remaining = service.calculateRemainingBudget(
                    budget.getCategory(),
                    budget.getPeriod()
            );

            System.out.println("--------------------");
            System.out.println("Kategori: " + budget.getCategory());
            System.out.println("Dönem: " + budget.getPeriod());
            System.out.println("Bütçe Limiti: " + budget.getLimit() + " TL");
            System.out.println("Harcanan: " + spent + " TL");
            System.out.println("Kalan: " + remaining + " TL");

            if (service.isBudgetExceeded(
                    budget.getCategory(),
                    budget.getPeriod())) {

                System.out.println("UYARI: Bütçe aşıldı!");
            }
        }
    }

    public static void showMonthlySummary() {

        int year;
        int month;

        while (true) {

            year = readIntInRange("Yıl: ", 1, 9999);
            month = readIntInRange("Ay (1-12): ", 1, 12);

            try {
                YearMonth.of(year, month);
                break;

            } catch (IllegalArgumentException e) {
                System.out.println("Geçersiz tarih! Tekrar deneyiniz.");
            }
        }

        YearMonth period = YearMonth.of(year, month);

        double income = service.calculateMonthlyIncome(period);
        double expense = service.calculateMonthlyExpense(period);
        double balance = income - expense;

        System.out.println("\n===== AYLIK ÖZET =====");
        System.out.println("Dönem: " + period);
        System.out.println("Toplam Gelir: " + income + " TL");
        System.out.println("Toplam Gider: " + expense + " TL");
        System.out.println("Aylık Bakiye: " + balance + " TL");
    }

    public static void sortTransactionsByAmount() {

        ArrayList<Transaction> transactions = service.getTransactions();

        if (transactions.isEmpty()) {
            System.out.println("Sıralanacak işlem bulunmuyor.");
            return;
        }

        QuickSort.sortByAmount(transactions);

        System.out.println("\n===== TUTARA GÖRE SIRALANMIŞ İŞLEMLER =====");

        for (Transaction transaction : transactions) {

            System.out.println(
                    transaction.getDescription() + " - " +
                            transaction.getAmount() + " TL"
            );
        }
    }

    public static void sortTransactionsByDate() {

        ArrayList<Transaction> transactions = service.getTransactions();

        if (transactions.isEmpty()) {
            System.out.println("Sıralanacak işlem bulunmuyor.");
            return;
        }

        MergeSort.sortByDate(transactions);

        System.out.println("\n===== TARİHE GÖRE SIRALANMIŞ İŞLEMLER =====");

        for (Transaction transaction : transactions) {

            System.out.println(
                    transaction.getDate() + " - " +
                            transaction.getDescription() + " - " +
                            transaction.getAmount() + " TL"
            );
        }
    }

    public static void searchTransactionById() {

        int id = readInt("Aranacak işlem ID'si: ");

        ArrayList<Transaction> transactions = service.getTransactions();

        Transaction transaction = BinarySearch.searchById(transactions, id);

        if (transaction == null) {
            System.out.println("İşlem bulunamadı!");

        } else {

            System.out.println("\n===== BULUNAN İŞLEM =====");
            System.out.println("ID: " + transaction.getId());
            System.out.println("Açıklama: " + transaction.getDescription());
            System.out.println("Tutar: " + transaction.getAmount() + " TL");
            System.out.println("Kategori: " + transaction.getCategory());
            System.out.println("Tür: " + transaction.getType());
            System.out.println("Tarih: " + transaction.getDate());
        }
    }

    public static void undoLastTransaction() {

    Transaction transaction = service.undoLastAddedTransaction();

    if (transaction == null) {

        System.out.println("Geri alınacak işlem bulunamadı!");

    } else {

        fileManager.saveTransactions(service.getTransactions());

        System.out.println(
                transaction.getDescription() +
                        " işlemi geri alındı!"
        );
    }
}
    public static void showNotifications() {

        if (!service.hasNotifications()) {

            System.out.println("Yeni bildiriminiz bulunmuyor!");

        } else {

            System.out.println("\n--- BİLDİRİMLER ---");

            while (service.hasNotifications()) {

                String notification = service.getNextNotification();

                System.out.println("- " + notification);
            }
        }

        waitForEnter();
    }

    public static void addAccount() {

        System.out.println("\n===== HESAP OLUŞTUR =====");

        AccountType[] types = AccountType.values();

        for (int i = 0; i < types.length; i++) {
            System.out.println((i + 1) + ". " + types[i]);
        }

        int choice = readIntInRange(
                "Hesap türünü seçiniz: ",
                1,
                types.length
        );

        AccountType type = types[choice - 1];

        System.out.print("Hesap adı: ");
        String name = scanner.nextLine();

        while (name.trim().isEmpty()) {
            System.out.println("Hesap adı boş bırakılamaz!");
            System.out.print("Hesap adı: ");
            name = scanner.nextLine();
        }

        double balance = readNonNegativeDouble("Başlangıç bakiyesi: ");

        try {

            FinancialAccount account =
                    new FinancialAccount(name, type, balance);

            accountService.addAccount(account);
            routeGraph.addAccount(name);

            accountFileManager.saveAccounts(accountService.getAccounts());

            System.out.println("Hesap başarıyla oluşturuldu!");

        } catch (IllegalArgumentException e) {
            System.out.println("Hata: " + e.getMessage());
        }
    }

    public static void showAccounts() {

        ArrayList<FinancialAccount> accounts =
                accountService.getAccounts();

        if (accounts.isEmpty()) {
            System.out.println("Henüz hesap oluşturulmamış.");
            return;
        }

        System.out.println("\n===== HESAPLARIM =====");

        for (FinancialAccount account : accounts) {

            System.out.println("--------------------");
            System.out.println("Hesap Adı: " + account.getAccountName());
            System.out.println("Hesap Türü: " + account.getAccountType());
            System.out.println("Bakiye: " + account.getBalance() + " TL");
        }
    }

    public static void addAccountConnection() {

        System.out.println("\n===== HESAPLAR ARASI BAĞLANTI =====");

        if (accountService.getAccounts().isEmpty()) {
            System.out.println("Önce hesap oluşturmalısınız!");
            return;
        }

        showAccounts();

        System.out.print("\nKaynak hesap adı: ");
        String source = scanner.nextLine();

        System.out.print("Hedef hesap adı: ");
        String destination = scanner.nextLine();

        FinancialAccount sourceAccount = accountService.findAccount(source);
        FinancialAccount destinationAccount = accountService.findAccount(destination);

        if (sourceAccount == null || destinationAccount == null) {
            System.out.println("Hesap bulunamadı!");
            return;
        }

        double fee = routeGraph.calculateTransferFee(
                sourceAccount.getAccountType(),
                destinationAccount.getAccountType()
        );

        try {

            routeGraph.addConnection(
                    sourceAccount.getAccountName(),
                    destinationAccount.getAccountName(),
                    fee
            );

            try {
    routeFileManager.saveConnections(routeGraph);
    System.out.println("Bağlantılar başarıyla kaydedildi.");
} catch (IOException e) {
    System.out.println("Bağlantılar kaydedilirken hata oluştu: " + e.getMessage());
}

            System.out.println("Bağlantı başarıyla oluşturuldu!");
            System.out.println("Otomatik belirlenen transfer ücreti: " + fee + " TL");

        } catch (IllegalArgumentException e) {
            System.out.println("Hata: " + e.getMessage());
        }
    }

    public static void findCheapestRoute() {

        System.out.println("\n===== EN UYGUN TRANSFER YOLU =====");

        if (accountService.getAccounts().size() < 2) {
            System.out.println("En az iki hesap oluşturmalısınız!");
            return;
        }

        showAccounts();

        System.out.print("\nBaşlangıç hesap adı: ");
        String start = scanner.nextLine();

        System.out.print("Hedef hesap adı: ");
        String destination = scanner.nextLine();

        FinancialAccount startAccount = accountService.findAccount(start);
        FinancialAccount destinationAccount = accountService.findAccount(destination);

        if (startAccount == null || destinationAccount == null) {
            System.out.println("Hesap bulunamadı!");
            return;
        }

        FinancialRouteGraph.RouteResult result =
                routeGraph.findCheapestRoute(
                        startAccount.getAccountName(),
                        destinationAccount.getAccountName()
                );

        if (result == null) {
            System.out.println("Bu hesaplar arasında bir yol bulunamadı!");
            return;
        }

        System.out.println("\nEn düşük maliyetli yol:");

        ArrayList<String> path = result.getPath();

        for (int i = 0; i < path.size(); i++) {

            System.out.print(path.get(i));

            if (i < path.size() - 1) {
                System.out.print(" -> ");
            }
        }

        System.out.println("\nToplam transfer ücreti: "
                + result.getTotalCost() + " TL");
    }

    public static void transferBetweenAccounts() {

        System.out.println("\n===== PARA TRANSFERİ =====");

        if (accountService.getAccounts().size() < 2) {
            System.out.println("En az iki hesap oluşturmalısınız!");
            return;
        }

        showAccounts();

        System.out.print("\nGönderici hesap adı: ");
        String sourceName = scanner.nextLine();

        System.out.print("Alıcı hesap adı: ");
        String destinationName = scanner.nextLine();

        FinancialAccount sourceAccount =
                accountService.findAccount(sourceName);

        FinancialAccount destinationAccount =
                accountService.findAccount(destinationName);

        if (sourceAccount == null || destinationAccount == null) {
            System.out.println("Hesap bulunamadı!");
            return;
        }

        if (sourceAccount == destinationAccount) {
            System.out.println("Aynı hesaba transfer yapılamaz!");
            return;
        }

        FinancialRouteGraph.RouteResult result =
                routeGraph.findCheapestRoute(
                        sourceAccount.getAccountName(),
                        destinationAccount.getAccountName()
                );

        if (result == null) {
            System.out.println("Bu hesaplar arasında transfer yolu bulunamadı!");
            return;
        }

        double amount = readPositiveDouble("Transfer edilecek tutar: ");

        try {

            accountService.transferMoney(
                    sourceAccount,
                    destinationAccount,
                    amount,
                    result.getTotalCost()
            );

            accountFileManager.saveAccounts(accountService.getAccounts());

            System.out.println("\n===== TRANSFER BAŞARILI =====");

            System.out.println("Transfer rotası: " + result.getPath());
            System.out.println("Transfer tutarı: " + amount + " TL");
            System.out.println("Transfer ücreti: " + result.getTotalCost() + " TL");

            System.out.println("Toplam kesinti: "
                    + (amount + result.getTotalCost()) + " TL");

            System.out.println("Gönderici yeni bakiye: "
                    + sourceAccount.getBalance() + " TL");

            System.out.println("Alıcı yeni bakiye: "
                    + destinationAccount.getBalance() + " TL");

        } catch (IllegalArgumentException e) {

            System.out.println("Transfer gerçekleştirilemedi: "
                    + e.getMessage());
        }
    }

    public static int readInt(String message) {

        while (true) {

            System.out.print(message);

            try {
                return Integer.parseInt(scanner.nextLine().trim());

            } catch (NumberFormatException e) {
                System.out.println("Hatalı giriş! Lütfen tam sayı giriniz.");
            }
        }
    }

    public static int readIntInRange(String message, int min, int max) {

        while (true) {

            int value = readInt(message);

            if (value >= min && value <= max) {
                return value;
            }

            System.out.println(
                    "Geçersiz seçim! Lütfen " + min + " ile " + max +
                            " arasında bir değer giriniz."
            );
        }
    }

    public static double readDouble(String message) {

        while (true) {

            System.out.print(message);

            try {

                String input = scanner.nextLine().trim().replace(",", ".");

                double value = Double.parseDouble(input);

                if (Double.isNaN(value) || Double.isInfinite(value)) {
                    System.out.println("Lütfen geçerli bir sayı giriniz.");
                    continue;
                }

                return value;

            } catch (NumberFormatException e) {

                System.out.println(
                        "Hatalı giriş! Lütfen sayısal bir değer giriniz."
                );
            }
        }
    }

    public static double readPositiveDouble(String message) {

        while (true) {

            double value = readDouble(message);

            if (value > 0) {
                return value;
            }

            System.out.println("Değer sıfırdan büyük olmalıdır!");
        }
    }

    public static double readNonNegativeDouble(String message) {

        while (true) {

            double value = readDouble(message);

            if (value >= 0) {
                return value;
            }

            System.out.println("Değer negatif olamaz!");
        }
    }

    public static void waitForEnter() {

        System.out.println("\nDevam etmek için ENTER tuşuna basın...");
        scanner.nextLine();
    }
}