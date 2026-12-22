# AI Text Summarizer Architecture

## 1. Purpose

The AI Text Summarizer converts lengthy text or articles into concise, understandable summaries. It uses a structured prompt and an Ollama-hosted large language model through LangChain4j.

## 2. High-Level Architecture

```mermaid
flowchart LR
    U[User] --> IN[Console or File Input]
    IN --> TP[Text Preparation]
    TP --> PB[Prompt Builder]
    PB --> LC4J[LangChain4j ChatModel]
    LC4J --> OM[OllamaChatModel]
    OM --> OL[Ollama Server]
    OL --> LLM[Local LLM<br/>llama3.2 by default]
    LLM --> OL
    OL --> OM
    OM --> OUT[Formatted Summary]
    OUT --> U
```

## 3. Main Components

| Component | Responsibility |
|---|---|
| `TextSummarizerApplication` | Entry point, input handling, summarization orchestration, and console output |
| Console input reader | Reads multiline text until the user enters `END` |
| File input path | Reads a complete text file when a file path is supplied |
| Prompt builder | Wraps user text in summarization instructions |
| `ChatModel` | Provider-independent LangChain4j chat abstraction |
| `OllamaChatModel` | Sends the prompt to Ollama |
| Ollama server | Executes the selected local LLM |

## 4. Runtime Flow

### Interactive mode

1. The application starts and creates an `OllamaChatModel`.
2. The user pastes one or more lines of text.
3. Input collection ends when the user enters `END` on a separate line.
4. The application constructs a structured summarization prompt.
5. The prompt is sent to the Ollama chat model.
6. The generated summary is printed.
7. The application accepts another text or exits.

### File mode

1. A file path is supplied as a program argument.
2. The file is read into memory.
3. A structured summarization prompt is constructed.
4. The prompt is sent to the model.
5. The summary is printed and the application exits.

## 5. Prompt Architecture

The prompt instructs the model to produce three sections:

1. A short overview of at most three sentences
2. Important points as bullets
3. Decisions, risks, dates, or action items

This prompt structure improves output consistency and makes summaries more useful for business readers.

## 6. Architectural Layers

```text
+---------------------------------------------------+
| Input Layer                                       |
| Multiline console input or file input             |
+-----------------------+---------------------------+
                        |
+---------------------------------------------------+
| Application Layer                                 |
| Prompt construction and summarization workflow    |
+-----------------------+---------------------------+
                        |
+---------------------------------------------------+
| AI Integration Layer                              |
| LangChain4j ChatModel and OllamaChatModel         |
+-----------------------+---------------------------+
                        |
+---------------------------------------------------+
| External Model Runtime                            |
| Ollama server and local LLM                       |
+---------------------------------------------------+
```

## 7. State Management

The application is intentionally stateless. Each text is summarized as an independent model invocation. No conversation memory or persistent storage is used.

## 8. Configuration

| Environment variable | Default | Purpose |
|---|---|---|
| `OLLAMA_BASE_URL` | `http://localhost:11434` | Ollama server address |
| `OLLAMA_CHAT_MODEL` | `llama3.2` | Ollama chat model name |

## 9. Design Decisions

- **Single-responsibility workflow:** The application performs only text summarization.
- **Low temperature:** A default temperature of `0.2` favors focused and consistent summaries.
- **Structured prompt:** Makes output format predictable without requiring structured-output parsing.
- **Stateless design:** Avoids unintended context leakage between unrelated documents.
- **Local inference:** Text does not need to leave the machine running Ollama.

## 10. Error Handling

Errors while reading input or invoking the model are reported to the user. Model errors include guidance to verify that Ollama is running and the selected model is installed.

## 11. Extension Points

Possible future enhancements include:

- Chunking very large documents and combining partial summaries
- Structured output using JSON or Java records
- Summary length and audience selection
- Batch processing of multiple files
- Language detection and multilingual summaries
- Persistence of summaries in a database or file system
