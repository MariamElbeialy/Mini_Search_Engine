package SRC.search;

import java.util.Stack;
import java.util.ArrayList;
import java.util.Collections;

public class SearchHistory {

    private Stack<String> backStack = new Stack<>();
    private Stack<String> forwardStack = new Stack<>();

    private String currentQuery;

    public void visitQuery(String query) {

        if (query == null || query.trim().isEmpty()) {
            return;
        }

        if (currentQuery != null) {
            backStack.push(currentQuery);
        }

        currentQuery = query;
        forwardStack.clear();
    }

    public String goBack() {

        if (backStack.isEmpty()) {
            return null;
        }

        forwardStack.push(currentQuery);

        currentQuery = backStack.pop();

        return currentQuery;
    }

    public String goForward() {

        if (forwardStack.isEmpty()) {
            return null;
        }

        backStack.push(currentQuery);

        currentQuery = forwardStack.pop();

        return currentQuery;
    }

    public String getCurrentQuery() {
        return currentQuery;
    }

    public boolean canGoBack() {
        return !backStack.isEmpty();
    }

    public boolean canGoForward() {
        return !forwardStack.isEmpty();
    }

    public String undo() {
        return goBack();
    }

    public ArrayList<String> getRecentSearches() {

        ArrayList<String> recentSearches = new ArrayList<>(backStack);

        Collections.reverse(recentSearches);

        if (currentQuery != null) {
            recentSearches.add(0, currentQuery);
        }

        return recentSearches;
    }
}