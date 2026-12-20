package SRC.index;

import java.util.HashMap;
import java.util.LinkedList;
import SRC.model.Posting;
import SRC.utils.TextProcessor;

public class InvertedIndex {

    private HashMap<String, LinkedList<Posting>> index;

    public InvertedIndex() {
        index = new HashMap<>();
    }

    public void addDocument(int documentId, String text) {

        String[] words = TextProcessor.processText(text);

        for (String word : words) {

            if (!index.containsKey(word)) {
                index.put(word, new LinkedList<Posting>());
            }

            LinkedList<Posting> postings = index.get(word);

            boolean found = false;

            for (Posting posting : postings) {

                if (posting.getDocumentId() == documentId) {
                    posting.increaseFrequency();
                    found = true;
                    break;
                }
            }

            if (!found) {
                postings.add(new Posting(documentId));
            }
        }
    }

    public LinkedList<Posting> getPostings(String word) {
        return index.get(word);
    }

    public int calculateMatchScore(int documentId, String query) {

        String[] queryWords = TextProcessor.processText(query);

        java.util.HashSet<String> uniqueWords = new java.util.HashSet<>(
                java.util.Arrays.asList(queryWords));

        int score = 0;

        for (String queryWord : uniqueWords) {

            LinkedList<Posting> wordPostings = index.get(queryWord);

            if (wordPostings == null) {
                continue;
            }

            for (Posting currentPosting : wordPostings) {

                if (currentPosting.getDocumentId() == documentId) {

                    score += currentPosting.getFrequency();

                    break;
                }
            }
        }

        return score;
    }

    public LinkedList<String> getSuggestions(String prefix) {

        LinkedList<String> suggestions = new LinkedList<>();

        if (prefix == null || prefix.trim().isEmpty()) {
            return suggestions;
        }

        prefix = prefix.toLowerCase().trim();
        System.out.println("Index size: " + index.size());
        System.out.println("First words: " + index.keySet().stream().limit(10).toList());

        for (String word : index.keySet()) {

            if (word.startsWith(prefix)) {
                suggestions.add(word);
            }
        }

        return suggestions;
    }
}
