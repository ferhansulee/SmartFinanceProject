package algorithms;

import java.util.ArrayList;
import model.Transaction;

public class BinarySearch {

    public static Transaction searchById(
            ArrayList<Transaction> transactions, int id) {

        int left = 0;
        int right = transactions.size() - 1;

        while (left <= right) {

            int middle = (left + right) / 2;

            int currentId = transactions.get(middle).getId();

            if (currentId == id) {
                return transactions.get(middle);
            }

            else if (currentId < id) {
                left = middle + 1;
            }

            else {
                right = middle - 1;
            }
        }

        return null;
    }
}