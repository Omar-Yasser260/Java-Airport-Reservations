package javaproject;

/**
 * Generic selection sort (from Chapter 13 / Liang textbook).
 * Works on any array whose elements implement Comparable<E>.
 */
public class SortUtil {

    public static <E extends Comparable<E>> void sort(E[] list) {
        for (int i = 0; i < list.length - 1; i++) {
            int minIndex = i;
            for (int j = i + 1; j < list.length; j++) {
                if (list[j].compareTo(list[minIndex]) < 0) {
                    minIndex = j;
                }
            }
            // Swap list[i] and list[minIndex]
            E temp = list[i];
            list[i] = list[minIndex];
            list[minIndex] = temp;
        }
    }
}
