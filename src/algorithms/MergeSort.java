package algorithms;

import java.util.ArrayList;
import model.Transaction;

public class MergeSort {

    public static void sortByDate(ArrayList<Transaction> transactions) {

        if (transactions == null || transactions.size() <= 1) {
            return;
        }

        ArrayList<Transaction> temp = new ArrayList<>(transactions);

        mergeSort(transactions, temp, 0, transactions.size() - 1);
    }

    private static void mergeSort(
            ArrayList<Transaction> transactions,
            ArrayList<Transaction> temp,
            int left,
            int right) {

        if (left < right) {

            int middle = (left + right) / 2;

            mergeSort(transactions, temp, left, middle);

            mergeSort(transactions, temp, middle + 1, right);

            merge(transactions, temp, left, middle, right);
        }
    }

    private static void merge(
            ArrayList<Transaction> transactions,
            ArrayList<Transaction> temp,
            int left,
            int middle,
            int right) {

        for (int i = left; i <= right; i++) {
            temp.set(i, transactions.get(i));
        }

        int i = left;
        int j = middle + 1;
        int k = left;

        while (i <= middle && j <= right) {

            if (temp.get(i).getDate().compareTo(temp.get(j).getDate()) <= 0) {

                transactions.set(k, temp.get(i));
                i++;

            } else {

                transactions.set(k, temp.get(j));
                j++;
            }

            k++;
        }

        while (i <= middle) {
            transactions.set(k, temp.get(i));
            i++;
            k++;
        }

        while (j <= right) {
            transactions.set(k, temp.get(j));
            j++;
            k++;
        }
    }
}