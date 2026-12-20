package SRC.search;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.HashSet;

import SRC.index.InvertedIndex;
import SRC.model.Posting;
import SRC.utils.TextProcessor;
import java.util.PriorityQueue;

public class SearchEngine {

    private InvertedIndex invertedIndex;
    private SearchHistory searchHistory;
    private SearchQueue searchQueue;

    public SearchEngine(InvertedIndex invertedIndex) {
        this.invertedIndex = invertedIndex;
        this.searchHistory = new SearchHistory();
        this.searchQueue = new SearchQueue();
    }

    public ArrayList<SearchResult> search(String query) {

        searchHistory.visitQuery(query);

        return executeSearch(query);
    }

    private ArrayList<SearchResult> executeSearch(String query) {

        ArrayList<SearchResult> results = new ArrayList<>();

        String[] words = TextProcessor.processText(query);

        HashSet<Integer> documentIds = new HashSet<>();

        for (String word : words) {

            LinkedList<Posting> postings = invertedIndex.getPostings(word);

            if (postings != null) {

                for (Posting item : postings) {
                    documentIds.add(item.getDocumentId());
                }
            }
        }

        for (int documentId : documentIds) {

            int score = invertedIndex.calculateMatchScore(documentId, query);

            results.add(new SearchResult(documentId, score));
        }

        results.sort((a, b) -> Integer.compare(b.getScore(), a.getScore()));

        return results;
    }

    // Undo
    public ArrayList<SearchResult> undo() {

        String query = searchHistory.undo();

        if (query == null) {
            return new ArrayList<>();
        }

        return executeSearch(query);
    }

    // Back
    public ArrayList<SearchResult> goBack() {

        String query = searchHistory.goBack();

        if (query == null) {
            return new ArrayList<>();
        }

        return executeSearch(query);
    }

    public ArrayList<SearchResult> goForward() {

        String query = searchHistory.goForward();

        if (query == null) {
            return new ArrayList<>();
        }

        return executeSearch(query);
    }

    public SearchHistory getSearchHistory() {
        return searchHistory;
    }

    public ArrayList<String> getRecentSearches() {
        return searchHistory.getRecentSearches();
    }

    public ArrayList<String> getSuggestions(String prefix) {
        return new ArrayList<>(invertedIndex.getSuggestions(prefix));
    }

    public ArrayList<SearchResult> searchTop5(String query) {

        ArrayList<SearchResult> allResults = search(query);

        PriorityQueue<SearchResult> priorityQueue = new PriorityQueue<>(
                (a, b) -> Integer.compare(b.getScore(), a.getScore()));

        priorityQueue.addAll(allResults);

        ArrayList<SearchResult> topResults = new ArrayList<>();

        int count = 0;

        while (!priorityQueue.isEmpty() && count < 5) {

            topResults.add(priorityQueue.poll());

            count++;
        }

        return topResults;
    }

    public void addSearchRequest(String query) {
        searchQueue.addRequest(query);
    }

    public ArrayList<SearchResult> processNextSearchRequest() {

        String query = searchQueue.processNextRequest();

        if (query == null) {
            return new ArrayList<>();
        }

        return search(query);
    }
}
