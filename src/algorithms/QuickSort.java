package algorithms;

import java.util.ArrayList;
import model.Transaction;

public class QuickSort {

    public static void sortByAmount(ArrayList<Transaction> transactions) {
        if (transactions == null || transactions.size() <= 1) {
            return;
        }

        quickSort(transactions, 0, transactions.size() - 1);
    }

    private static void quickSort(ArrayList<Transaction> transactions, int low, int high) {

        if (low < high) {

            int pivotIndex = partition(transactions, low, high);

            quickSort(transactions, low, pivotIndex - 1);
            quickSort(transactions, pivotIndex + 1, high);
        }
    }

    private static int partition(ArrayList<Transaction> transactions, int low, int high) {

        double pivot = transactions.get(high).getAmount();

        int i = low - 1;

        for (int j = low; j < high; j++) {

            if (transactions.get(j).getAmount() <= pivot) {

                i++;

                Transaction temp = transactions.get(i);
                transactions.set(i, transactions.get(j));
                transactions.set(j, temp);
            }
        }

        Transaction temp = transactions.get(i + 1);
        transactions.set(i + 1, transactions.get(high));
        transactions.set(high, temp);

        return i + 1;
    }
}