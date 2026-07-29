package com.townclinic.clinicops;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.Scanner;

public class ScannerHelper {
    private static final Logger logger = LogManager.getLogger(ScannerHelper.class);
    private static final Scanner scanner = new Scanner(System.in);

    /**
     * Reads an integer from the console, displaying a prompt.
     * Prevents crashing if the user enters a non-integer string.
     * Logs a WARNING for every invalid input attempt.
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
                logger.warn(
                        "Input validation failed: empty input received where an integer was expected (prompt: \"" + prompt + "\").");
                continue;
            }
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Invalid input! Please enter a valid integer number.");
                logger.warn(
                        "Input validation failed: expected integer, received '" + input + "' (prompt: \"" + prompt + "\").");
            }
        }
    }

    /**
     * Reads a non-empty string from the console.
     * Keeps prompting the user if they enter empty text.
     * Logs a WARNING for every empty-string attempt.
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
                logger.warn(
                        "Input validation failed: empty string received for prompt \"" + prompt + "\".");
                continue;
            }
            return input;
        }
    }

    /**
     * Displays a list of choice options of a Java Enum and returns the selected Enum constant.
     *
     * @param prompt    The heading/instruction to display.
     * @param enumClass The Class of the Enum.
     * @param <T>       The generic Enum type.
     * @return The selected Enum constant.
     */
    public static <T extends Enum<T>> T readEnumChoice(String prompt, Class<T> enumClass) {
        T[] constants = enumClass.getEnumConstants();
        while (true) {
            System.out.println(prompt);
            for (int i = 0; i < constants.length; i++) {
                System.out.println((i + 1) + " - " + constants[i]);
            }
            int choice = readInt("Select option (1-" + constants.length + "): ");
            if (choice >= 1 && choice <= constants.length) {
                return constants[choice - 1];
            }
            System.out.println("Invalid selection! Please choose a number between 1 and " + constants.length + ".");
        }
    }

    /**
     * Reads a valid Indian mobile number from the console.
     * Starts with 6-9 and contains exactly 10 digits.
     * Logs a WARNING for every invalid format attempt.
     *
     * @param prompt The prompt to display.
     * @return The validated mobile number.
     */
    public static String readMobileNumber(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            if (input.matches("^[6-9]\\d{9}$")) {
                return input;
            }
            System.out.println("Invalid mobile number! Indian mobile numbers must start with 6-9 and contain exactly 10 digits.");
            logger.warn(
                    "Input validation failed: invalid mobile number format '" + input + "'.");
        }
    }

    public static final String[] SLOTS = {
        "09:00 AM - 09:30 AM", "09:30 AM - 10:00 AM", "10:00 AM - 10:30 AM", "10:30 AM - 11:00 AM",
        "11:00 AM - 11:30 AM", "11:30 AM - 12:00 PM", "12:00 PM - 12:30 PM", "12:30 PM - 01:00 PM",
        "04:00 PM - 04:30 PM", "04:30 PM - 05:00 PM", "05:00 PM - 05:30 PM", "05:30 PM - 06:00 PM",
        "06:00 PM - 06:30 PM", "06:30 PM - 07:00 PM", "07:00 PM - 07:30 PM", "07:30 PM - 08:00 PM"
    };

    /**
     * Displays all 16 slots and returns the selected slot time string.
     *
     * @return The selected slot time string.
     */
    public static String selectSlot() {
        System.out.println("\n--- Available Slots ---");
        for (int i = 0; i < SLOTS.length; i++) {
            System.out.printf("%2d - %s\n", (i + 1), SLOTS[i]);
        }
        while (true) {
            int choice = readInt("Select preferred slot (1-16): ");
            if (choice >= 1 && choice <= 16) {
                return SLOTS[choice - 1];
            }
            System.out.println("Invalid selection! Please enter a number between 1 and 16.");
        }
    }
}
