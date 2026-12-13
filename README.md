# CineMatch — AI Movie Search & Recommendation

A Spring Boot + Spring AI semantic movie discovery application powered by Google Gemini embeddings and cosine similarity, paired with a dark cinema web UI.

---

## What's Inside This Project

- **Semantic Search:** Describe a plot, mood, or theme in natural language (e.g., *"astronaut stranded in space"*), and the app embeds your query and finds the top 3 matching movies.
- **Find Similar Movies:** Pick any movie from the catalog to get the top 3 most similar titles based on vector similarity.
- **In-Memory Vector Search:** On startup (`@PostConstruct`), `MovieService` loads 30 movie titles and descriptions from `demo/src/main/resources/movies.json`, generates embeddings via Gemini's OpenAI-compatible endpoint (`gemini-embedding-001`), and ranks matches using cosine similarity.
- **Custom Gemini Embedding Adapter:** `GeminiEmbeddingConfig` provides a `@Primary` `EmbeddingModel` using Spring `RestClient` + Jackson `JsonMapper` against `${spring.ai.openai.base-url}/embeddings`, avoiding `OpenAIInvalidDataException` when Gemini omits optional fields like `usage`.
- **Web Frontend:** A responsive HTML/CSS/JavaScript UI served from `demo/src/main/resources/static/index.html` at `http://localhost:8080/`.

---

## Tech Stack

- **Java 21**
- **Spring Boot 4.2.0** (`spring-boot-starter-webmvc`)
- **Spring AI 2.1.0** (`spring-ai-starter-model-openai`)
- **Google Gemini API** (`gemini-embedding-001` via OpenAI-compatible endpoint)
- **Lombok**
- **HTML / CSS / Vanilla JavaScript**

---

## Project Structure

```text
Netflix/
├── README.md
└── demo/
    ├── pom.xml
    ├── mvnw / mvnw.cmd
    └── src/main/
        ├── java/com/example/demo/
        │   ├── DemoApplication.java          # Spring Boot entry point
        │   ├── GeminiEmbeddingConfig.java    # RestClient-backed EmbeddingModel for Gemini
        │   ├── MovieService.java             # Loads movies.json, embeds, cosine similarity search
        │   ├── HelloController.java          # Sample GET /hello endpoint
        │   ├── Controller/
        │   │   └── MovieController.java      # REST API endpoints (/movies, /search, /similar)
        │   └── Model/
        │       ├── Movie.java                # Movie + embedding vector
        │       ├── MovieData.java            # Title + description DTO
        │       └── MovieMatch.java           # Search result with similarity score
        └── resources/
            ├── application.properties        # App, .env import, and Gemini/OpenAI config
            ├── movies.json                   # 30-movie catalog
            └── static/index.html             # Frontend UI
```

---

## API Endpoints

| Method | Endpoint | Description |
| --- | --- | --- |
| `GET` | `/` | Serves the CineMatch web UI |
| `GET` | `/movies` | Returns all indexed movies (`title`, `description`) |
| `GET` | `/movies/search?query=...` | Returns top 3 movies matching the search query |
| `GET` | `/movies/{title}/similar` | Returns top 3 movies similar to `{title}` |
| `GET` | `/hello` | Returns `"Hello, World!"` |

---

## Setup & Run

1. **Create your `.env` file** inside `demo/` (`demo/.env` is gitignored):

   ```env
   GEMINI_API_KEY=your-actual-gemini-api-key
   ```

   *(Do not wrap the key in quotes.)*

2. **Start the application** from the `demo` directory:

   Windows (PowerShell / CMD):
   ```powershell
   cd demo
   .\mvnw.cmd spring-boot:run
   ```

   macOS / Linux:
   ```bash
   cd demo
   ./mvnw spring-boot:run
   ```

3. **Open in browser:**
   Visit `http://localhost:8080/`
