package javaproject;

import java.util.Arrays;


public class SortUtil {

    private SortUtil() { }

    public static <E extends Comparable<E>> void sort(E[] list) {
        Arrays.sort(list);
    }
}
