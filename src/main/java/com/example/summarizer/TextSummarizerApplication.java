package com.example.summarizer;

import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.ollama.OllamaChatModel;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Path;

public class TextSummarizerApplication {

    public static void main(String[] args) throws IOException {
        ChatModel model = OllamaChatModel.builder()
                .baseUrl(setting("OLLAMA_BASE_URL", "http://localhost:11434"))
                .modelName(setting("OLLAMA_CHAT_MODEL", "llama3.2"))
                .temperature(0.2)
                .build();

        System.out.println("AI Text Summarizer");

        if (args.length > 0) {
            String text = Files.readString(Path.of(args[0]));
            printSummary(model, text);
            return;
        }

        System.out.println("Paste the text to summarize, then enter END on a new line.");
        System.out.println("Type exit on a new line to stop.");

        BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));
        while (true) {
            String text = readMultilineText(reader);
            if (text == null) {
                System.out.println("Goodbye!");
                return;
            }
            if (text.isBlank()) {
                System.out.println("No text was provided.");
                continue;
            }
            printSummary(model, text);
            System.out.println("\nPaste another text followed by END, or type exit to stop.");
        }
    }

    private static void printSummary(ChatModel model, String text) {
        String prompt = """
                Summarize the following text so that a busy reader can understand it quickly.
                Include:
                1. A short overview of at most three sentences.
                2. The most important points as bullets.
                3. Any important decisions, risks, dates, or action items mentioned in the text.

                Text:
                ---
                %s
                ---
                """.formatted(text);

        try {
            System.out.println("\nSummary:\n" + model.chat(prompt));
        } catch (RuntimeException e) {
            System.err.println("Could not summarize the text: " + e.getMessage());
            System.err.println("Check that Ollama is running and the configured model is installed.");
        }
    }

    private static String readMultilineText(BufferedReader reader) throws IOException {
        StringBuilder text = new StringBuilder();
        String line;
        while ((line = reader.readLine()) != null) {
            if (line.equalsIgnoreCase("END")) {
                return text.toString().trim();
            }
            if (line.equalsIgnoreCase("exit") && text.length() == 0) {
                return null;
            }
            text.append(line).append(System.lineSeparator());
        }
        return text.length() == 0 ? null : text.toString().trim();
    }

    private static String setting(String environmentVariable, String defaultValue) {
        String value = System.getenv(environmentVariable);
        return value == null || value.isBlank() ? defaultValue : value;
    }
}
