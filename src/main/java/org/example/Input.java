package org.example;

import java.util.Scanner;

/** Validated terminal input, so screens never crash on bad typing. */
class Input {
    /** Returned by readIntOrBack when the user types "b". */
    static final int BACK = -1;

    /** Keeps asking until the user enters a whole number from min to max. */
    static int readInt(Scanner scanner, String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            try {
                int number = Integer.parseInt(scanner.nextLine().trim());
                if (number >= min && number <= max) return number;
            } catch (NumberFormatException ignored) {
                // Not a number: fall through to the error message.
            }
            System.out.println("Enter a number from " + min + " to " + max + ".");
        }
    }

    /** Same as readInt, but "b" returns BACK so every pick prompt has a way out. */
    static int readIntOrBack(Scanner scanner, String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();
            if (line.equalsIgnoreCase("b")) return BACK;
            try {
                int number = Integer.parseInt(line);
                if (number >= min && number <= max) return number;
            } catch (NumberFormatException ignored) {
                // Not a number: fall through to the error message.
            }
            System.out.println("Enter a number from " + min + " to " + max + ", or b to go back.");
        }
    }
}
