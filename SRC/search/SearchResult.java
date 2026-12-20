package SRC.search;
public class SearchResult {

    private int documentId;
    private int score;

    public SearchResult(int documentId, int score) {
        this.documentId = documentId;
        this.score = score;
    }

    public int getDocumentId() {
        return documentId;
    }

    public int getScore() {
        return score;
    }
}

