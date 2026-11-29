package org.example;
import java.util.NoSuchElementException;
import java.util.Scanner;

/** Loads saved data, then runs screens until one returns null (quit). */
public class Main {
    public static void main(String[] args) {
        Storage.load();
        Scanner scanner = new Scanner(System.in);
        Screen current = new HomeScreen();
        try {
            while (current != null) current = current.show(scanner);
        } catch (NoSuchElementException e) {
            // Input stream closed (Ctrl+D or piped input); exit cleanly instead of a stack trace.
            System.out.println("\nInput closed.");
        }
        System.out.println("Goodbye!");
    }
}