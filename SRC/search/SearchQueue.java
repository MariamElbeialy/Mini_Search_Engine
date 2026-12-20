package SRC.search;
import java.util.LinkedList;
import java.util.Queue;

public class SearchQueue {

    private Queue<String> searchRequests;

    public SearchQueue() {
        searchRequests = new LinkedList<>();
    }

    public void addRequest(String query) {
        if (query != null && !query.trim().isEmpty()) {
            searchRequests.add(query);
        }
    }

    public String processNextRequest() {

        if (searchRequests.isEmpty()) {
            return null;
        }

        return searchRequests.poll();
    }

    public boolean isEmpty() {
        return searchRequests.isEmpty();
    }

    public int getSize() {
        return searchRequests.size();
    }
}