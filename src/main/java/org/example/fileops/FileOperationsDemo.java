package org.example.fileops;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

/**
 * FileOperationsDemo (Dynamic Version)
 * This Java program demonstrates basic file operations dynamically:
 *  - Create (write) a text file
 *  - Append text to an existing file
 *  - Read and display a file
 *  - Search and replace text inside a file
 *  - Replace a specific line containing a given keyword
 *  - Delete a file
 * The user interacts with a simple console menu to choose actions.
 * All operations use the Java NIO (java.nio.file) API for reliability and performance.
 */
public class FileOperationsDemo {

    // Folder where all demo files are stored
    private static final Path DEMO_DIR = Paths.get("demo_files");

    public static void main(String[] args) {
        try (Scanner sc = new Scanner(System.in)) {

            // 1️⃣ Ensure the demo folder exists; create it if not.
            createDirectoryIfNotExists(DEMO_DIR);

            // This is the default text file we’ll work with
            Path file = DEMO_DIR.resolve("user_file.txt");

            System.out.println("=== FILE OPERATIONS DEMO ===");
            System.out.println("Working directory: " + DEMO_DIR.toAbsolutePath());

            // 2️⃣ Keep showing menu until user chooses Exit
            while (true) {
                // Display options
                System.out.println("\nChoose an operation:");
                System.out.println("1 - Write new file");
                System.out.println("2 - Append line");
                System.out.println("3 - Read file");
                System.out.println("4 - Search & Replace text");
                System.out.println("5 - Replace specific line");
                System.out.println("6 - Delete file");
                System.out.println("7 - Exit");
                System.out.print("Enter your choice: ");

                // Get user choice
                int choice = sc.nextInt();
                sc.nextLine(); // clear newline after number input

                // 3️⃣ Handle each option using switch-case
                switch (choice) {
                    case 1 -> {
                        // --- Write a new file ---
                        System.out.println("Enter text lines (press Enter twice to finish):");

                        // Read multiple lines until user enters a blank line
                        List<String> lines = new ArrayList<>();
                        while (true) {
                            String line = sc.nextLine();
                            if (line.isEmpty()) break; // stop when blank line entered
                            lines.add(line);
                        }

                        // Write lines to the file (overwrites old content)
                        writeFile(file, lines);
                        System.out.println("✅ File written successfully: " + file.getFileName());
                    }

                    case 2 -> {
                        // --- Append text to the file ---
                        System.out.print("Enter text to append: ");
                        String line = sc.nextLine();
                        appendToFile(file, line);
                        System.out.println("✅ Line appended successfully.");
                    }

                    case 3 -> {
                        // --- Read file contents ---
                        System.out.println("\n--- FILE CONTENTS ---");
                        readFile(file);
                    }

                    case 4 -> {
                        // --- Search & Replace text ---
                        System.out.print("Enter text to search for: ");
                        String search = sc.nextLine();
                        System.out.print("Enter replacement text: ");
                        String replace = sc.nextLine();

                        searchAndReplaceInFile(file, search, replace);
                        System.out.println("✅ Text replaced successfully (if found).");
                    }

                    case 5 -> {
                        // --- Replace a specific line ---
                        System.out.print("Enter a keyword to identify the line: ");
                        String find = sc.nextLine();
                        System.out.print("Enter the new line text: ");
                        String newLine = sc.nextLine();

                        replaceLineContaining(file, find, newLine);
                        System.out.println("✅ Line replaced successfully (if found).");
                    }

                    case 6 -> {
                        // --- Delete file ---
                        deleteFile(file);
                        System.out.println("🗑️  File deleted successfully (if it existed).");
                    }

                    case 7 -> {
                        // --- Exit program ---
                        System.out.println("👋 Exiting program. Goodbye!");
                        return;
                    }

                    default -> System.out.println("⚠️ Invalid choice! Please enter a number 1–7.");
                }
            }

        } catch (IOException e) {
            // Handle unexpected file I/O exceptions
            System.err.println("❌ I/O Error: " + e.getMessage());
        }
    }

    // ============================================================
    // 📘 FILE OPERATION METHODS
    // ============================================================

    /** Create directory if it doesn't exist yet. */
    public static void createDirectoryIfNotExists(Path dir) throws IOException {
        if (Files.notExists(dir)) {
            Files.createDirectories(dir);
            System.out.println("📂 Created directory: " + dir.toAbsolutePath());
        }
    }

    /** Write multiple lines to a file (overwrite if exists). */
    public static void writeFile(Path file, List<String> lines) throws IOException {
        Files.write(file, lines, StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
    }

    /** Append one line to an existing file (create file if it does not exist). */
    public static void appendToFile(Path file, String line) throws IOException {
        Files.write(file, List.of(line), StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.APPEND);
    }

    /** Read a text file and print its contents line by line with line numbers. */
    public static void readFile(Path file) throws IOException {
        if (Files.notExists(file)) {
            System.out.println("❌ File not found: " + file.getFileName());
            return;
        }
        List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);
        if (lines.isEmpty()) {
            System.out.println("(Empty file)");
            return;
        }
        for (int i = 0; i < lines.size(); i++) {
            System.out.printf("%3d | %s%n", i + 1, lines.get(i));
        }
    }

    /** Search for a text and replace it throughout the file. */
    public static void searchAndReplaceInFile(Path file, String search, String replace) throws IOException {
        if (Files.notExists(file)) {
            System.out.println("❌ File not found: " + file.getFileName());
            return;
        }
        String content = Files.readString(file, StandardCharsets.UTF_8);
        String updated = content.replace(search, replace);
        Files.writeString(file, updated, StandardCharsets.UTF_8, StandardOpenOption.TRUNCATE_EXISTING);
    }

    /** Replace the first line containing a specific word or phrase. */
    public static void replaceLineContaining(Path file, String contains, String newLine) throws IOException {
        if (Files.notExists(file)) {
            System.out.println("❌ File not found: " + file.getFileName());
            return;
        }
        List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);
        boolean replaced = false;

        for (int i = 0; i < lines.size(); i++) {
            if (lines.get(i).contains(contains)) {
                lines.set(i, newLine);
                replaced = true;
                break; // stop after first match
            }
        }

        if (replaced) {
            Files.write(file, lines, StandardCharsets.UTF_8, StandardOpenOption.TRUNCATE_EXISTING);
        } else {
            System.out.println("⚠️ No matching line found for: " + contains);
        }
    }

    /** Delete file if it exists. */
    public static void deleteFile(Path file) throws IOException {
        Files.deleteIfExists(file);
    }
}
