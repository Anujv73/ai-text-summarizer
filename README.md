# AI Text Summarizer

A Java console application that summarizes lengthy text or articles using LangChain4j and an Ollama-hosted large language model.

## Technologies

- Java 17+
- Maven
- LangChain4j 1.25.0
- Ollama

## Prerequisites

Install and start Ollama, then pull the chat model:

```bash
ollama pull llama3.2
ollama serve
```

## Run interactively

```bash
mvn compile exec:java
```

Paste the article or text, type `END` on a new line, and press Enter. The application generates:

1. A short overview
2. Important bullet points
3. Decisions, risks, dates, and action items

## Summarize a file

Because Maven passes arguments through the `exec.args` property, run:

```bash
mvn compile exec:java -Dexec.args="/path/to/article.txt"
```

Alternatively, compile the project and run the main class directly.

## Configuration

```bash
export OLLAMA_BASE_URL=http://localhost:11434
export OLLAMA_CHAT_MODEL=llama3.2
```
