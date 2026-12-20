package SRC.model;
public class Posting {

    private int documentId;
    private int frequency;

    public Posting(int documentId) {
        this.documentId = documentId;
        this.frequency = 1;
    }

    public void increaseFrequency() {
        frequency++;
    }

    public int getDocumentId() {
        return documentId;
    }

    public int getFrequency() {
        return frequency;
    }
}
