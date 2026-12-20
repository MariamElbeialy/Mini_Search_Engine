package SRC.utils;

import java.util.ArrayList;
import java.util.Scanner;

import SRC.index.InvertedIndex;
import SRC.search.SearchResult;
import SRC.search.SearchEngine;
import SRC.search.SearchHistory;

public class Main {

    public static void main(String[] args) {

        Scanner input = new Scanner(System.in);

        // Create Inverted Index
        InvertedIndex index = new InvertedIndex();

        // Temporary documents for testing
        index.addDocument(1, "Java is easy and powerful");
        index.addDocument(2, "Python is easy to learn");
        index.addDocument(3, "Java and Python are programming languages");
        index.addDocument(4, "Data Structures using Java");
        index.addDocument(5, "Artificial Intelligence and Machine Learning");
        index.addDocument(6, "Java programming is interesting");

        // Create Search Engine
        SearchEngine engine = new SearchEngine(index);

        SearchHistory history = engine.getSearchHistory();

        int choice;

        do {

            System.out.println("\n===== MINI SEARCH ENGINE =====");
            System.out.println("1.Search");
            System.out.println("2. Top 5 Results");
            System.out.println("3. Back");
            System.out.println("4. Forward");
            System.out.println("5. Undo");
            System.out.println("6. Exit");
            System.out.print("Enter your choice: ");

            choice = input.nextInt();
            input.nextLine();

            switch (choice) {

                case 1:

                    System.out.print("Enter search query: ");
                    String query = input.nextLine();

                    engine.addSearchRequest(query);

                    ArrayList<SearchResult> results = engine.processNextSearchRequest();
                    System.out.println("\nSearch Results:");

                    for (SearchResult result : results) {
                        System.out.println(
                                "Document ID: " + result.getDocumentId()
                                        + " | Score: " + result.getScore());
                    }

                    break;

                case 2:

                    System.out.print("Enter search query: ");
                    String topQuery = input.nextLine();

                    ArrayList<SearchResult> topResults = engine.searchTop5(topQuery);

                    System.out.println("\nTop 5 Results:");

                    for (SearchResult result : topResults) {
                        System.out.println(
                                "Document ID: " + result.getDocumentId()
                                        + " | Score: " + result.getScore());
                    }

                    break;

                case 3:

                    String previousQuery = history.goBack();

                    if (previousQuery != null) {
                        System.out.println("Previous Query: " + previousQuery);
                    } else {
                        System.out.println("No previous search!");
                    }

                    break;

                case 4:

                    String nextQuery = history.goForward();

                    if (nextQuery != null) {
                        System.out.println("Next Query: " + nextQuery);
                    } else {
                        System.out.println("No next search!");
                    }

                    break;

                case 5:

                    String undoneQuery = history.undo();

                    if (undoneQuery != null) {
                        System.out.println("Undo Successful!");
                        System.out.println("Previous Query: " + undoneQuery);
                    } else {
                        System.out.println("Nothing to Undo!");
                    }

                    break;
            }

        } while (choice != 6);

        input.close();
    }
}