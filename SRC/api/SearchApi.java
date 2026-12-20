package SRC.api;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import com.sun.net.httpserver.HttpServer;

import SRC.index.InvertedIndex;
import SRC.search.SearchEngine;
import SRC.search.SearchResult;
import java.util.ArrayList;

import SRC.model.Document;
import SRC.utils.FileManager;

public class SearchApi {

        public static void main(String[] args) throws IOException {

                // Create Server
                HttpServer server = HttpServer.create(
                                new InetSocketAddress(8080), 0);

                // Create Inverted Index
                InvertedIndex index = new InvertedIndex();
                Map<Integer, String> documentTitles = new HashMap<>();

                // Add Sample Documents
                try {

                        ArrayList<Document> documents = FileManager.loadDocumentMetadata(
                                        FileManager.loadDocuments("documents"));
                        for (Document doc : documents) {

                                index.addDocument(doc.getId(), doc.getContent());

                                documentTitles.put(doc.getId(), doc.getTitle());

                        }
                        System.out.println("Documents Loaded: " + documents.size());

                } catch (IOException e) {

                        throw new RuntimeException("Failed to load documents", e);

                }
                // Create Search Engine
                SearchEngine engine = new SearchEngine(index);

                // Test Endpoint
                server.createContext("/test", exchange -> {

                        exchange.getResponseHeaders().set(
                                        "Access-Control-Allow-Origin", "*");

                        if (exchange.getRequestMethod().equalsIgnoreCase("OPTIONS")) {
                                exchange.sendResponseHeaders(204, -1);
                                exchange.close();
                                return;
                        }

                        String response = "Java Backend is Working!";

                        byte[] responseBytes = response.getBytes(StandardCharsets.UTF_8);

                        exchange.sendResponseHeaders(200, responseBytes.length);

                        exchange.getResponseBody().write(responseBytes);
                        exchange.close();
                });

                // Search Endpoint
                server.createContext("/search", exchange -> {

                        exchange.getResponseHeaders().set(
                                        "Access-Control-Allow-Origin", "*");

                        if (exchange.getRequestMethod().equalsIgnoreCase("OPTIONS")) {
                                exchange.sendResponseHeaders(204, -1);
                                exchange.close();
                                return;
                        }

                        // Get Search Query
                        String rawQuery = exchange.getRequestURI().getRawQuery();

                        String query = "";

                        if (rawQuery != null && rawQuery.startsWith("q=")) {

                                query = URLDecoder.decode(
                                                rawQuery.substring(2),
                                                StandardCharsets.UTF_8);
                        }

                        // Add request to Queue
                        engine.addSearchRequest(query);

                        // Process next search request
                        var results = engine.processNextSearchRequest();

                        // Build JSON Response
                        StringBuilder response = new StringBuilder();

                        response.append("{\"results\":[");

                        for (int i = 0; i < results.size(); i++) {

                                SearchResult result = results.get(i);

                                response.append("{");

                                response.append("\"documentId\":")
                                                .append(result.getDocumentId());

                                response.append(",");

                                String title = documentTitles.get(result.getDocumentId());

                                response.append("\"title\":\"")
                                                .append(title)
                                                .append("\",");

                                response.append("\"score\":")
                                                .append(result.getScore());
                                response.append("}");

                                if (i < results.size() - 1) {
                                        response.append(",");
                                }
                        }

                        response.append("]}");

                        // Send Response
                        byte[] responseBytes = response.toString().getBytes(StandardCharsets.UTF_8);

                        exchange.getResponseHeaders().set(
                                        "Content-Type", "application/json; charset=UTF-8");

                        exchange.sendResponseHeaders(200, responseBytes.length);

                        exchange.getResponseBody().write(responseBytes);
                        exchange.close();
                });
                // Top 5 Endpoint
                server.createContext("/top5", exchange -> {

                        exchange.getResponseHeaders().set(
                                        "Access-Control-Allow-Origin", "*");

                        if (exchange.getRequestMethod().equalsIgnoreCase("OPTIONS")) {
                                exchange.sendResponseHeaders(204, -1);
                                exchange.close();
                                return;
                        }

                        // Get Search Query
                        String rawQuery = exchange.getRequestURI().getRawQuery();

                        String query = "";

                        if (rawQuery != null && rawQuery.startsWith("q=")) {
                                query = URLDecoder.decode(
                                                rawQuery.substring(2),
                                                StandardCharsets.UTF_8);
                        }

                        // Get Top 5 Results
                        var results = engine.searchTop5(query);

                        // Build JSON Response
                        StringBuilder response = new StringBuilder();

                        response.append("{\"results\":[");

                        for (int i = 0; i < results.size(); i++) {

                                SearchResult result = results.get(i);

                                response.append("{");

                                response.append("\"documentId\":")
                                                .append(result.getDocumentId());

                                response.append(",");

                                String title = documentTitles.get(result.getDocumentId());

                                response.append("\"title\":\"")
                                                .append(title)
                                                .append("\",");

                                response.append("\"score\":")
                                                .append(result.getScore());

                                response.append("}");

                                if (i < results.size() - 1) {
                                        response.append(",");
                                }
                        }

                        response.append("]}");

                        // Send Response
                        byte[] responseBytes = response.toString().getBytes(StandardCharsets.UTF_8);

                        exchange.getResponseHeaders().set(
                                        "Content-Type", "application/json; charset=UTF-8");

                        exchange.sendResponseHeaders(200, responseBytes.length);

                        exchange.getResponseBody().write(responseBytes);
                        exchange.close();
                });
                // Undo Endpoint
                server.createContext("/undo", exchange -> {

                        exchange.getResponseHeaders().set(
                                        "Access-Control-Allow-Origin", "*");

                        if (exchange.getRequestMethod().equalsIgnoreCase("OPTIONS")) {
                                exchange.sendResponseHeaders(204, -1);
                                exchange.close();
                                return;
                        }

                        var results = engine.undo();

                        StringBuilder response = new StringBuilder();
                        response.append("{\"results\":[");

                        for (int i = 0; i < results.size(); i++) {

                                SearchResult result = results.get(i);

                                response.append("{");

                                response.append("\"documentId\":")
                                                .append(result.getDocumentId());

                                response.append(",\"title\":\"")
                                                .append(documentTitles.get(result.getDocumentId()))
                                                .append("\",");

                                response.append("\"score\":")
                                                .append(result.getScore());

                                response.append("}");

                                if (i < results.size() - 1) {
                                        response.append(",");
                                }
                        }

                        response.append("]}");

                        byte[] responseBytes = response.toString()
                                        .getBytes(StandardCharsets.UTF_8);

                        exchange.getResponseHeaders().set(
                                        "Content-Type", "application/json; charset=UTF-8");

                        exchange.sendResponseHeaders(200, responseBytes.length);
                        exchange.getResponseBody().write(responseBytes);
                        exchange.close();
                });
                // Back Endpoint
                server.createContext("/back", exchange -> {
                        exchange.getResponseHeaders().set(
                                        "Access-Control-Allow-Origin", "*");

                        if (exchange.getRequestMethod().equalsIgnoreCase("OPTIONS")) {
                                exchange.sendResponseHeaders(204, -1);
                                exchange.close();
                                return;
                        }

                        var results = engine.goBack();

                        StringBuilder response = new StringBuilder();
                        response.append("{\"results\":[");

                        for (int i = 0; i < results.size(); i++) {
                                SearchResult result = results.get(i);

                                response.append("{");
                                response.append("\"documentId\":")
                                                .append(result.getDocumentId());

                                response.append(",\"title\":\"")
                                                .append(documentTitles.get(result.getDocumentId()))
                                                .append("\",");

                                response.append("\"score\":")
                                                .append(result.getScore());

                                response.append("}");

                                if (i < results.size() - 1) {
                                        response.append(",");
                                }
                        }

                        response.append("]}");

                        byte[] responseBytes = response.toString()
                                        .getBytes(StandardCharsets.UTF_8);

                        exchange.getResponseHeaders().set(
                                        "Content-Type", "application/json; charset=UTF-8");

                        exchange.sendResponseHeaders(200, responseBytes.length);
                        exchange.getResponseBody().write(responseBytes);
                        exchange.close();
                });
                // Forward Endpoint
                server.createContext("/forward", exchange -> {

                        exchange.getResponseHeaders().set(
                                        "Access-Control-Allow-Origin", "*");

                        if (exchange.getRequestMethod().equalsIgnoreCase("OPTIONS")) {
                                exchange.sendResponseHeaders(204, -1);
                                exchange.close();
                                return;
                        }

                        var results = engine.goForward();

                        StringBuilder response = new StringBuilder();
                        response.append("{\"results\":[");

                        for (int i = 0; i < results.size(); i++) {

                                SearchResult result = results.get(i);

                                response.append("{");

                                response.append("\"documentId\":")
                                                .append(result.getDocumentId());

                                String title = documentTitles.get(result.getDocumentId());

                                response.append(",\"title\":\"")
                                                .append(title)
                                                .append("\",");

                                response.append("\"score\":")
                                                .append(result.getScore());

                                response.append("}");

                                if (i < results.size() - 1) {
                                        response.append(",");
                                }
                        }

                        response.append("]}");

                        byte[] responseBytes = response.toString()
                                        .getBytes(StandardCharsets.UTF_8);

                        exchange.getResponseHeaders().set(
                                        "Content-Type", "application/json; charset=UTF-8");

                        exchange.sendResponseHeaders(200, responseBytes.length);
                        exchange.getResponseBody().write(responseBytes);
                        exchange.close();
                });

                // Search History Endpoint
                server.createContext("/history", exchange -> {

                        exchange.getResponseHeaders().set(
                                        "Access-Control-Allow-Origin", "*");

                        if (exchange.getRequestMethod().equalsIgnoreCase("OPTIONS")) {
                                exchange.sendResponseHeaders(204, -1);
                                exchange.close();
                                return;
                        }

                        // Get Recent Searches
                        var history = engine.getRecentSearches();

                        // Build JSON Response
                        StringBuilder response = new StringBuilder();

                        response.append("{\"history\":[");

                        for (int i = 0; i < history.size(); i++) {

                                String query = history.get(i)
                                                .replace("\\", "\\\\")
                                                .replace("\"", "\\\"");

                                response.append("\"")
                                                .append(query)
                                                .append("\"");

                                if (i < history.size() - 1) {
                                        response.append(",");
                                }
                        }

                        response.append("]}");

                        // Send Response
                        byte[] responseBytes = response.toString()
                                        .getBytes(StandardCharsets.UTF_8);

                        exchange.getResponseHeaders().set(
                                        "Content-Type", "application/json; charset=UTF-8");

                        exchange.sendResponseHeaders(200, responseBytes.length);

                        exchange.getResponseBody().write(responseBytes);
                        exchange.close();
                });
                // Autocomplete Endpoint
                server.createContext("/suggestions", exchange -> {

                        exchange.getResponseHeaders().set(
                                        "Access-Control-Allow-Origin", "*");

                        if (exchange.getRequestMethod().equalsIgnoreCase("OPTIONS")) {
                                exchange.sendResponseHeaders(204, -1);
                                exchange.close();
                                return;
                        }

                        // Get Prefix
                        String rawQuery = exchange.getRequestURI().getRawQuery();

                        String prefix = "";

                        if (rawQuery != null && rawQuery.startsWith("q=")) {
                                prefix = URLDecoder.decode(
                                                rawQuery.substring(2),
                                                StandardCharsets.UTF_8);
                        }

                        // Get Suggestions
                        var suggestions = engine.getSuggestions(prefix);

                        // Build JSON Response
                        StringBuilder response = new StringBuilder();

                        response.append("{\"suggestions\":[");

                        for (int i = 0; i < suggestions.size(); i++) {

                                String word = suggestions.get(i)
                                                .replace("\\", "\\\\")
                                                .replace("\"", "\\\"");

                                response.append("\"")
                                                .append(word)
                                                .append("\"");

                                if (i < suggestions.size() - 1) {
                                        response.append(",");
                                }
                        }

                        response.append("]}");

                        // Send Response
                        byte[] responseBytes = response.toString()
                                        .getBytes(StandardCharsets.UTF_8);

                        exchange.getResponseHeaders().set(
                                        "Content-Type", "application/json; charset=UTF-8");

                        exchange.sendResponseHeaders(200, responseBytes.length);

                        exchange.getResponseBody().write(responseBytes);
                        exchange.close();
                });

                // Start Server
                server.start();

                System.out.println("Server is running on port 8080");
        }
}