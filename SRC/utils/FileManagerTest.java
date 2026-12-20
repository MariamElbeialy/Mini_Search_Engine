package SRC.utils;

import java.io.IOException;
import java.util.ArrayList;

import SRC.model.Document;

public class FileManagerTest {

    public static void main(String[] args) {

        try {

            ArrayList<Document> documents =
                    FileManager.loadDocuments("documents");

            System.out.println("Total Documents: " + documents.size());

            for (Document doc : documents) {

                System.out.println("------------------------");

                System.out.println("ID: " + doc.getId());
                System.out.println("Title: " + doc.getTitle());
                System.out.println("Metadata: " + doc.getMetadata());
                System.out.println("Content: " + doc.getContent().substring(
                        0, Math.min(100, doc.getContent().length())
                ));

            }

        } catch (IOException e) {

            System.out.println("Error: " + e.getMessage());

        }
    }
}