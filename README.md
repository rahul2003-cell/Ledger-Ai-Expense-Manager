# Ledger AI — Expense & Invoice Manager

Log expenses (manually or by dropping in a receipt photo), get them
auto-categorized by AI, see spend broken down by category, and ask natural
-language questions like *"how much did I spend on Travel this month?"* —
answered by querying real data, not a hallucinated guess.

Single Spring Boot service (Java 8) + React frontend, same pattern as the
FitScore AI project — no accounts needed, everything scoped to one shared
ledger for demo purposes.

## A scoping note on OCR

The original brief for this project called for OCR-based receipt scanning
(e.g. via Tesseract). I intentionally built this differently: **AI vision**
instead of a native OCR engine. Tesseract requires installing a native
binary outside of Maven/npm — exactly the kind of environment-specific setup
step that's fragile across machines. Instead, the receipt image is sent
directly to an OpenAI-compatible vision model as base64 — same "scan a
receipt" user experience, zero native dependencies, pure REST calls. Without
an API key configured, the upload box still works but tells you plainly to
enter the details manually instead of failing silently.

---

## Tech stack

| Layer | Technology |
|---|---|
| Language | Java 8 |
| Backend | Spring Boot 2.7.18 |
| Database | MySQL 8 |
| ORM | Spring Data JPA / Hibernate |
| Build tool | Apache Maven |
| Frontend | React 18 (Vite), Tailwind CSS v4, Framer Motion, Recharts |
| AI | Pluggable `LlmClient`/`VisionLlmClient` — OpenAI-compatible, with rule-based offline fallbacks everywhere |
| API testing | Postman collection included |

## The three AI features

1. **Auto-categorization** — when you log an expense without picking a
   category, the vendor + description is classified into one of 7 categories.
   Uses the LLM when available; falls back to a keyword dictionary
   (`CategoryDictionary`) otherwise.
2. **Receipt vision scanning** — drop a photo of a receipt and the AI reads
   vendor, amount, date, and category straight off the image (`VisionLlmClient`,
   OpenAI's `image_url` message format). No API key → clear message to enter
   manually, no silent failure.
3. **Conversational spend queries** — the chat panel turns a question like
   *"what did I spend on Software last month?"* into a structured intent
   (category + month + year), which the backend then runs as a **real,
   deterministic SQL query** — the LLM only decides *which* query to run, it
   never invents the dollar figures itself. This is a lightweight version of
   the "function calling" pattern. Falls back to keyword/month-name matching
   without an API key.

---

## Project structure

```
expense-ai/
├── sql/schema.sql          # MySQL schema + seed expenses
├── postman/                 # Postman collection
├── backend/                 # Single Spring Boot app (Java 8)
│   └── src/main/java/com/expenseai/
│       ├── entity/          # Expense, ChatMessage
│       ├── repository/      # Spring Data repositories
│       ├── dto/             # Request/response DTOs
│       ├── client/          # LlmClient + VisionLlmClient (OpenAI-compatible + offline mock)
│       ├── service/         # CategoryDictionary, ExpenseService, ChatQueryService
│       ├── controller/      # REST endpoints
│       ├── config/          # CORS config
│       └── exception/       # Global exception handling
└── frontend/                 # React + Vite + Tailwind + Framer Motion + Recharts
```

---

## Prerequisites

- JDK 8, Apache Maven 3.6+, MySQL 8, Node.js 18+

## Setup

### 1. Database

```bash
mysql -u root -p < sql/schema.sql
```

Creates `expense_ai` with 10 seed expenses so the chart and chat have
something to show immediately.

`backend/src/main/resources/application.yml` is pre-configured with
`spring.datasource.password: Rahul@123` — update it if this changes.

### 2. Backend

```bash
cd backend
mvn clean install
mvn spring-boot:run
```

Runs on **http://localhost:8095**.

**Optional — enable full AI (vision scanning, smarter categorization/chat):**
```bash
export AI_API_KEY=sk-xxxxxxxxxxxxxxxxxxxx
cd backend && mvn spring-boot:run
```
Note: receipt vision scanning specifically requires a vision-capable model
(e.g. `gpt-4o-mini` or better) — set `AI_MODEL` if you're using a different
provider's model name.

### 3. Frontend

```bash
cd frontend
npm install
npm run dev
```

Visit **http://localhost:5173**.

### 4. Postman

Import `postman/LedgerAI.postman_collection.json`.

---

## API overview

| Method | Path | Description |
|---|---|---|
| POST | `/api/expenses` | Log an expense (AI-categorized if category omitted) |
| GET | `/api/expenses` | List all expenses |
| GET | `/api/expenses/summary` | Category totals, for the donut chart |
| POST | `/api/expenses/extract-receipt` | AI vision extraction from an uploaded receipt image |
| POST | `/api/chat` | Ask a natural-language spend question |

---

## UI design notes

Third distinct visual language in this set of portfolio projects (after a
dark "console" theme and a dark "aurora glass" theme) — this one's a light,
paper-and-ledger fintech aesthetic: warm off-white background with a subtle
dot-grid texture, forest green + gold accents, Fraunces serif for display
type paired with Inter body text. The centerpiece is an animated donut chart
(Recharts) where hovering a slice swaps the center label between the grand
total and that category's total, plus a chat panel with a genuine typing
indicator and staggered message-bubble entrances.
