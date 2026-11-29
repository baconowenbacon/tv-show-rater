package org.example;

import java.util.Scanner;

/** One menu page: it prints itself, reads input, and returns the next screen to show (null quits). */
interface Screen {
    Screen show(Scanner scanner);
}
