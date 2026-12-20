# Mini Search Engine (Dogo)

A small search engine written in Java, built as a Data Structures course project at the Faculty of Computers and Informatics, Tanta University. It indexes a folder of plain-text documents, ranks results by how often your search terms appear, and comes with a simple web interface called **Dogo**.

The goal was to build something real out of the data structures we studied in class, rather than treating them as isolated exercises. Every feature in the engine is backed by a specific structure, which is described below.

## Features

- **Keyword search** across all `.txt` files in the `documents/` folder
- **Ranked results**, ordered by how often the query words appear in each document
- **Top 5** view that returns only the best matches
- **Back / Forward / Undo** navigation through your search history, like a browser
- **Autocomplete suggestions** as you type
- **Recent searches** list
- A **command-line mode** and a **web interface** that share the same engine

## How it works

| Feature | Data structure | Where |
| --- | --- | --- |
| Word lookup | `HashMap<String, LinkedList<Posting>>` (inverted index) | `SRC/index/InvertedIndex.java` |
| Back / Forward / Undo | Two `Stack`s | `SRC/search/SearchHistory.java` |
| Pending search requests | `Queue` (FIFO) | `SRC/search/SearchQueue.java` |
| Top 5 results | `PriorityQueue` | `SRC/search/SearchEngine.java` |
| Collecting matching documents | `HashSet`, `ArrayList` | `SRC/search/SearchEngine.java` |

**Indexing.** When the server starts, each document is lowercased, stripped of punctuation and split into words. For every word, the index keeps a list of postings, where a posting records a document ID and how many times the word appears in that document.

**Ranking.** For a query, the engine finds every document that contains at least one of the query words. Each document's score is the sum of the frequencies of the (unique) query words inside it. Results are sorted by score, highest first.

**Metadata.** Basic document information (such as word count) is saved to `data/documents_metadata.dat` using Java's `DataOutputStream` and loaded again on later runs.

## Project structure

```
Mini_Search_Engine/
├── SRC/
│   ├── api/        SearchApi.java        HTTP server and endpoints
│   ├── index/      InvertedIndex.java    Index and scoring
│   ├── model/      Document.java, Posting.java
│   ├── search/     SearchEngine.java, SearchHistory.java,
│   │               SearchQueue.java, SearchResult.java
│   ├── utils/      FileManager.java, TextProcessor.java, Main.java
│   └── Web/        Index.html, Script.js, Style.css
├── documents/      Text files that get indexed
└── data/           Saved document metadata
```

## Getting started

### Requirements

- JDK 17 or newer (the code uses `Stream.toList()`)
- Any modern web browser

### Run the web version

The web page needs the Java server to be running first, so the order matters. The file you run is **`SRC/api/SearchApi.java`**.

1. Open the project root folder (`Mini_Search_Engine`) in VS Code, not one of its subfolders.
2. Make sure the *Extension Pack for Java* is installed.
3. Open `SRC/api/SearchApi.java` and click **Run Java**. Use *Run Java*, not *Run Code*.
4. Wait until the terminal shows `Server is running on port 8080`.
5. Open `SRC/Web/Index.html` in your browser and start searching.

Keep the server running while you use the page.

**Or from the terminal**, in the project root (the folder that contains `SRC/`, `documents/` and `data/`):

```bash
javac -d out -sourcepath . SRC/api/SearchApi.java
java -cp out SRC.api.SearchApi
```

### Run the command-line version

```bash
javac -d out -sourcepath . SRC/utils/Main.java
java -cp out SRC.utils.Main
```

This opens a text menu with search, top 5, back, forward and undo. It uses a few built-in sample sentences instead of the files in `documents/`.

### Add your own documents

Drop any `.txt` file into `documents/` and restart the server. It will be indexed automatically, and its title is taken from the file name.

## API endpoints

All endpoints respond with JSON and are served from `http://localhost:8080`.

| Endpoint | Description |
| --- | --- |
| `/search?q=<query>` | Ranked results for a query |
| `/top5?q=<query>` | The five best matches |
| `/back`, `/forward`, `/undo` | Move through search history |
| `/history` | Recent searches |
| `/suggestions?q=<prefix>` | Autocomplete suggestions |

## Limitations and ideas for next steps

- Only English letters and digits are indexed; other characters are treated as separators
- Ranking uses raw term frequency, so common words weigh as much as rare ones (TF-IDF would be a natural upgrade)
- No stop-word removal or stemming yet
- Searches use "any word matches" logic, with no phrase or "all words" mode
- The index is rebuilt on every start rather than saved to disk

## Team

| Name | Role |
| --- | --- |
| [Mariam Elbeialy] | [e.g. Inverted index and ranking] |
| [Mariam Hazem] | [e.g. Search history and API] |
| [Ahmed ez] | [e.g. Web interface and file handling] |

**Supervised by:** Eng. Mena Alagha, Teaching Assistant

## License

Developed for educational purposes.