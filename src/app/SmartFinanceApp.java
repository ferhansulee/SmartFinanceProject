package app;

import algorithms.FinancialRouteGraph;
import algorithms.MergeSort;
import model.Notification;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.StringConverter;
import javafx.scene.chart.PieChart;
import model.Transaction;
import model.Budget;
import model.TransactionType;
import model.Category;
import model.FinancialAccount;
import model.AccountType;

import service.FinanceService;
import service.AccountService;
import javafx.scene.image.Image;
import persistence.TransactionFileManager;
import persistence.BudgetFileManager;
import persistence.AccountFileManager;
import persistence.RouteFileManager;
import algorithms.MergeSort;
import algorithms.QuickSort;
import algorithms.BinarySearch; 

import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Optional;
import java.text.NumberFormat;
import java.util.Locale;
import java.time.YearMonth;

public class SmartFinanceApp extends Application {

    private BorderPane mainLayout;
    private VBox contentArea;

    private FinanceService financeService;
    private AccountService accountService;

    private FinancialRouteGraph routeGraph;
    private boolean sortByDate = false;
    private boolean sortByAmount = false;
    private TransactionFileManager transactionFileManager;
    private BudgetFileManager budgetFileManager;
    private AccountFileManager accountFileManager;
    private RouteFileManager routeFileManager;
    private Label notificationBadge;

    private NumberFormat moneyFormat =
            NumberFormat.getNumberInstance(Locale.forLanguageTag("tr-TR"));

    @Override
    public void start(Stage stage) {

        moneyFormat.setMinimumFractionDigits(2);
        moneyFormat.setMaximumFractionDigits(2);

        financeService = new FinanceService();
        accountService = new AccountService();
        routeGraph = new FinancialRouteGraph();

        transactionFileManager = new TransactionFileManager();
        budgetFileManager = new BudgetFileManager();
        accountFileManager = new AccountFileManager();
        routeFileManager = new RouteFileManager();

        loadData();

        mainLayout = new BorderPane();
        mainLayout.setStyle("-fx-background-color: #F4F6FA;");

        mainLayout.setLeft(createSidebar());

        contentArea = new VBox(25);
        contentArea.setPadding(new Insets(35));

        ScrollPane mainScrollPane = new ScrollPane(contentArea);

mainScrollPane.setFitToWidth(true);
mainScrollPane.setFitToHeight(false);

mainScrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
mainScrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);

mainScrollPane.setStyle(
        "-fx-background: #F1F5F9;" +
        "-fx-background-color: #F1F5F9;"
);

mainLayout.setCenter(mainScrollPane);

        showDashboard();

        Scene scene = new Scene(mainLayout, 1200, 750);

       stage.setTitle("Smart Finance");
stage.setMinWidth(1000);
stage.setMinHeight(650);
stage.setScene(scene);

Image icon = new Image(
        getClass().getResourceAsStream("/smartfinance-logo.png")
);

stage.getIcons().add(icon);

stage.show();
    }

    // VERİLERİ YÜKLEME

    private void loadData() {

        ArrayList<Transaction> transactions =
                transactionFileManager.loadTransactions();

        for (Transaction transaction : transactions) {
            financeService.addTransaction(transaction);
        }

        ArrayList<Budget> budgets =
                budgetFileManager.loadBudgets();

        for (Budget budget : budgets) {
            financeService.addBudget(budget);
        }

        ArrayList<FinancialAccount> accounts =
                accountFileManager.loadAccounts();

        for (FinancialAccount account : accounts) {

            accountService.addAccount(account);

            routeGraph.addAccount(account.getAccountName());
        }

        try {

            routeFileManager.loadConnections(routeGraph);

        } catch (IOException ex) {

            System.out.println("Bağlantılar yüklenemedi: " + ex.getMessage());
        }

        System.out.println("Yuklenen islem sayisi: "
                + financeService.getTransactions().size());

        System.out.println("Yuklenen hesap sayisi: "
                + accountService.getAccounts().size());

        System.out.println("Yuklenen baglanti sayisi: "
                + routeGraph.getConnections().size());
    }

    private String formatMoney(double amount) {
        return moneyFormat.format(amount) + " ₺";
    }

    private void saveTransactionsAndAccounts() {

        transactionFileManager.saveTransactions(
                financeService.getTransactions()
        );

        accountFileManager.saveAccounts(
                accountService.getAccounts()
        );
    }

    private void saveConnections() {

        try {

            routeFileManager.saveConnections(routeGraph);

        } catch (IOException ex) {

            showError("Bağlantılar kaydedilemedi: " + ex.getMessage());
        }
    }

    // SOL MENÜ

    private VBox createSidebar() {

    VBox sidebar = new VBox(15);

    sidebar.setPadding(new Insets(30, 20, 30, 20));
    sidebar.setPrefWidth(230);
    sidebar.setStyle("-fx-background-color: #172554;");

    Label logo = new Label("SMART FINANCE");

    logo.setStyle(
            "-fx-font-size: 20px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: white;"
    );

    Label menuTitle = new Label("ANA MENÜ");

    menuTitle.setStyle(
            "-fx-text-fill: #94A3B8;" +
            "-fx-font-size: 11px;"
    );

    Button dashboardButton = createMenuButton("Dashboard");
    Button transactionsButton = createMenuButton("İşlemler");
    Button budgetsButton = createMenuButton("Bütçeler");
    Button accountsButton = createMenuButton("Hesaplar");
    Button transfersButton = createMenuButton("Transferler");
    Button reportsButton = createMenuButton("Raporlar");
    Button notificationsButton = createMenuButton("Bildirimler");

    notificationBadge = new Label();

    notificationBadge.setStyle(
            "-fx-background-color: #EF4444;" +
            "-fx-text-fill: white;" +
            "-fx-font-size: 11px;" +
            "-fx-font-weight: bold;" +
            "-fx-background-radius: 20;" +
            "-fx-padding: 3 8;"
    );

    HBox notificationRow = new HBox(8);
    notificationRow.setAlignment(Pos.CENTER_LEFT);

    notificationsButton.setMaxWidth(Double.MAX_VALUE);
    HBox.setHgrow(notificationsButton, Priority.ALWAYS);

    notificationRow.getChildren().addAll(
            notificationsButton,
            notificationBadge
    );

    updateNotificationBadge();

    dashboardButton.setOnAction(e -> {
        updateNotificationBadge();
        showDashboard();
    });

    transactionsButton.setOnAction(e -> {
        updateNotificationBadge();
        showTransactions();
    });

    budgetsButton.setOnAction(e -> {
        updateNotificationBadge();
        showBudgets();
    });

    accountsButton.setOnAction(e -> {
        updateNotificationBadge();
        showAccounts();
    });

    transfersButton.setOnAction(e -> {
        updateNotificationBadge();
        showTransfers();
    });

    reportsButton.setOnAction(e -> {
        updateNotificationBadge();
        showReports();
    });

    notificationsButton.setOnAction(e -> {
        updateNotificationBadge();
        showNotifications();
    });

    Region spacer = new Region();
    VBox.setVgrow(spacer, Priority.ALWAYS);

    Label version = new Label("Smart Finance v1.0");

    version.setStyle(
            "-fx-text-fill: #94A3B8;" +
            "-fx-font-size: 11px;"
    );

    sidebar.getChildren().addAll(
            logo,
            new Region(),
            menuTitle,
            dashboardButton,
            transactionsButton,
            budgetsButton,
            accountsButton,
            transfersButton,
            reportsButton,
            notificationRow,
            spacer,
            version
    );

    return sidebar;
}

private void updateNotificationBadge() {

    int unreadCount = financeService.getUnreadNotificationCount();

    if (notificationBadge == null) {
        return;
    }

    if (unreadCount > 0) {
        notificationBadge.setText(String.valueOf(unreadCount));
        notificationBadge.setVisible(true);
        notificationBadge.setManaged(true);
    } else {
        notificationBadge.setVisible(false);
        notificationBadge.setManaged(false);
    }
}

    private Button createMenuButton(String text) {

        Button button = new Button(text);

        button.setMaxWidth(Double.MAX_VALUE);
        button.setAlignment(Pos.CENTER_LEFT);
        button.setPadding(new Insets(12));

        button.setStyle(
                "-fx-background-color: transparent;" +
                "-fx-text-fill: #E2E8F0;" +
                "-fx-font-size: 14px;" +
                "-fx-cursor: hand;"
        );

        button.setOnMouseEntered(e ->
                button.setStyle(
                        "-fx-background-color: #334155;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 14px;" +
                        "-fx-cursor: hand;"
                )
        );

        button.setOnMouseExited(e ->
                button.setStyle(
                        "-fx-background-color: transparent;" +
                        "-fx-text-fill: #E2E8F0;" +
                        "-fx-font-size: 14px;" +
                        "-fx-cursor: hand;"
                )
        );

        return button;
    }

    // DASHBOARD

   private void showDashboard() {

    contentArea.getChildren().clear();

    contentArea.setPadding(new Insets(25));
    contentArea.setSpacing(22);

    contentArea.setStyle(
            "-fx-background-color: #F1F5F9;"
    );

    Label title = new Label("Genel Bakış");

    title.setStyle(
            "-fx-font-size: 27px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #172554;"
    );

    Label subtitle = new Label(
            "Finansal durumunu buradan takip edebilirsin."
    );

    subtitle.setStyle(
            "-fx-text-fill: #64748B;" +
            "-fx-font-size: 14px;"
    );

    VBox heading = new VBox(
            8,
            title,
            subtitle
    );

    double balance = financeService.calculateBalance();
    double income = financeService.calculateIncome();
    double expense = financeService.calculateExpense();
    double remainingBudget = calculateRemainingBudget();

    GridPane cards = new GridPane();

    cards.setHgap(18);
    cards.setVgap(18);

    VBox balanceCard = createCard(
            "TOPLAM BAKİYE",
            formatMoney(balance),
            "#2563EB"
    );

    VBox incomeCard = createCard(
            "TOPLAM GELİR",
            formatMoney(income),
            "#16A34A"
    );

    VBox expenseCard = createCard(
            "TOPLAM GİDER",
            formatMoney(expense),
            "#DC2626"
    );

    VBox budgetCard = createCard(
            "KALAN BÜTÇE",
            formatMoney(remainingBudget),
            "#9333EA"
    );

    cards.add(balanceCard, 0, 0);
    cards.add(incomeCard, 1, 0);
    cards.add(expenseCard, 0, 1);
    cards.add(budgetCard, 1, 1);

    ColumnConstraints column1 = new ColumnConstraints();
    ColumnConstraints column2 = new ColumnConstraints();

    column1.setPercentWidth(50);
    column2.setPercentWidth(50);

    cards.getColumnConstraints().addAll(
            column1,
            column2
    );

    Label recentTitle = new Label("Son İşlemler");

    recentTitle.setStyle(
            "-fx-font-size: 19px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #172554;"
    );

    VBox recentBox = new VBox(12);

    recentBox.setPadding(new Insets(20));

    recentBox.setStyle(
            "-fx-background-color: white;" +
            "-fx-background-radius: 12;"
    );

    ArrayList<Transaction> transactions =
            financeService.getTransactions();

    transactions.sort(
            Comparator.comparingInt(Transaction::getId).reversed()
    );

    if (transactions.isEmpty()) {

        Label emptyMessage = new Label(
                "Henüz gösterilecek bir işlem bulunmuyor."
        );

        emptyMessage.setStyle(
                "-fx-text-fill: #64748B;"
        );

        recentBox.getChildren().add(emptyMessage);

    } else {

        int count = Math.min(5, transactions.size());

        for (int i = 0; i < count; i++) {

            Transaction transaction = transactions.get(i);

            Label description = new Label(
                    transaction.getDescription()
            );

            description.setStyle(
                    "-fx-font-size: 14px;" +
                    "-fx-text-fill: #172554;" +
                    "-fx-font-weight: bold;"
            );

            String accountText = transaction.getAccountName() == null
                    ? "Eski işlem"
                    : transaction.getAccountName();

            Label category = new Label(
                    transaction.getCategory()
                    + " • "
                    + transaction.getDate()
                    + " • "
                    + accountText
            );

            category.setStyle(
                    "-fx-font-size: 12px;" +
                    "-fx-text-fill: #64748B;"
            );

            String color;
            String sign;

            if (transaction.getType() == TransactionType.GELIR) {

                color = "#16A34A";
                sign = "+ ";

            } else {

                color = "#DC2626";
                sign = "- ";
            }

            Label amount = new Label(
                    sign + formatMoney(transaction.getAmount())
            );

            amount.setStyle(
                    "-fx-font-size: 14px;" +
                    "-fx-font-weight: bold;" +
                    "-fx-text-fill: " + color + ";"
            );

            VBox transactionInfo = new VBox(
                    5,
                    description,
                    category
            );

            Region spacer = new Region();

            HBox.setHgrow(
                    spacer,
                    Priority.ALWAYS
            );

            HBox row = new HBox(
                    10,
                    transactionInfo,
                    spacer,
                    amount
            );

            row.setAlignment(Pos.CENTER_LEFT);

            recentBox.getChildren().add(row);
        }
    }

    VBox recentSection = new VBox(
            15,
            recentTitle,
            recentBox
    );

    contentArea.getChildren().addAll(
            heading,
            cards,
            recentSection
    );

    VBox.setVgrow(
            recentSection,
            Priority.ALWAYS
    );
}

private double calculateRemainingBudget() {

    double remaining = 0;

    YearMonth currentMonth = YearMonth.now();

    for (Budget budget : financeService.getBudgets()) {

        if (budget.getPeriod().equals(currentMonth)) {

            double spent = financeService.calculateCategoryExpense(
                    budget.getCategory(),
                    currentMonth
            );

            remaining += budget.getLimit() - spent;
        }
    }

    return remaining;
}

    private VBox createCard(
            String title,
            String amount,
            String color) {

        Label titleLabel = new Label(title);

        titleLabel.setStyle(
                "-fx-text-fill: #64748B;" +
                "-fx-font-size: 12px;" +
                "-fx-font-weight: bold;"
        );

        Label amountLabel = new Label(amount);

        amountLabel.setStyle(
                "-fx-text-fill: " + color + ";" +
                "-fx-font-size: 25px;" +
                "-fx-font-weight: bold;"
        );

        VBox card = new VBox(
                18,
                titleLabel,
                amountLabel
        );

        card.setPadding(new Insets(22));
        card.setPrefHeight(125);
        card.setMaxWidth(Double.MAX_VALUE);

        card.setStyle(
                "-fx-background-color: white;" +
                "-fx-background-radius: 12;"
        );

        return card;
    }

    // İŞLEMLER SAYFASI

    private void showTransactions() {

    contentArea.getChildren().clear();

    contentArea.setPadding(new Insets(25));
    contentArea.setSpacing(22);

    Label title = new Label("İşlemler");

    title.setStyle(
            "-fx-font-size: 27px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #172554;"
    );

    Label subtitle = new Label(
            "Gelir ve gider işlemlerini buradan yönetebilirsin."
    );

    subtitle.setStyle(
            "-fx-text-fill: #64748B;" +
            "-fx-font-size: 14px;"
    );

    Button incomeButton = new Button("+ Gelir Ekle");
    Button expenseButton = new Button("+ Gider Ekle");
    Button undoButton = new Button("↶ Geri Al");
    Button sortDateButton = new Button(
        sortByDate ? "ID'ye Göre Sırala" : "Tarihe Göre Sırala");
        Button sortAmountButton = new Button("Tutara Göre Sırala");


    incomeButton.setStyle(
            "-fx-background-color: #16A34A;" +
            "-fx-text-fill: white;" +
            "-fx-font-size: 14px;" +
            "-fx-padding: 12 20;" +
            "-fx-background-radius: 8;" +
            "-fx-cursor: hand;"
    );

    sortAmountButton.setStyle(
        "-fx-background-color: #FEF3C7;" +
        "-fx-text-fill: #B45309;" +
        "-fx-font-size: 14px;" +
        "-fx-padding: 12 20;" +
        "-fx-background-radius: 8;" +
        "-fx-cursor: hand;"
);

    sortDateButton.setStyle(
        "-fx-background-color: #EDE9FE;" +
        "-fx-text-fill: #6D28D9;" +
        "-fx-font-size: 14px;" +
        "-fx-padding: 12 20;" +
        "-fx-background-radius: 8;" +
        "-fx-cursor: hand;"
);

    expenseButton.setStyle(
            "-fx-background-color: #DC2626;" +
            "-fx-text-fill: white;" +
            "-fx-font-size: 14px;" +
            "-fx-padding: 12 20;" +
            "-fx-background-radius: 8;" +
            "-fx-cursor: hand;"
    );

    undoButton.setStyle(
            "-fx-background-color: #DBEAFE;" +
            "-fx-text-fill: #1D4ED8;" +
            "-fx-font-size: 14px;" +
            "-fx-padding: 12 20;" +
            "-fx-background-radius: 8;" +
            "-fx-cursor: hand;"
    );

    incomeButton.setOnAction(e ->
            showTransactionDialog(TransactionType.GELIR)
    );

    expenseButton.setOnAction(e ->
            showTransactionDialog(TransactionType.GIDER)
    );

    undoButton.setOnAction(e ->
            undoLastTransaction()
    );

   sortDateButton.setOnAction(e -> {
    sortByDate = !sortByDate;
    sortByAmount = false;
    showTransactions();
});

sortAmountButton.setOnAction(e -> {
    sortByAmount = !sortByAmount;
    sortByDate = false;
    showTransactions();
});


    HBox buttons = new HBox(
        12,
        incomeButton,
        expenseButton,
        undoButton,
        sortDateButton,
        sortAmountButton
);

TextField searchField = new TextField();
searchField.setPromptText("İşlem ID'si gir...");
searchField.setPrefWidth(220);

Button searchButton = new Button("Ara");

searchButton.setStyle(
        "-fx-background-color: #2563EB;" +
        "-fx-text-fill: white;" +
        "-fx-font-size: 14px;" +
        "-fx-padding: 10 20;" +
        "-fx-background-radius: 8;" +
        "-fx-cursor: hand;"
);

HBox searchBox = new HBox(10, searchField, searchButton);
searchBox.setAlignment(Pos.CENTER_LEFT);
searchButton.setOnAction(e -> {

    try {

        int id = Integer.parseInt(searchField.getText().trim());

        ArrayList<Transaction> sortedTransactions =
                new ArrayList<>(financeService.getTransactions());

        sortedTransactions.sort(
                Comparator.comparingInt(Transaction::getId)
        );

        Transaction result =
                BinarySearch.searchById(sortedTransactions, id);

        if (result != null) {

            Alert alert = new Alert(Alert.AlertType.INFORMATION);

            alert.setTitle("İşlem Bulundu");
            alert.setHeaderText("Arama sonucu");

            alert.setContentText(
                    "İşlem ID: " + result.getId()
                    + "\nAçıklama: " + result.getDescription()
                    + "\nTutar: " + formatMoney(result.getAmount())
                    + "\nKategori: " + result.getCategory()
                    + "\nTarih: " + result.getDate()
                    + "\nTür: " + result.getType()
            );

            alert.showAndWait();

        } else {

            showError("Bu ID numarasına ait işlem bulunamadı.");
        }

    } catch (NumberFormatException ex) {

        showError("Lütfen geçerli bir işlem ID'si gir.");
    }
});

    buttons.setAlignment(Pos.CENTER_LEFT);

    Label listTitle = new Label("Tüm İşlemler");

    listTitle.setStyle(
            "-fx-font-size: 19px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #172554;"
    );

    VBox transactionList = new VBox(12);

    transactionList.setPadding(new Insets(20));

    transactionList.setStyle(
            "-fx-background-color: white;" +
            "-fx-background-radius: 12;"
    );

    ArrayList<Transaction> transactions =
            financeService.getTransactions();

            if (sortByDate) {

    MergeSort.sortByDate(transactions);

} else if (sortByAmount) {

    QuickSort.sortByAmount(transactions);

} else {

    transactions.sort(
            Comparator.comparingInt(Transaction::getId).reversed()
    );
}



    if (transactions.isEmpty()) {

        Label emptyMessage = new Label(
                "Henüz kayıtlı bir işlem bulunmuyor."
        );

        emptyMessage.setStyle(
                "-fx-text-fill: #64748B;"
        );

        transactionList.getChildren().add(emptyMessage);

    } else {

        for (Transaction transaction : transactions) {

            Label description = new Label(
        "#" + transaction.getId() + " • "
        + transaction.getDescription()
);

            description.setStyle(
                    "-fx-font-size: 14px;" +
                    "-fx-font-weight: bold;" +
                    "-fx-text-fill: #172554;"
            );

            String accountText = transaction.getAccountName() == null
                    ? "Hesap bağlantısı yok"
                    : "Hesap: " + transaction.getAccountName();

            Label details = new Label(
                    transaction.getCategory()
                    + " • "
                    + transaction.getDate()
                    + " • "
                    + accountText
            );

            details.setStyle(
                    "-fx-font-size: 12px;" +
                    "-fx-text-fill: #64748B;"
            );

            String color;
            String sign;

            if (transaction.getType() == TransactionType.GELIR) {

                color = "#16A34A";
                sign = "+ ";

            } else {

                color = "#DC2626";
                sign = "- ";
            }

            Label amount = new Label(
                    sign + formatMoney(transaction.getAmount())
            );

            amount.setStyle(
                    "-fx-font-size: 14px;" +
                    "-fx-font-weight: bold;" +
                    "-fx-text-fill: " + color + ";"
            );

            Button editButton = new Button("Düzenle");
            Button deleteButton = new Button("Sil");

            editButton.setStyle(
                    "-fx-background-color: #DBEAFE;" +
                    "-fx-text-fill: #2563EB;" +
                    "-fx-background-radius: 6;" +
                    "-fx-cursor: hand;"
            );

            deleteButton.setStyle(
                    "-fx-background-color: #FEE2E2;" +
                    "-fx-text-fill: #DC2626;" +
                    "-fx-background-radius: 6;" +
                    "-fx-cursor: hand;"
            );

            editButton.setOnAction(e ->
                    showEditTransactionDialog(transaction)
            );

            deleteButton.setOnAction(e ->
                    deleteTransaction(transaction)
            );

            VBox info = new VBox(
                    5,
                    description,
                    details
            );

            Region spacer = new Region();

            HBox.setHgrow(
                    spacer,
                    Priority.ALWAYS
            );

            HBox row = new HBox(
                    15,
                    info,
                    spacer,
                    amount,
                    editButton,
                    deleteButton
            );

            row.setAlignment(Pos.CENTER_LEFT);

            transactionList.getChildren().add(row);
        }
    }

    ScrollPane scrollPane = new ScrollPane(transactionList);

    scrollPane.setFitToWidth(true);
    scrollPane.setStyle(
            "-fx-background: transparent;"
    );

    VBox.setVgrow(
            scrollPane,
            Priority.ALWAYS
    );

    contentArea.getChildren().addAll(
        title,
        subtitle,
        buttons,
        searchBox,
        listTitle,
        scrollPane
);
}
    // HESAP TÜRÜNE GÖRE HESAP LİSTESİ

    private void updateAccountChoices(
            ComboBox<AccountType> typeBox,
            ComboBox<FinancialAccount> accountBox) {

        accountBox.getItems().clear();

        AccountType selectedType = typeBox.getValue();

        if (selectedType == null) {
            return;
        }

        for (FinancialAccount account : accountService.getAccounts()) {

            if (account.getAccountType() == selectedType) {
                accountBox.getItems().add(account);
            }
        }

        accountBox.setValue(null);
    }

    private void configureAccountBox(
            ComboBox<FinancialAccount> accountBox) {

        accountBox.setConverter(new StringConverter<FinancialAccount>() {

            @Override
            public String toString(FinancialAccount account) {

                if (account == null) {
                    return "";
                }

                return account.getAccountName()
                        + " - "
                        + formatMoney(account.getBalance());
            }

            @Override
            public FinancialAccount fromString(String string) {
                return null;
            }
        });

        accountBox.setPromptText("Hesap seç");
    }

    // GELİR VE GİDER EKLEME

    private void showTransactionDialog(TransactionType type) {

    Dialog<ButtonType> dialog = new Dialog<>();

    if (type == TransactionType.GELIR) {
        dialog.setTitle("Gelir Ekle");
    } else {
        dialog.setTitle("Gider Ekle");
    }

    dialog.setHeaderText("İşlem bilgilerini gir.");

    ButtonType saveButton = new ButtonType(
            "Kaydet",
            javafx.scene.control.ButtonBar.ButtonData.OK_DONE
    );

    dialog.getDialogPane().getButtonTypes().addAll(
            saveButton,
            ButtonType.CANCEL
    );

    TextField descriptionField = new TextField();
    descriptionField.setPromptText("İşlem açıklaması");

    TextField amountField = new TextField();
    amountField.setPromptText("Tutar");

    ComboBox<Category> categoryBox = new ComboBox<>();
    categoryBox.getItems().addAll(Category.values());
    categoryBox.setPromptText("Kategori seç");

    ComboBox<AccountType> typeBox = new ComboBox<>();
    typeBox.getItems().addAll(AccountType.values());
    typeBox.setPromptText("Hesap türü seç");

    ComboBox<FinancialAccount> accountBox = new ComboBox<>();
    configureAccountBox(accountBox);

    typeBox.setOnAction(e ->
            updateAccountChoices(typeBox, accountBox)
    );

    GridPane form = new GridPane();

    form.setHgap(12);
    form.setVgap(15);
    form.setPadding(new Insets(20));

    form.add(new Label("Açıklama:"), 0, 0);
    form.add(descriptionField, 1, 0);

    form.add(new Label("Tutar:"), 0, 1);
    form.add(amountField, 1, 1);

    form.add(new Label("Kategori:"), 0, 2);
    form.add(categoryBox, 1, 2);

    form.add(new Label("Hesap türü:"), 0, 3);
    form.add(typeBox, 1, 3);

    form.add(new Label("Hesap:"), 0, 4);
    form.add(accountBox, 1, 4);

    dialog.getDialogPane().setContent(form);

    Optional<ButtonType> result = dialog.showAndWait();

    if (result.isPresent() && result.get() == saveButton) {

        try {

            String description = descriptionField.getText().trim();

            String amountText = amountField.getText()
                    .trim()
                    .replace(",", ".");

            if (description.isEmpty()
                    || amountText.isEmpty()
                    || categoryBox.getValue() == null
                    || typeBox.getValue() == null
                    || accountBox.getValue() == null) {

                showError("Lütfen bütün alanları doldur.");
                return;
            }

            double amount = Double.parseDouble(amountText);

            if (amount <= 0) {
                showError("Tutar sıfırdan büyük olmalıdır.");
                return;
            }

            FinancialAccount selectedAccount = accountBox.getValue();

            double newBalance;

            if (type == TransactionType.GELIR) {

                newBalance = selectedAccount.getBalance() + amount;

            } else {

                newBalance = selectedAccount.getBalance() - amount;

                if (newBalance < 0) {
                    showError(
                            "Seçilen hesapta yeterli bakiye bulunmuyor."
                    );
                    return;
                }
            }

           Transaction transaction = financeService.createTransaction(
        description,
        amount,
        categoryBox.getValue(),
        type,
        selectedAccount.getAccountName()
);
System.out.println("Eklenen işlem ID: " + transaction.getId());

financeService.recordAddedTransaction(transaction);

            selectedAccount.setBalance(newBalance);

            saveTransactionsAndAccounts();

            updateNotificationBadge();

            showTransactions();

        } catch (NumberFormatException ex) {

            showError("Lütfen geçerli bir tutar gir.");

        } catch (IllegalArgumentException ex) {

            showError(ex.getMessage());
        }
    }
}

    // İŞLEM DÜZENLEME

    private void showEditTransactionDialog(Transaction transaction) {

        Dialog<ButtonType> dialog = new Dialog<>();

        dialog.setTitle("İşlem Güncelle");
        dialog.setHeaderText("İşlem bilgilerini düzenle.");

        ButtonType updateButton = new ButtonType(
                "Güncelle",
                javafx.scene.control.ButtonBar.ButtonData.OK_DONE
        );

        dialog.getDialogPane().getButtonTypes().addAll(
                updateButton,
                ButtonType.CANCEL
        );

        TextField descriptionField = new TextField(
                transaction.getDescription()
        );

        TextField amountField = new TextField(
                String.valueOf(transaction.getAmount())
        );

        ComboBox<Category> categoryBox = new ComboBox<>();

        categoryBox.getItems().addAll(Category.values());
        categoryBox.setValue(transaction.getCategory());

        ComboBox<AccountType> typeBox = new ComboBox<>();

        typeBox.getItems().addAll(AccountType.values());
        typeBox.setPromptText("Hesap türü seç");

        ComboBox<FinancialAccount> accountBox = new ComboBox<>();

        configureAccountBox(accountBox);

        typeBox.setOnAction(e ->
                updateAccountChoices(typeBox, accountBox)
        );

        if (transaction.getAccountName() != null) {

            FinancialAccount oldAccount =
                    accountService.findAccount(transaction.getAccountName());

            if (oldAccount != null) {

                typeBox.setValue(oldAccount.getAccountType());

                updateAccountChoices(typeBox, accountBox);

                accountBox.setValue(oldAccount);
            }
        }

        GridPane form = new GridPane();

        form.setHgap(12);
        form.setVgap(15);
        form.setPadding(new Insets(20));

        form.add(new Label("Açıklama:"), 0, 0);
        form.add(descriptionField, 1, 0);

        form.add(new Label("Tutar:"), 0, 1);
        form.add(amountField, 1, 1);

        form.add(new Label("Kategori:"), 0, 2);
        form.add(categoryBox, 1, 2);

        form.add(new Label("Hesap türü:"), 0, 3);
        form.add(typeBox, 1, 3);

        form.add(new Label("Hesap:"), 0, 4);
        form.add(accountBox, 1, 4);

        dialog.getDialogPane().setContent(form);

        Optional<ButtonType> result = dialog.showAndWait();

        if (result.isPresent() && result.get() == updateButton) {

            try {

                String description =
                        descriptionField.getText().trim();

                String amountText =
                        amountField.getText().trim().replace(",", ".");

                if (description.isEmpty()
                        || amountText.isEmpty()
                        || categoryBox.getValue() == null
                        || typeBox.getValue() == null
                        || accountBox.getValue() == null) {

                    showError("Lütfen bütün alanları doldur.");
                    return;
                }

                double amount = Double.parseDouble(amountText);

                if (amount <= 0) {
                    showError("Tutar sıfırdan büyük olmalıdır.");
                    return;
                }

                FinancialAccount oldAccount = null;

                if (transaction.getAccountName() != null) {

                    oldAccount = accountService.findAccount(
                            transaction.getAccountName()
                    );

                    if (oldAccount == null) {
                        showError(
                                "İşlemin bağlı olduğu eski hesap bulunamadı."
                        );
                        return;
                    }
                }

                FinancialAccount newAccount = accountBox.getValue();

                double oldAccountNewBalance = 0;
                double newAccountNewBalance;

                if (oldAccount != null) {

                    if (transaction.getType() == TransactionType.GELIR) {
                        oldAccountNewBalance =
                                oldAccount.getBalance() - transaction.getAmount();
                    } else {
                        oldAccountNewBalance =
                                oldAccount.getBalance() + transaction.getAmount();
                    }
                }

                if (oldAccount == newAccount) {

                    newAccountNewBalance = oldAccountNewBalance;

                } else {

                    newAccountNewBalance = newAccount.getBalance();
                }

                if (transaction.getType() == TransactionType.GELIR
                        && oldAccount == newAccount) {

                    newAccountNewBalance += amount;

                } else if (transaction.getType() == TransactionType.GIDER
                        && oldAccount == newAccount) {

                    newAccountNewBalance -= amount;

                } else {

                    if (transaction.getType() == TransactionType.GELIR) {
                        newAccountNewBalance += amount;
                    } else {
                        newAccountNewBalance -= amount;
                    }
                }

                if (newAccountNewBalance < 0) {
                    showError(
                            "Seçilen hesapta bu gideri karşılayacak kadar bakiye yok."
                    );
                    return;
                }

                if (oldAccount != null
                        && oldAccount != newAccount
                        && oldAccountNewBalance < 0) {

                    showError(
                            "Eski hesabın bakiyesi negatif olamaz."
                    );
                    return;
                }

                Transaction updatedTransaction = new Transaction(
                        transaction.getId(),
                        description,
                        amount,
                        categoryBox.getValue(),
                        transaction.getType(),
                        transaction.getDate(),
                        newAccount.getAccountName()
                );

                financeService.updateTransaction(
                        transaction.getId(),
                        updatedTransaction
                );

                if (oldAccount != null && oldAccount != newAccount) {
                    oldAccount.setBalance(oldAccountNewBalance);
                }

                newAccount.setBalance(newAccountNewBalance);

                saveTransactionsAndAccounts();

                showTransactions();

            } catch (NumberFormatException ex) {

                showError("Lütfen geçerli bir tutar gir.");

            } catch (IllegalArgumentException ex) {

                showError(ex.getMessage());
            }
        }
    }

    // İŞLEM SİLME

    private void deleteTransaction(Transaction transaction) {

        Alert confirmation = new Alert(
                Alert.AlertType.CONFIRMATION
        );

        confirmation.setTitle("İşlem Sil");

        confirmation.setHeaderText(
                "Bu işlemi silmek istiyor musun?"
        );

        confirmation.setContentText(
                transaction.getDescription()
        );

        Optional<ButtonType> result = confirmation.showAndWait();

        if (result.isPresent() && result.get() == ButtonType.OK) {

            if (transaction.getAccountName() != null) {

                FinancialAccount account =
                        accountService.findAccount(
                                transaction.getAccountName()
                        );

                if (account == null) {
                    showError(
                            "İşlemin bağlı olduğu hesap bulunamadı."
                    );
                    return;
                }

                double newBalance;

                if (transaction.getType() == TransactionType.GELIR) {

                    newBalance =
                            account.getBalance() - transaction.getAmount();

                } else {

                    newBalance =
                            account.getBalance() + transaction.getAmount();
                }

                if (newBalance < 0) {
                    showError(
                            "İşlem silinemedi. Hesap bakiyesi negatif olamaz."
                    );
                    return;
                }

                account.setBalance(newBalance);
            }

            financeService.deleteTransaction(transaction.getId());

            saveTransactionsAndAccounts();

            showTransactions();
        }
    }

    // BÜTÇELER SAYFASI

    private void showBudgets() {

        contentArea.getChildren().clear();

        Label title = new Label("Bütçe Yönetimi");

        title.setStyle(
                "-fx-font-size: 27px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #172554;"
        );

        Label subtitle = new Label(
                "Bütçelerini belirle ve harcamalarını takip et."
        );

        subtitle.setStyle(
                "-fx-text-fill: #64748B;" +
                "-fx-font-size: 14px;"
        );

        Button addButton = new Button("+ Yeni Bütçe Ekle");

        addButton.setStyle(
                "-fx-background-color: #2563EB;" +
                "-fx-text-fill: white;" +
                "-fx-font-size: 14px;" +
                "-fx-padding: 12 20;" +
                "-fx-background-radius: 8;" +
                "-fx-cursor: hand;"
        );

        addButton.setOnAction(e -> showBudgetDialog(null));

        Label listTitle = new Label("Bütçelerim");

        listTitle.setStyle(
                "-fx-font-size: 19px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #172554;"
        );

        VBox budgetList = new VBox(15);
        budgetList.setPadding(new Insets(20));

        budgetList.setStyle(
                "-fx-background-color: white;" +
                "-fx-background-radius: 12;"
        );

        ArrayList<Budget> budgets = financeService.getBudgets();

        budgets.sort(
                Comparator.comparing(Budget::getPeriod).reversed()
        );

        if (budgets.isEmpty()) {

            Label emptyMessage = new Label(
                    "Henüz bir bütçe oluşturmadınız."
            );

            emptyMessage.setStyle(
                    "-fx-text-fill: #64748B;" +
                    "-fx-font-size: 14px;"
            );

            budgetList.getChildren().add(emptyMessage);

        } else {

            for (Budget budget : budgets) {

                double spent = financeService.calculateCategoryExpense(
                        budget.getCategory(),
                        budget.getPeriod()
                );

                double remaining = budget.getLimit() - spent;

                double percentage = 0;

                if (budget.getLimit() > 0) {
                    percentage = spent / budget.getLimit() * 100;
                }

                Label categoryLabel = new Label(
                        budget.getCategory().toString()
                );

                categoryLabel.setStyle(
                        "-fx-font-size: 17px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: #172554;"
                );

                Label periodLabel = new Label(
                        "Dönem: " + budget.getPeriod()
                );

                periodLabel.setStyle(
                        "-fx-font-size: 12px;" +
                        "-fx-text-fill: #64748B;"
                );

                Label limitLabel = new Label(
                        "Belirlenen bütçe: " + formatMoney(budget.getLimit())
                );

                Label spentLabel = new Label(
                        "Harcanan: " + formatMoney(spent)
                );

                Label remainingLabel = new Label(
                        "Kalan: " + formatMoney(remaining)
                );

                remainingLabel.setStyle(
                        "-fx-font-size: 14px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: " +
                        (remaining < 0 ? "#DC2626;" : "#16A34A;")
                );

                Label percentageLabel = new Label(
                        String.format(
                                Locale.forLanguageTag("tr-TR"),
                                "Bütçenin %% %.1f kadarı kullanıldı",
                                percentage
                        )
                );

                percentageLabel.setStyle(
                        "-fx-font-size: 12px;" +
                        "-fx-text-fill: #64748B;"
                );

                Button editButton = new Button("Düzenle");
                Button deleteButton = new Button("Sil");

                editButton.setStyle(
                        "-fx-background-color: #DBEAFE;" +
                        "-fx-text-fill: #2563EB;" +
                        "-fx-background-radius: 6;" +
                        "-fx-cursor: hand;"
                );

                deleteButton.setStyle(
                        "-fx-background-color: #FEE2E2;" +
                        "-fx-text-fill: #DC2626;" +
                        "-fx-background-radius: 6;" +
                        "-fx-cursor: hand;"
                );

                editButton.setOnAction(e ->
                        showBudgetDialog(budget)
                );

                deleteButton.setOnAction(e -> deleteBudget(budget));

                VBox information = new VBox(
                        7,
                        categoryLabel,
                        periodLabel,
                        limitLabel,
                        spentLabel,
                        remainingLabel,
                        percentageLabel
                );

                Region spacer = new Region();
                HBox.setHgrow(spacer, Priority.ALWAYS);

                VBox actionButtons = new VBox(
                        8,
                        editButton,
                        deleteButton
                );

                HBox topRow = new HBox(
                        information,
                        spacer,
                        actionButtons
                );

                topRow.setAlignment(Pos.CENTER_LEFT);

                VBox card = new VBox(12, topRow);

                card.setPadding(new Insets(18));

                card.setStyle(
                        "-fx-background-color: #F8FAFC;" +
                        "-fx-background-radius: 10;" +
                        "-fx-border-color: #E2E8F0;" +
                        "-fx-border-radius: 10;"
                );

                budgetList.getChildren().add(card);
            }
        }

        ScrollPane scrollPane = new ScrollPane(budgetList);

        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: transparent;");

        VBox.setVgrow(scrollPane, Priority.ALWAYS);

        contentArea.getChildren().addAll(
                title,
                subtitle,
                addButton,
                listTitle,
                scrollPane
        );
    }

    private void deleteBudget(Budget budget) {

        Alert confirmation = new Alert(
                Alert.AlertType.CONFIRMATION
        );

        confirmation.setTitle("Bütçe Sil");
        confirmation.setHeaderText("Bu bütçeyi silmek istiyor musun?");

        confirmation.setContentText(
                budget.getCategory() + " - " +
                formatMoney(budget.getLimit())
        );

        Optional<ButtonType> result = confirmation.showAndWait();

        if (result.isPresent() && result.get() == ButtonType.OK) {

            financeService.removeBudget(budget);

            budgetFileManager.saveBudgets(
                    financeService.getBudgets()
            );

            showBudgets();
        }
    }

    private void showBudgetDialog(Budget existingBudget) {

        Dialog<ButtonType> dialog = new Dialog<>();

        boolean isEditing = existingBudget != null;

        if (isEditing) {
            dialog.setTitle("Bütçe Düzenle");
            dialog.setHeaderText("Bütçe tutarını güncelle.");
        } else {
            dialog.setTitle("Yeni Bütçe");
            dialog.setHeaderText("Yeni bütçe bilgilerini gir.");
        }

        ButtonType saveButton = new ButtonType(
                isEditing ? "Güncelle" : "Kaydet",
                javafx.scene.control.ButtonBar.ButtonData.OK_DONE
        );

        dialog.getDialogPane().getButtonTypes().addAll(
                saveButton,
                ButtonType.CANCEL
        );

        ComboBox<Category> categoryBox = new ComboBox<>();

        categoryBox.getItems().addAll(Category.values());
        categoryBox.setPromptText("Kategori seç");

        TextField amountField = new TextField();

        amountField.setPromptText("Bütçe tutarı");

        if (isEditing) {
            categoryBox.setValue(existingBudget.getCategory());
            categoryBox.setDisable(true);

            amountField.setText(
                    String.valueOf(existingBudget.getLimit())
            );
        }

        GridPane form = new GridPane();

        form.setHgap(12);
        form.setVgap(15);
        form.setPadding(new Insets(20));

        form.add(new Label("Kategori:"), 0, 0);
        form.add(categoryBox, 1, 0);

        form.add(new Label("Bütçe tutarı:"), 0, 1);
        form.add(amountField, 1, 1);

        Label periodInfo = new Label(
                "Bütçe dönemi: " + YearMonth.now()
        );

        periodInfo.setStyle(
                "-fx-font-size: 12px;" +
                "-fx-text-fill: #64748B;"
        );

        form.add(periodInfo, 1, 2);

        dialog.getDialogPane().setContent(form);

        Optional<ButtonType> result = dialog.showAndWait();

        if (result.isPresent() && result.get() == saveButton) {

            try {

                if (categoryBox.getValue() == null
                        || amountField.getText().trim().isEmpty()) {

                    showError("Lütfen bütün alanları doldur.");
                    return;
                }

                double amount = Double.parseDouble(
                        amountField.getText().trim().replace(",", ".")
                );

                if (amount <= 0) {
                    showError("Bütçe tutarı sıfırdan büyük olmalıdır.");
                    return;
                }

                Category selectedCategory = categoryBox.getValue();

                YearMonth selectedPeriod = isEditing
                        ? existingBudget.getPeriod()
                        : YearMonth.now();

                Budget newBudget = new Budget(
                        selectedCategory,
                        amount,
                        selectedPeriod
                );

                financeService.addBudget(newBudget);

                budgetFileManager.saveBudgets(
                        financeService.getBudgets()
                );

                showBudgets();

            } catch (NumberFormatException ex) {

                showError("Lütfen geçerli bir bütçe tutarı gir.");

            } catch (IllegalArgumentException ex) {

                showError(ex.getMessage());
            }
        }
    }

    // HESAPLAR SAYFASI

    private void showAccounts() {

        contentArea.getChildren().clear();

        Label title = new Label("Hesaplarım");

        title.setStyle(
                "-fx-font-size: 27px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #172554;"
        );

        Label subtitle = new Label(
                "Finansal hesaplarını buradan yönetebilirsin."
        );

        subtitle.setStyle(
                "-fx-text-fill: #64748B;" +
                "-fx-font-size: 14px;"
        );

        Button addButton = new Button("+ Yeni Hesap Ekle");

        addButton.setStyle(
                "-fx-background-color: #2563EB;" +
                "-fx-text-fill: white;" +
                "-fx-font-size: 14px;" +
                "-fx-padding: 12 20;" +
                "-fx-background-radius: 8;" +
                "-fx-cursor: hand;"
        );

        addButton.setOnAction(e -> showAccountDialog());

        Label listTitle = new Label("Kayıtlı Hesaplar");

        listTitle.setStyle(
                "-fx-font-size: 19px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #172554;"
        );

        VBox accountList = new VBox(15);

        accountList.setPadding(new Insets(20));

        accountList.setStyle(
                "-fx-background-color: white;" +
                "-fx-background-radius: 12;"
        );

        ArrayList<FinancialAccount> accounts =
                accountService.getAccounts();

        if (accounts.isEmpty()) {

            Label emptyMessage = new Label(
                    "Henüz bir hesap eklemediniz."
            );

            emptyMessage.setStyle(
                    "-fx-text-fill: #64748B;" +
                    "-fx-font-size: 14px;"
            );

            accountList.getChildren().add(emptyMessage);

        } else {

            for (FinancialAccount account : accounts) {

                Label accountName = new Label(
                        account.getAccountName()
                );

                accountName.setStyle(
                        "-fx-font-size: 17px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: #172554;"
                );

                Label accountType = new Label(
                        "Hesap türü: " + account.getAccountType()
                );

                accountType.setStyle(
                        "-fx-font-size: 12px;" +
                        "-fx-text-fill: #64748B;"
                );

                Label balance = new Label(
                        "Bakiye: " + formatMoney(account.getBalance())
                );

                balance.setStyle(
                        "-fx-font-size: 15px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: #16A34A;"
                );

                Button deleteButton = new Button("Sil");

                deleteButton.setStyle(
                        "-fx-background-color: #FEE2E2;" +
                        "-fx-text-fill: #DC2626;" +
                        "-fx-background-radius: 6;" +
                        "-fx-cursor: hand;"
                );

                deleteButton.setOnAction(e ->
                        deleteAccount(account)
                );

                VBox information = new VBox(
                        7,
                        accountName,
                        accountType,
                        balance
                );

                Region spacer = new Region();

                HBox.setHgrow(spacer, Priority.ALWAYS);

                HBox row = new HBox(
                        15,
                        information,
                        spacer,
                        deleteButton
                );

                row.setAlignment(Pos.CENTER_LEFT);

                VBox card = new VBox(row);

                card.setPadding(new Insets(18));

                card.setStyle(
                        "-fx-background-color: #F8FAFC;" +
                        "-fx-background-radius: 10;" +
                        "-fx-border-color: #E2E8F0;" +
                        "-fx-border-radius: 10;"
                );

                accountList.getChildren().add(card);
            }
        }

        ScrollPane scrollPane = new ScrollPane(accountList);

        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: transparent;");

        VBox.setVgrow(scrollPane, Priority.ALWAYS);

        contentArea.getChildren().addAll(
                title,
                subtitle,
                addButton,
                listTitle,
                scrollPane
        );
    }

    // YENİ HESAP EKLEME

    private void showAccountDialog() {

        Dialog<ButtonType> dialog = new Dialog<>();

        dialog.setTitle("Yeni Hesap Ekle");
        dialog.setHeaderText("Hesap bilgilerini gir.");

        ButtonType saveButton = new ButtonType(
                "Kaydet",
                javafx.scene.control.ButtonBar.ButtonData.OK_DONE
        );

        dialog.getDialogPane().getButtonTypes().addAll(
                saveButton,
                ButtonType.CANCEL
        );

        TextField nameField = new TextField();

        nameField.setPromptText("Örneğin: Ziraat Bankası");

        ComboBox<AccountType> typeBox = new ComboBox<>();

        typeBox.getItems().addAll(AccountType.values());
        typeBox.setPromptText("Hesap türü seç");

        TextField balanceField = new TextField();

        balanceField.setPromptText("Başlangıç bakiyesi");

        GridPane form = new GridPane();

        form.setHgap(12);
        form.setVgap(15);
        form.setPadding(new Insets(20));

        form.add(new Label("Hesap adı:"), 0, 0);
        form.add(nameField, 1, 0);

        form.add(new Label("Hesap türü:"), 0, 1);
        form.add(typeBox, 1, 1);

        form.add(new Label("Başlangıç bakiyesi:"), 0, 2);
        form.add(balanceField, 1, 2);

        dialog.getDialogPane().setContent(form);

        Optional<ButtonType> result = dialog.showAndWait();

        if (result.isPresent() && result.get() == saveButton) {

            try {

                String name = nameField.getText().trim();

                String balanceText =
                        balanceField.getText().trim().replace(",", ".");

                if (name.isEmpty()
                        || balanceText.isEmpty()
                        || typeBox.getValue() == null) {

                    showError("Lütfen bütün alanları doldur.");
                    return;
                }

                double balance = Double.parseDouble(balanceText);

                if (balance < 0) {
                    showError("Bakiye negatif olamaz.");
                    return;
                }

                FinancialAccount account = new FinancialAccount(
                        name,
                        typeBox.getValue(),
                        balance
                );

                accountService.addAccount(account);

                routeGraph.addAccount(account.getAccountName());

                accountFileManager.saveAccounts(
                        accountService.getAccounts()
                );

                showAccounts();

            } catch (NumberFormatException ex) {

                showError("Lütfen geçerli bir bakiye gir.");

            } catch (IllegalArgumentException ex) {

                showError(ex.getMessage());
            }
        }
    }

    // HESAP SİLME

    private void deleteAccount(FinancialAccount account) {

        for (Transaction transaction : financeService.getTransactions()) {

            if (transaction.getAccountName() != null
                    && account.getAccountName().equalsIgnoreCase(
                    transaction.getAccountName())) {

                showError(
                        "Bu hesap daha önce işlemlerde kullanılmış. "
                        + "İşlem geçmişinin bozulmaması için hesabı silemezsin."
                );

                return;
            }
        }

        Alert confirmation = new Alert(
                Alert.AlertType.CONFIRMATION
        );

        confirmation.setTitle("Hesap Sil");

        confirmation.setHeaderText(
                "Bu hesabı silmek istiyor musun?"
        );

        confirmation.setContentText(
                account.getAccountName()
                + "\nBakiye: "
                + formatMoney(account.getBalance())
                + "\n\nBu hesaba ait transfer bağlantıları da silinecek."
        );

        Optional<ButtonType> result = confirmation.showAndWait();

        if (result.isPresent() && result.get() == ButtonType.OK) {

            routeGraph.removeAccount(account.getAccountName());

            accountService.deleteAccount(account);

            saveConnections();

            accountFileManager.saveAccounts(
                    accountService.getAccounts()
            );

            showAccounts();
        }
    }

    // TRANSFERLER SAYFASI

  private void showTransfers() {

    contentArea.getChildren().clear();

    Label title = new Label("Para Transferleri");

    title.setStyle(
            "-fx-font-size: 27px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #172554;"
    );

    Label subtitle = new Label(
            "Hesap bağlantılarını yönet ve en düşük ücretli rotayla transfer yap."
    );

    subtitle.setStyle(
            "-fx-text-fill: #64748B;" +
            "-fx-font-size: 14px;"
    );

    Button addConnectionButton = new Button("+ Hesap Bağlantısı Ekle");

    addConnectionButton.setStyle(
            "-fx-background-color: #2563EB;" +
            "-fx-text-fill: white;" +
            "-fx-font-size: 14px;" +
            "-fx-padding: 12 20;" +
            "-fx-background-radius: 8;" +
            "-fx-cursor: hand;"
    );

    addConnectionButton.setOnAction(e -> showConnectionDialog());

    Label connectionTitle = new Label("Hesap Bağlantıları");

    connectionTitle.setStyle(
            "-fx-font-size: 19px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #172554;"
    );

    VBox connectionList = new VBox(12);
    connectionList.setPadding(new Insets(18));

    connectionList.setStyle(
            "-fx-background-color: white;" +
            "-fx-background-radius: 12;"
    );

    ArrayList<FinancialRouteGraph.ConnectionData> connections =
            routeGraph.getConnections();

    if (connections.isEmpty()) {

        Label emptyMessage = new Label(
                "Henüz hesap bağlantısı oluşturulmadı."
        );

        emptyMessage.setStyle("-fx-text-fill: #64748B;");

        connectionList.getChildren().add(emptyMessage);

    } else {

        for (FinancialRouteGraph.ConnectionData connection : connections) {

            Label routeLabel = new Label(
                    connection.getSource()
                    + "  →  "
                    + connection.getDestination()
            );

            routeLabel.setStyle(
                    "-fx-font-size: 14px;" +
                    "-fx-font-weight: bold;" +
                    "-fx-text-fill: #172554;"
            );

            Label feeLabel = new Label(
                    "Transfer ücreti: "
                    + formatMoney(connection.getCost())
            );

            feeLabel.setStyle(
                    "-fx-font-size: 12px;" +
                    "-fx-text-fill: #64748B;"
            );

            Button deleteButton = new Button("Bağlantıyı Sil");

            deleteButton.setStyle(
                    "-fx-background-color: #FEE2E2;" +
                    "-fx-text-fill: #DC2626;" +
                    "-fx-background-radius: 6;" +
                    "-fx-cursor: hand;"
            );

            deleteButton.setOnAction(e -> {

                boolean deleted = routeGraph.removeConnection(
                        connection.getSource(),
                        connection.getDestination()
                );

                if (deleted) {
                    saveConnections();
                    showTransfers();
                }
            });

            VBox information = new VBox(
                    5,
                    routeLabel,
                    feeLabel
            );

            Region spacer = new Region();
            HBox.setHgrow(spacer, Priority.ALWAYS);

            HBox row = new HBox(
                    12,
                    information,
                    spacer,
                    deleteButton
            );

            row.setAlignment(Pos.CENTER_LEFT);

            connectionList.getChildren().add(row);
        }
    }

    VBox connectionSection = new VBox(
            12,
            connectionTitle,
            connectionList
    );

    Label transferTitle = new Label("Yeni Para Transferi");

    transferTitle.setStyle(
            "-fx-font-size: 19px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #172554;"
    );

    ComboBox<FinancialAccount> sourceBox = new ComboBox<>();
    ComboBox<FinancialAccount> destinationBox = new ComboBox<>();

    configureAccountBox(sourceBox);
    configureAccountBox(destinationBox);

    sourceBox.getItems().addAll(accountService.getAccounts());
    destinationBox.getItems().addAll(accountService.getAccounts());

    TextField amountField = new TextField();
    amountField.setPromptText("Transfer tutarı");

    Label routeResultLabel = new Label(
            "Transfer rotası henüz hesaplanmadı."
    );

    routeResultLabel.setWrapText(true);

    routeResultLabel.setStyle(
            "-fx-text-fill: #64748B;" +
            "-fx-font-size: 13px;"
    );

    Button calculateButton = new Button("En Uygun Rotayı Bul");

    calculateButton.setStyle(
            "-fx-background-color: #DBEAFE;" +
            "-fx-text-fill: #1D4ED8;" +
            "-fx-padding: 10 18;" +
            "-fx-background-radius: 8;" +
            "-fx-cursor: hand;"
    );

    Button transferButton = new Button("Transfer Yap");

    transferButton.setStyle(
            "-fx-background-color: #16A34A;" +
            "-fx-text-fill: white;" +
            "-fx-padding: 10 18;" +
            "-fx-background-radius: 8;" +
            "-fx-cursor: hand;"
    );

    calculateButton.setOnAction(e -> {

        try {

            FinancialAccount source = sourceBox.getValue();
            FinancialAccount destination = destinationBox.getValue();

            if (source == null || destination == null) {
                showError("Lütfen kaynak ve hedef hesabı seç.");
                return;
            }

            if (source == destination) {
                showError("Kaynak ve hedef hesap aynı olamaz.");
                return;
            }

            FinancialRouteGraph.RouteResult route =
                    routeGraph.findCheapestRoute(
                            source.getAccountName(),
                            destination.getAccountName()
                    );

            if (route == null) {

                routeResultLabel.setText(
                        "Bu iki hesap arasında bağlantılı bir rota bulunamadı."
                );

                return;
            }

            String routeText = String.join(
                    "  →  ",
                    route.getPath()
            );

            routeResultLabel.setText(
                    "En uygun rota: " + routeText
                    + "\nToplam transfer ücreti: "
                    + formatMoney(route.getTotalCost())
            );

        } catch (Exception ex) {

            showError("Rota hesaplanırken hata oluştu: " + ex.getMessage());
        }
    });

    transferButton.setOnAction(e -> {

        try {

            FinancialAccount source = sourceBox.getValue();
            FinancialAccount destination = destinationBox.getValue();

            if (source == null || destination == null) {
                showError("Lütfen kaynak ve hedef hesabı seç.");
                return;
            }

            if (source == destination) {
                showError("Kaynak ve hedef hesap aynı olamaz.");
                return;
            }

            String amountText =
                    amountField.getText().trim().replace(",", ".");

            if (amountText.isEmpty()) {
                showError("Lütfen transfer tutarını gir.");
                return;
            }

            double amount = Double.parseDouble(amountText);

            if (amount <= 0) {
                showError("Transfer tutarı sıfırdan büyük olmalıdır.");
                return;
            }

            FinancialRouteGraph.RouteResult route =
                    routeGraph.findCheapestRoute(
                            source.getAccountName(),
                            destination.getAccountName()
                    );

            if (route == null) {
                showError(
                        "Bu iki hesap arasında kullanılabilir bir transfer rotası bulunamadı."
                );
                return;
            }

            double fee = route.getTotalCost();
            double totalAmount = amount + fee;

            if (source.getBalance() < totalAmount) {
                showError(
                        "Kaynak hesapta transfer tutarı ve işlem ücretini karşılayacak kadar bakiye yok."
                );
                return;
            }

            String routeText = String.join(
                    "  →  ",
                    route.getPath()
            );

            Alert confirmation = new Alert(
                    Alert.AlertType.CONFIRMATION
            );

            confirmation.setTitle("Transfer Onayı");

            confirmation.setHeaderText(
                    "Para transferini onaylıyor musun?"
            );

            confirmation.setContentText(
                    "Kaynak hesap: " + source.getAccountName()
                    + "\nHedef hesap: " + destination.getAccountName()
                    + "\nTransfer tutarı: " + formatMoney(amount)
                    + "\nTransfer ücreti: " + formatMoney(fee)
                    + "\nToplam kesilecek tutar: " + formatMoney(totalAmount)
                    + "\n\nTransfer rotası:\n" + routeText
            );

            Optional<ButtonType> result = confirmation.showAndWait();

            if (result.isPresent() && result.get() == ButtonType.OK) {

                accountService.transferMoney(
                        source,
                        destination,
                        amount,
                        fee
                );

                if (fee > 0) {

                    financeService.createTransaction(
                            "Transfer ücreti: "
                            + source.getAccountName()
                            + " → "
                            + destination.getAccountName(),
                            fee,
                            Category.DIGER_GIDER,
                            TransactionType.GIDER,
                            source.getAccountName()
                    );
                }

                saveTransactionsAndAccounts();

                updateNotificationBadge();

                showTransfers();

                showSuccess(
                        "Transfer başarıyla gerçekleştirildi."
                        + "\n\n" + source.getAccountName()
                        + " hesabından "
                        + destination.getAccountName()
                        + " hesabına "
                        + formatMoney(amount)
                        + " gönderildi."
                );
            }

        } catch (NumberFormatException ex) {

            showError("Lütfen geçerli bir transfer tutarı gir.");

        } catch (IllegalArgumentException ex) {

            showError(ex.getMessage());

        } catch (Exception ex) {

            showError("Transfer sırasında hata oluştu: " + ex.getMessage());
        }
    });

    GridPane transferForm = new GridPane();

    transferForm.setHgap(15);
    transferForm.setVgap(15);
    transferForm.setPadding(new Insets(20));

    transferForm.add(new Label("Kaynak hesap:"), 0, 0);
    transferForm.add(sourceBox, 1, 0);

    transferForm.add(new Label("Hedef hesap:"), 0, 1);
    transferForm.add(destinationBox, 1, 1);

    transferForm.add(new Label("Tutar:"), 0, 2);
    transferForm.add(amountField, 1, 2);

    transferForm.add(calculateButton, 1, 3);
    transferForm.add(routeResultLabel, 1, 4);
    transferForm.add(transferButton, 1, 5);

    transferForm.setStyle(
            "-fx-background-color: white;" +
            "-fx-background-radius: 12;"
    );

    VBox transferSection = new VBox(
            12,
            transferTitle,
            transferForm
    );

    VBox transferContent = new VBox(
            22,
            title,
            subtitle,
            addConnectionButton,
            connectionSection,
            transferSection
    );

    transferContent.setPadding(new Insets(25));

    transferContent.setStyle(
            "-fx-background-color: #F1F5F9;"
    );

    contentArea.setStyle(
            "-fx-background-color: #F1F5F9;"
    );

    contentArea.getChildren().add(transferContent);
}
    // RAPORLAR SAYFASI

private void showReports() {
    showReports("Tüm Zamanlar");
}

private void showReports(String selectedPeriod) {

    contentArea.getChildren().clear();

    Label title = new Label("Finansal Raporlar");
    title.setStyle(
            "-fx-font-size: 27px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #172554;"
    );

    Label subtitle = new Label(
            "Gelirlerini, giderlerini ve harcama alışkanlıklarını incele."
    );
    subtitle.setStyle(
            "-fx-text-fill: #64748B;" +
            "-fx-font-size: 14px;"
    );

    // TARİH FİLTRESİ

    Label filterLabel = new Label("Rapor Dönemi:");

    ComboBox<String> periodBox = new ComboBox<>();

    periodBox.getItems().addAll(
            "Tüm Zamanlar",
            "Bu Ay",
            "Geçen Ay",
            "Bu Yıl"
    );

    periodBox.setValue(selectedPeriod);
    periodBox.setPrefWidth(180);

    HBox filterBox = new HBox(12, filterLabel, periodBox);
    filterBox.setAlignment(Pos.CENTER_LEFT);

    periodBox.setOnAction(e -> showReports(periodBox.getValue()));

    // SEÇİLEN TARİH ARALIĞINI BELİRLE

    java.time.LocalDate startDate = null;
    java.time.LocalDate endDate = null;

    java.time.LocalDate today = java.time.LocalDate.now();

    switch (selectedPeriod) {

        case "Bu Ay":
            startDate = YearMonth.now().atDay(1);
            endDate = YearMonth.now().atEndOfMonth();
            break;

        case "Geçen Ay":
            YearMonth lastMonth = YearMonth.now().minusMonths(1);
            startDate = lastMonth.atDay(1);
            endDate = lastMonth.atEndOfMonth();
            break;

        case "Bu Yıl":
            startDate = java.time.LocalDate.of(today.getYear(), 1, 1);
            endDate = java.time.LocalDate.of(today.getYear(), 12, 31);
            break;

        case "Tüm Zamanlar":
            break;
    }

    // GELİR VE GİDERLERİ HESAPLA

    double income = 0;
    double expense = 0;

    java.util.Map<Category, Double> incomeCategories =
            new java.util.EnumMap<>(Category.class);

    java.util.Map<Category, Double> expenseCategories =
            new java.util.EnumMap<>(Category.class);

    for (Transaction transaction : financeService.getTransactions()) {

        java.time.LocalDate transactionDate = transaction.getDate();

        if (startDate != null &&
                (transactionDate.isBefore(startDate)
                || transactionDate.isAfter(endDate))) {
            continue;
        }

        Category category = transaction.getCategory();

        if (transaction.getType() == TransactionType.GELIR) {

            income += transaction.getAmount();

            incomeCategories.put(
                    category,
                    incomeCategories.getOrDefault(category, 0.0)
                            + transaction.getAmount()
            );

        } else {

            expense += transaction.getAmount();

            expenseCategories.put(
                    category,
                    expenseCategories.getOrDefault(category, 0.0)
                            + transaction.getAmount()
            );
        }
    }

    double balance = income - expense;

    // GENEL DURUM KARTLARI

    GridPane cards = new GridPane();
    cards.setHgap(18);
    cards.setVgap(18);

    cards.add(
            createCard("TOPLAM GELİR", formatMoney(income), "#16A34A"),
            0, 0
    );

    cards.add(
            createCard("TOPLAM GİDER", formatMoney(expense), "#DC2626"),
            1, 0
    );

    cards.add(
            createCard("NET BAKİYE", formatMoney(balance), "#2563EB"),
            0, 1
    );

    ColumnConstraints column1 = new ColumnConstraints();
    ColumnConstraints column2 = new ColumnConstraints();

    column1.setPercentWidth(50);
    column2.setPercentWidth(50);

    cards.getColumnConstraints().addAll(column1, column2);

    // DÖNEM ÖZETİ

    VBox summaryBox = new VBox(12);
    summaryBox.setPadding(new Insets(20));

    summaryBox.setStyle(
            "-fx-background-color: white;" +
            "-fx-background-radius: 12;"
    );

    Label summaryTitle = new Label(
            selectedPeriod + " Özeti"
    );

    summaryTitle.setStyle(
            "-fx-font-size: 19px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #172554;"
    );

    Label incomeLabel = new Label(
            "Gelir: " + formatMoney(income)
    );

    incomeLabel.setStyle("-fx-text-fill: #16A34A;");

    Label expenseLabel = new Label(
            "Gider: " + formatMoney(expense)
    );

    expenseLabel.setStyle("-fx-text-fill: #DC2626;");

    Label balanceLabel = new Label(
            "Net durum: " + formatMoney(balance)
    );

    balanceLabel.setStyle(
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #2563EB;"
    );

    summaryBox.getChildren().addAll(
            summaryTitle,
            incomeLabel,
            expenseLabel,
            balanceLabel
    );

    // GİDER GRAFİĞİ

    PieChart expenseChart = new PieChart();
    expenseChart.setTitle("Gider Dağılımı");
    expenseChart.setLegendVisible(true);
    expenseChart.setLabelsVisible(true);
    expenseChart.setPrefHeight(350);

    for (Category category : expenseCategories.keySet()) {

        expenseChart.getData().add(
                new PieChart.Data(
                        getCategoryName(category),
                        expenseCategories.get(category)
                )
        );
    }

    if (expenseChart.getData().isEmpty()) {
        expenseChart.setTitle("Gider kaydı bulunmuyor");
    }

    // GELİR GRAFİĞİ

    PieChart incomeChart = new PieChart();
    incomeChart.setTitle("Gelir Dağılımı");
    incomeChart.setLegendVisible(true);
    incomeChart.setLabelsVisible(true);
    incomeChart.setPrefHeight(350);

    for (Category category : incomeCategories.keySet()) {

        incomeChart.getData().add(
                new PieChart.Data(
                        getCategoryName(category),
                        incomeCategories.get(category)
                )
        );
    }

    if (incomeChart.getData().isEmpty()) {
        incomeChart.setTitle("Gelir kaydı bulunmuyor");
    }

    // GRAFİKLERİN YERLEŞİMİ

    VBox expenseBox = new VBox(12, expenseChart);
    expenseBox.setPadding(new Insets(15));
    expenseBox.setStyle(
            "-fx-background-color: white;" +
            "-fx-background-radius: 12;"
    );

    VBox incomeBox = new VBox(12, incomeChart);
    incomeBox.setPadding(new Insets(15));
    incomeBox.setStyle(
            "-fx-background-color: white;" +
            "-fx-background-radius: 12;"
    );

    GridPane chartGrid = new GridPane();
    chartGrid.setHgap(18);
    chartGrid.setVgap(18);

    chartGrid.add(expenseBox, 0, 0);
    chartGrid.add(incomeBox, 1, 0);

    ColumnConstraints chartColumn1 = new ColumnConstraints();
    ColumnConstraints chartColumn2 = new ColumnConstraints();

    chartColumn1.setPercentWidth(50);
    chartColumn2.setPercentWidth(50);

    chartGrid.getColumnConstraints().addAll(
            chartColumn1,
            chartColumn2
    );

    VBox reportContent = new VBox(
        20,
        title,
        subtitle,
        filterBox,
        cards,
        summaryBox,
        chartGrid
);

reportContent.setPadding(new Insets(10));
reportContent.setFillWidth(true);

contentArea.getChildren().add(reportContent);

}

private void showNotifications() {
    showNotifications("Tümü");
}

private void showNotifications(String selectedFilter) {

    updateNotificationBadge();

    contentArea.getChildren().clear();

    Label title = new Label("Bildirimler");
    title.setStyle(
            "-fx-font-size: 27px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #172554;"
    );

    Label subtitle = new Label(
            "Finansal işlemlerin ve bütçelerin hakkındaki bildirimler."
    );
    subtitle.setStyle(
            "-fx-font-size: 14px;" +
            "-fx-text-fill: #64748B;"
    );

    int unreadCount = financeService.getUnreadNotificationCount();

    Label unreadLabel = new Label(
            "Okunmamış bildirim: " + unreadCount
    );
    unreadLabel.setStyle(
            "-fx-font-size: 15px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #2563EB;"
    );

    Button clearButton = new Button("Tümünü Temizle");
    clearButton.setStyle(
            "-fx-background-color: #FEE2E2;" +
            "-fx-text-fill: #DC2626;" +
            "-fx-background-radius: 8;" +
            "-fx-padding: 10 15;"
    );

    clearButton.setOnAction(e -> {
        if (financeService.hasNotifications()) {

            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Bildirimleri Temizle");
            alert.setHeaderText("Bütün bildirimler silinsin mi?");
            alert.setContentText("Bu işlem geri alınamaz.");

            Optional<ButtonType> result = alert.showAndWait();

            if (result.isPresent()
                    && result.get() == ButtonType.OK) {

                financeService.clearNotifications();
                showNotifications(selectedFilter);
            }
        }
    });

    HBox topBox = new HBox(15, unreadLabel, clearButton);
    topBox.setAlignment(Pos.CENTER_LEFT);

    ComboBox<String> filterBox = new ComboBox<>();

    filterBox.getItems().addAll(
            "Tümü",
            "Gelir",
            "Gider",
            "Bütçe"
    );

    filterBox.setValue(selectedFilter);
    filterBox.setPrefWidth(180);

    filterBox.setStyle(
            "-fx-background-radius: 8;" +
            "-fx-border-radius: 8;"
    );

    filterBox.setOnAction(e ->
            showNotifications(filterBox.getValue())
    );

    Label filterLabel = new Label("Bildirim türü:");
    filterLabel.setStyle(
            "-fx-font-size: 14px;" +
            "-fx-text-fill: #475569;"
    );

    HBox filterLayout = new HBox(10, filterLabel, filterBox);
    filterLayout.setAlignment(Pos.CENTER_LEFT);

    VBox notificationList = new VBox(15);
    notificationList.setPadding(new Insets(10));

    ArrayList<Notification> allNotifications =
            financeService.getAllNotifications();

    ArrayList<Notification> notifications =
            new ArrayList<>(allNotifications);

    if (selectedFilter.equals("Gelir")) {
        notifications.removeIf(
                n -> !n.getType().equals("GELIR")
        );
    } else if (selectedFilter.equals("Gider")) {
        notifications.removeIf(
                n -> !n.getType().equals("GIDER")
        );
    } else if (selectedFilter.equals("Bütçe")) {
        notifications.removeIf(
                n -> !n.getType().equals("BUTCE")
        );
    }

    if (notifications.isEmpty()) {

        String emptyMessage = allNotifications.isEmpty()
                ? "Henüz bildirimin bulunmuyor."
                : "Bu kategoride bildirim bulunmuyor.";

        Label emptyLabel = new Label(emptyMessage);
        emptyLabel.setStyle(
                "-fx-font-size: 15px;" +
                "-fx-text-fill: #64748B;"
        );

        VBox emptyBox = new VBox(emptyLabel);
        emptyBox.setAlignment(Pos.CENTER);
        emptyBox.setPadding(new Insets(40));
        emptyBox.setStyle(
                "-fx-background-color: white;" +
                "-fx-background-radius: 12;"
        );

        notificationList.getChildren().add(emptyBox);

    } else {

        for (Notification notification : notifications) {

            Label typeLabel = new Label(notification.getType());

            String typeColor;

            switch (notification.getType()) {
                case "GELIR":
                    typeColor = "#16A34A";
                    break;
                case "GIDER":
                    typeColor = "#DC2626";
                    break;
                case "BUTCE":
                    typeColor = "#D97706";
                    break;
                default:
                    typeColor = "#2563EB";
                    break;
            }

            typeLabel.setStyle(
                    "-fx-font-size: 12px;" +
                    "-fx-font-weight: bold;" +
                    "-fx-text-fill: " + typeColor + ";"
            );

            Label messageLabel = new Label(notification.getMessage());
            messageLabel.setWrapText(true);
            messageLabel.setStyle(
                    "-fx-font-size: 14px;" +
                    "-fx-text-fill: #172554;"
            );

            Label dateLabel = new Label(notification.getFormattedDate());
            dateLabel.setStyle(
                    "-fx-font-size: 12px;" +
                    "-fx-text-fill: #64748B;"
            );

            Button readButton = new Button(
                    notification.isRead()
                            ? "Okundu"
                            : "Okundu Olarak İşaretle"
            );

            readButton.setDisable(notification.isRead());
            readButton.setStyle(
                    "-fx-background-color: #DBEAFE;" +
                    "-fx-text-fill: #1D4ED8;" +
                    "-fx-background-radius: 7;"
            );

            readButton.setOnAction(e -> {
                financeService.markNotificationAsRead(
                        notification.getId()
                );
                showNotifications(selectedFilter);
            });

            Button deleteButton = new Button("Sil");
            deleteButton.setStyle(
                    "-fx-background-color: #FEE2E2;" +
                    "-fx-text-fill: #DC2626;" +
                    "-fx-background-radius: 7;"
            );

            deleteButton.setOnAction(e -> {
                financeService.removeNotification(
                        notification.getId()
                );
                showNotifications(selectedFilter);
            });

            HBox buttons = new HBox(8, readButton, deleteButton);
            buttons.setAlignment(Pos.CENTER_RIGHT);

            VBox information = new VBox(
                    8,
                    typeLabel,
                    messageLabel,
                    dateLabel,
                    buttons
            );

            information.setPadding(new Insets(18));
            information.setStyle(
                    "-fx-background-color: "
                    + (notification.isRead() ? "#F8FAFC" : "white")
                    + ";" +
                    "-fx-background-radius: 12;"
            );

            notificationList.getChildren().add(information);
        }
    }

    contentArea.getChildren().addAll(
            title,
            subtitle,
            topBox,
            filterLayout,
            notificationList
    );
}

private String getCategoryName(Category category) {

    switch (category) {

        case MAAS:
            return "Maaş";

        case BURS:
            return "Burs";

        case HARCLIK:
            return "Harçlık";

        case YATIRIM:
            return "Yatırım";

        case DIGER_GELIR:
            return "Diğer Gelir";

        case YIYECEK:
            return "Yiyecek";

        case ULASIM:
            return "Ulaşım";

        case EGITIM:
            return "Eğitim";

        case FATURALAR:
            return "Faturalar";

        case ALISVERIS:
            return "Alışveriş";

        case EGLENCE:
            return "Eğlence";

        case SAGLIK:
            return "Sağlık";

        case DIGER_GIDER:
            return "Diğer Gider";

        default:
            return category.toString();
    }
}
    // HESAP BAĞLANTISI EKLEME

    private void showConnectionDialog() {

        if (accountService.getAccounts().size() < 2) {
            showError(
                    "Bağlantı oluşturmak için en az iki hesap eklemelisin."
            );
            return;
        }

        Dialog<ButtonType> dialog = new Dialog<>();

        dialog.setTitle("Hesap Bağlantısı Ekle");
        dialog.setHeaderText(
                "Birbirine bağlamak istediğin hesapları seç."
        );

        ButtonType saveButton = new ButtonType(
                "Bağlantı Oluştur",
                javafx.scene.control.ButtonBar.ButtonData.OK_DONE
        );

        dialog.getDialogPane().getButtonTypes().addAll(
                saveButton,
                ButtonType.CANCEL
        );

        ComboBox<FinancialAccount> sourceBox = new ComboBox<>();
        ComboBox<FinancialAccount> destinationBox = new ComboBox<>();

        configureAccountBox(sourceBox);
        configureAccountBox(destinationBox);

        sourceBox.getItems().addAll(accountService.getAccounts());
        destinationBox.getItems().addAll(accountService.getAccounts());

        GridPane form = new GridPane();

        form.setHgap(12);
        form.setVgap(15);
        form.setPadding(new Insets(20));

        form.add(new Label("Başlangıç hesabı:"), 0, 0);
        form.add(sourceBox, 1, 0);

        form.add(new Label("Hedef hesap:"), 0, 1);
        form.add(destinationBox, 1, 1);

        Label information = new Label(
                "Transfer ücreti hesap türlerine göre otomatik belirlenecek."
        );

        information.setWrapText(true);

        form.add(information, 1, 2);

        dialog.getDialogPane().setContent(form);

        Optional<ButtonType> result = dialog.showAndWait();

        if (result.isPresent() && result.get() == saveButton) {

            FinancialAccount source = sourceBox.getValue();
            FinancialAccount destination = destinationBox.getValue();

            if (source == null || destination == null) {
                showError("Lütfen iki hesabı da seç.");
                return;
            }

            if (source == destination) {
                showError("Bir hesap kendisine bağlanamaz.");
                return;
            }

            double fee = routeGraph.calculateTransferFee(
                    source.getAccountType(),
                    destination.getAccountType()
            );

            try {

                routeGraph.addConnection(
                        source.getAccountName(),
                        destination.getAccountName(),
                        fee
                );

                saveConnections();

                showTransfers();

                showSuccess(
                        "Hesap bağlantısı oluşturuldu."
                        + "\n\n" + source.getAccountName()
                        + " → " + destination.getAccountName()
                        + "\nTransfer ücreti: " + formatMoney(fee)
                );

            } catch (IllegalArgumentException ex) {

                showError(ex.getMessage());
            }
        }
    }

    // BAŞARI MESAJI

    private void showSuccess(String message) {

        Alert alert = new Alert(Alert.AlertType.INFORMATION);

        alert.setTitle("Başarılı");
        alert.setHeaderText("İşlem tamamlandı.");
        alert.setContentText(message);

        alert.showAndWait();
    }

    // HATA MESAJI

    private void showError(String message) {

        Alert alert = new Alert(Alert.AlertType.ERROR);

        alert.setTitle("Hata");
        alert.setHeaderText("İşlem gerçekleştirilemedi.");
        alert.setContentText(message);

        alert.showAndWait();
    }

   private void undoLastTransaction() {

    Transaction transaction =
            financeService.undoLastAddedTransaction();

    if (transaction == null) {
        showError("Geri alınacak bir işlem bulunmuyor.");
        return;
    }

    FinancialAccount account =
            accountService.findAccount(transaction.getAccountName());

    if (account != null) {
        double currentBalance = account.getBalance();

        if (transaction.getType() == TransactionType.GELIR) {
            account.setBalance(currentBalance - transaction.getAmount());
        } else {
            account.setBalance(currentBalance + transaction.getAmount());
        }
    }

    saveTransactionsAndAccounts();
    updateNotificationBadge();
    showTransactions();

    Alert alert = new Alert(Alert.AlertType.INFORMATION);
    alert.setTitle("İşlem Geri Alındı");
    alert.setHeaderText(null);
    alert.setContentText(
            transaction.getDescription()
                    + " işlemi başarıyla geri alındı."
    );
    alert.showAndWait();
}
}