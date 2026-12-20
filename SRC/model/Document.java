package SRC.model;

public class Document {

    private int id;
    private String title;
    private String content;
    private String metadata;

    public Document(int id, String title, String content, String metadata) {
        this.id = id;
        this.title = title;
        this.content = content;
        this.metadata = metadata;
    }

    public int getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getContent() {
        return content;
    }

    public String getMetadata() {
        return metadata;
    }
}