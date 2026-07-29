package com.townclinic.clinicops;

import java.util.Scanner;

public class ScannerHelper {
    private static final Scanner scanner = new Scanner(System.in);

    /**
     * Reads an integer from the console, displaying a prompt.
     * Prevents crashing if the user enters a non-integer string.
     * Clears trailing newline buffer.
     *
     * @param prompt The prompt to display to the user.
     * @return The entered integer.
     */
    public static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            if (input.isEmpty()) {
                System.out.println("Input cannot be empty. Please enter a number.");
                continue;
            }
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Invalid input! Please enter a valid integer number.");
            }
        }
    }

    /**
     * Reads a non-empty string from the console.
     * Keeps prompting the user if they enter empty text.
     *
     * @param prompt The prompt to display.
     * @return The non-empty trimmed string.
     */
    public static String readString(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            if (input.isEmpty()) {
                System.out.println("Input cannot be empty. Please enter a valid string.");
                continue;
            }
            return input;
        }
    }
}
