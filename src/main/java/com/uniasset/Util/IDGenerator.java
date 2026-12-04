package com.uniasset.Util;

import java.util.ArrayList;

public final class IDGenerator {

    private IDGenerator() { }

    public static String generateNextId(String prefix, ArrayList<String> existingIds) {
        int max = 0;

        for (String id : existingIds) {
            if (id != null && id.startsWith(prefix)) {
                String numberPart = id.substring(prefix.length());
                try {
                    int number = Integer.parseInt(numberPart);
                    if (number > max) {
                        max = number;
                    }
                } catch (NumberFormatException e) {
                }
            }
        }
        return String.format("%s%03d", prefix, max + 1);
    }

    public static boolean isValidIdFormat(String id, String prefix) {
        return id != null
                && id.startsWith(prefix)
                && id.length() == prefix.length() + 3;
    }
}
