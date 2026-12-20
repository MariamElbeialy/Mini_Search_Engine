package SRC.utils;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.stream.Stream;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;

import SRC.model.Document;

public class FileManager {

    public static ArrayList<Document> loadDocuments(String folderPath) throws IOException {

        ArrayList<Document> documents = new ArrayList<>();

        Path folder = Path.of(folderPath);

        try (Stream<Path> files = Files.list(folder)) {

            ArrayList<Path> textFiles = new ArrayList<>(
                    files.filter(Files::isRegularFile)
                            .filter(file -> file.toString().toLowerCase().endsWith(".txt"))
                            .sorted(Comparator.comparing(Path::toString))
                            .toList());

            int id = 1;

            for (Path file : textFiles) {

                String content = Files.readString(file, StandardCharsets.UTF_8);

                String title = file.getFileName().toString()
                        .replaceFirst("(?i)\\.txt$", "");

                int wordCount = TextProcessor.processText(content).length;

                String metadata = "words:" + wordCount;

                Document document = new Document(id, title, content, metadata);

                documents.add(document);

                id++;
            }
        }

        return documents;
    }

    public static void saveDocumentMetadata(ArrayList<Document> documents) throws IOException {

        Files.createDirectories(Path.of("data"));

        try (DataOutputStream output = new DataOutputStream(
                new FileOutputStream("data/documents_metadata.dat"))) {

            output.writeInt(documents.size());

            for (Document doc : documents) {

                output.writeInt(doc.getId());
                output.writeUTF(doc.getTitle());
                output.writeUTF(doc.getMetadata());
            }
        }
    }

    public static ArrayList<Document> loadDocumentMetadata(
            ArrayList<Document> documents) throws IOException {

        Path metadataFile = Path.of("data/documents_metadata.dat");

        // If the metadata file does not exist, create it first
        if (!Files.exists(metadataFile)) {
            saveDocumentMetadata(documents);
            return documents;
        }

        ArrayList<Document> loadedDocuments = new ArrayList<>();

        try (DataInputStream input = new DataInputStream(
                new FileInputStream(metadataFile.toFile()))) {

            int count = input.readInt();

            for (int i = 0; i < count; i++) {

                int id = input.readInt();
                String title = input.readUTF();
                String metadata = input.readUTF();

                String content = "";

                for (Document doc : documents) {

                    if (doc.getId() == id) {
                        content = doc.getContent();
                        break;
                    }
                }

                Document document = new Document(
                        id, title, content, metadata);

                loadedDocuments.add(document);
            }
        }

        return loadedDocuments;
    }
}