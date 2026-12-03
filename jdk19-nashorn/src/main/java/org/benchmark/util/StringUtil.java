package org.benchmark.util;

import org.benchmark.model.Output;

import java.util.List;

public class StringUtil {

    public static String toCsv(final List<Output> list) {
        return toString(list, ',');
    }

    public static String toString(final List<?> list, char delimiter) {
        final StringBuilder b = new StringBuilder();
        if (list != null) {
            for (int i = 0; i < list.size(); i++) {
                b.append(list.get(i).toString());
                if (i != list.size() - 1) {
                    b.append(delimiter);
                }
            }
        }
        return b.toString();
    }
}

