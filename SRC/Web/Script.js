const searchInput = document.getElementById("searchInput");
const searchButton = document.getElementById("searchButton");
const top5Button = document.getElementById("top5Button");
const backButton = document.getElementById("backButton");
const forwardButton = document.getElementById("forwardButton");

const resultsContainer = document.getElementById("resultsContainer");
const resultsCount = document.getElementById("resultsCount");
const suggestionsContainer = document.getElementById("suggestionsContainer");

// Search Function
async function search() {
    const query = searchInput.value.trim();

    if (query === "") {
        return;
    }

    resultsContainer.innerHTML = "<p>Searching...</p>";

    try {
        const response = await fetch(
            `http://localhost:8080/search?q=${encodeURIComponent(query)}`
        );

        const data = await response.json();

        displayResults(data.results);
        loadSearchHistory();

    } catch (error) {
        resultsContainer.innerHTML = "<p>Could not connect to the server.</p>";
        console.error(error);
    }
}

// Top 5 Search Function
async function searchTop5() {
    const query = searchInput.value.trim();

    if (query === "") {
        return;
    }

    resultsContainer.innerHTML = "<p>Searching Top 5...</p>";

    try {
        const response = await fetch(
            `http://localhost:8080/top5?q=${encodeURIComponent(query)}`
        );

        const data = await response.json();

        displayResults(data.results, true);
        loadSearchHistory();

    } catch (error) {
        resultsContainer.innerHTML = "<p>Could not connect to the server.</p>";
        console.error(error);
    }
}

// Display Results Function
function displayResults(results, isTop5 = false) {
    resultsContainer.innerHTML = "";

    resultsCount.textContent = `${results.length} results`;

    if (results.length === 0) {
        resultsContainer.innerHTML = `
            <div class="empty-state">
                <h3>No results found</h3>
                <p>Try another search query.</p>
            </div>
        `;
        return;
    }

    results.forEach((result, index) => {
        const resultCard = document.createElement("div");

        resultCard.classList.add("result-card");

        resultCard.innerHTML = `
            ${isTop5 ? `<span class="rank-badge">Rank #${index + 1}</span>` : ""}
            <h3>${result.title}</h3>
            <p>Document ID: ${result.documentId}</p>
            <p>Match Score: ${result.score}</p>
        `;

        resultsContainer.appendChild(resultCard);
    });
}

// Load Search History
async function loadSearchHistory() {
    try {
        const response = await fetch("http://localhost:8080/history");

        const data = await response.json();

        const historyContainer = document.getElementById("historyContainer");

        historyContainer.innerHTML = "";

        if (data.history.length === 0) {
            historyContainer.innerHTML = "<p>No recent searches yet.</p>";
            return;
        }

        data.history.forEach((query) => {
            const historyItem = document.createElement("button");

            historyItem.textContent = query;
            historyItem.classList.add("history-item");

            historyItem.addEventListener("click", function () {
                searchInput.value = query;
                search();
            });

            historyContainer.appendChild(historyItem);
        });

    } catch (error) {
        console.error("Could not load search history:", error);
    }
}

// Back and Forward Navigation
async function navigateHistory(action) {
    resultsContainer.innerHTML = "<p>Loading...</p>";

    try {
        const response = await fetch(`http://localhost:8080/${action}`);

        const data = await response.json();

        if (data.results) {
            displayResults(data.results);
        }

        if (data.query) {
            searchInput.value = data.query;
        }

        loadSearchHistory();

    } catch (error) {
        resultsContainer.innerHTML = "<p>Could not connect to the server.</p>";
        console.error(`Could not ${action}:`, error);
    }
}

// Load Autocomplete Suggestions
async function loadSuggestions() {
    const query = searchInput.value.trim();

    if (query === "") {
        suggestionsContainer.innerHTML = "";
        return;
    }

    const words = query.split(/\s+/);
    const prefix = words[words.length - 1];

    try {
        const response = await fetch(
            `http://localhost:8080/suggestions?q=${encodeURIComponent(prefix)}`
        );

        const data = await response.json();

        suggestionsContainer.innerHTML = "";

        data.suggestions.forEach((suggestion) => {
            const suggestionButton = document.createElement("button");

            suggestionButton.textContent = suggestion;
            suggestionButton.classList.add("suggestion-item");

            suggestionButton.addEventListener("click", function () {
                words[words.length - 1] = suggestion;

                searchInput.value = words.join(" ");

                suggestionsContainer.innerHTML = "";

                search();
            });

            suggestionsContainer.appendChild(suggestionButton);
        });

    } catch (error) {
        console.error("Could not load suggestions:", error);
    }
}

// Button Events
searchButton.addEventListener("click", search);
top5Button.addEventListener("click", searchTop5);

backButton.addEventListener("click", function () {
    navigateHistory("back");
});

forwardButton.addEventListener("click", function () {
    navigateHistory("forward");
});

// Autocomplete Input
searchInput.addEventListener("input", loadSuggestions);

// Enter Key
searchInput.addEventListener("keydown", function (event) {
    if (event.key === "Enter") {
        search();
    }
});

// Load History When Page Opens
loadSearchHistory();