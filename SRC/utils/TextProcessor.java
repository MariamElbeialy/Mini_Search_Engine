package SRC.utils;
public class TextProcessor {

    public static String[] processText(String text) {
        if (text == null || text.trim().isEmpty()) {
            return new String[0];
        }
        text = text.toLowerCase();
        text = text.replaceAll("[^a-z0-9\\s]", " ");
        text = text.trim();
        String[] words = text.split("\\s+");

        return words;
    }
}
