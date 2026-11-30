package Util;

import java.util.ArrayList;
public final class IDGenerator {
    private IDGenerator() {}
    public static String generateNextId(String prefix, ArrayList<String> existingIds) {
        int max = 0;
        for (String id : existingIds) {
            if (id != null && id.startsWith(prefix)) {
                try { max = Math.max(max, Integer.parseInt(id.substring(prefix.length()))); }
                catch (NumberFormatException ignored) { }
            }
        }
        return String.format("%s%03d", prefix, max + 1);
    }
}
