# SmartFinance – Personal Finance Management Application

SmartFinance is a desktop-based personal finance management application developed using Java and JavaFX. It helps users manage their income, expenses, budgets, financial accounts, and money transfers through a user-friendly interface.

## Features

- **Dashboard:** Displays total income, total expenses, and current balance.
- **Income and Expense Management:** Add, view, update, and delete financial transactions.
- **Budget Management:** Create category-based budgets and track expenses.
- **Account Management:** Add and delete financial accounts.
- **Money Transfers:** Perform transfers between financial accounts.
- **Financial Reports:** View financial summaries and transaction information.
- **Notifications:** Manage notifications using a queue-based structure.
- **Undo Operations:** Undo the most recent transaction.
- **Transaction Search:** Search for transactions by their unique IDs.
- **Sorting:** Sort transactions by amount and date.

## Technologies Used

- Java
- JavaFX
- Maven
- Java Collections Framework

## Data Structures and Algorithms

The project demonstrates the practical implementation of various data structures and algorithms.

| Data Structure / Algorithm | Purpose |
|---|---|
| AVL Tree | Managing financial transactions |
| Stack | Undoing the last transaction |
| Queue | Managing notifications |
| Graph | Representing connections between financial accounts |
| Dijkstra's Algorithm | Finding suitable transfer routes |
| QuickSort | Sorting transactions by amount |
| MergeSort | Sorting transactions by date |
| Binary Search | Searching transactions by ID |

## Project Structure

```text
SmartFinanceProject
│
├── src
│   ├── algorithms
│   ├── app
│   ├── datastructures
│   ├── main
│   │   └── resources
│   ├── model
│   ├── persistence
│   └── service
│
├── pom.xml
└── README.md
```

## Installation and Execution

### Requirements

- Java JDK 25
- Apache Maven
- JavaFX

### Steps

1. Clone the repository:

```bash
git clone https://github.com/ferhansulee/SmartFinanceProject.git
```

2. Open the project directory:

```bash
cd SmartFinanceProject
```

3. Run the application:

```bash
mvn clean javafx:run
```

## Developer

**Ferhan Şule Uysal**

GitHub: [@ferhansulee](https://github.com/ferhansulee)

## Project Repository

[SmartFinance – GitHub Repository](https://github.com/ferhansulee/SmartFinanceProject)