package SRC.search;

import java.util.ArrayList;
import java.util.LinkedList;
import SRC.index.InvertedIndex;
import SRC.model.Posting;
import SRC.utils.TextProcessor;

public class Testproject {
        public static void main(String[] args) {

                SearchHistory history = new SearchHistory();

                history.visitQuery("Java");
                history.visitQuery("Python");
                history.visitQuery("AI");

                System.out.println("Current: " + history.getCurrentQuery());

                System.out.println("Back: " + history.goBack());
                System.out.println("Back: " + history.goBack());

                System.out.println("Forward: " + history.goForward());

                // Check current query
                System.out.println("Current: " + history.getCurrentQuery());
                System.out.println("\nTesting TextProcessor:");

                String text = "Java is a PROGRAMMING Language!";
                String[] words = TextProcessor.processText(text);

                for (String word : words) {
                        System.out.println(word);
                }
                // Test Posting
                System.out.println("\nTesting Posting:");

                Posting posting = new Posting(1);

                System.out.println("Document ID: " + posting.getDocumentId());
                System.out.println("Frequency: " + posting.getFrequency());

                posting.increaseFrequency();
                posting.increaseFrequency();

                System.out.println("Frequency after increase: " + posting.getFrequency());
                // Test SearchResult
                System.out.println("\nTesting SearchResult:");

                SearchResult result = new SearchResult(5, 10);

                System.out.println("Document ID: " + result.getDocumentId());
                System.out.println("Score: " + result.getScore());
                // Test InvertedIndex
                System.out.println("\nTesting InvertedIndex:");

                InvertedIndex invertedIndex = new InvertedIndex();

                invertedIndex.addDocument(1, "Java Java is easy");
                invertedIndex.addDocument(2, "Java is powerful");
                invertedIndex.addDocument(3, "Python is easy");

                LinkedList<Posting> postings = invertedIndex.getPostings("java");

                for (Posting item : postings) {
                        System.out.println(
                                        "Document ID: " + item.getDocumentId()
                                                        + " | Frequency: " + item.getFrequency());
                }
                // Test Match Score
                System.out.println("\nTesting Match Score:");

                String query = "Java easy";

                System.out.println("Document 1 Score: "
                                + invertedIndex.calculateMatchScore(1, query));

                System.out.println("Document 2 Score: "
                                + invertedIndex.calculateMatchScore(2, query));

                System.out.println("Document 3 Score: "
                                + invertedIndex.calculateMatchScore(3, query));

                // Test Sequential Queries
                System.out.println("\nTesting Sequential Queries:");

                InvertedIndex testIndex = new InvertedIndex();

                testIndex.addDocument(1, "Java is easy");
                testIndex.addDocument(2, "Python is powerful");
                testIndex.addDocument(3, "Java and Python");

                SearchEngine engine = new SearchEngine(testIndex);

                // First Search
                System.out.println("\nFirst Search: Java");

                ArrayList<SearchResult> firstResults = engine.search("Java");

                for (SearchResult f_result : firstResults) {
                        System.out.println(
                                        "Document ID: " + f_result.getDocumentId()
                                                        + " | Score: " + f_result.getScore());
                }

                // Second Search
                System.out.println("\nSecond Search: Python");

                ArrayList<SearchResult> secondResults = engine.search("Python");

                for (SearchResult S_result : secondResults) {
                        System.out.println(
                                        "Document ID: " + S_result.getDocumentId()
                                                        + " | Score: " + S_result.getScore());
                }

                // Check Search History
                System.out.println("\nCurrent Query: "
                                + engine.getSearchHistory().getCurrentQuery());
                // Test Top-5 Results
                System.out.println("\nTesting Top-5 Results:");

                InvertedIndex topIndex = new InvertedIndex();

                topIndex.addDocument(1, "Java Java Java Java Java Java Java Java");
                topIndex.addDocument(2, "Java Java Java");
                topIndex.addDocument(3, "Java Java Java Java Java Java Java Java Java Java");
                topIndex.addDocument(4, "Java Java Java Java Java");
                topIndex.addDocument(5, "Java Java Java Java Java Java Java");
                topIndex.addDocument(6, "Java Java");

                SearchEngine topEngine = new SearchEngine(topIndex);

                ArrayList<SearchResult> topResults = topEngine.searchTop5("Java");

                for (SearchResult topResult : topResults) {
                        System.out.println(
                                        "Document ID: " + topResult.getDocumentId()
                                                        + " | Score: " + topResult.getScore());
                }
                // Test Search Queue

                SearchQueue testQueue = new SearchQueue();

                testQueue.addRequest("Java");
                testQueue.addRequest("Python");
                testQueue.addRequest("AI");

                System.out.println("\n===== QUEUE TEST =====");

                System.out.println("Queue Size: " + testQueue.getSize());

                while (!testQueue.isEmpty()) {

                        String request = testQueue.processNextRequest();

                        System.out.println("Processing Request: " + request);
                }
        }
}