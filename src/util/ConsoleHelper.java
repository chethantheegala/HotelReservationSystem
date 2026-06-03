package util;

import java.sql.Date;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

/**
 * Utility class for console I/O — input parsing, formatting, menus.
 */
public class ConsoleHelper {

    private static final Scanner sc = new Scanner(System.in);
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    public static int    readInt(String prompt)    { System.out.print(prompt); return Integer.parseInt(sc.nextLine().trim()); }
    public static String readString(String prompt) { System.out.print(prompt); return sc.nextLine().trim(); }

    public static Date readDate(String prompt) {
        while (true) {
            System.out.print(prompt + " (yyyy-MM-dd): ");
            String input = sc.nextLine().trim();
            try {
                LocalDate ld = LocalDate.parse(input, DATE_FORMAT);
                return Date.valueOf(ld);
            } catch (DateTimeParseException e) {
                System.out.println("  Invalid date format. Please use yyyy-MM-dd.");
            }
        }
    }

    public static void printDivider() {
        System.out.println("─".repeat(50));
    }

    public static void printHeader(String title) {
        System.out.println();
        System.out.println("═".repeat(50));
        System.out.printf("  %s%n", title.toUpperCase());
        System.out.println("═".repeat(50));
    }

    public static void pressEnterToContinue() {
        System.out.print("\n  Press ENTER to continue...");
        sc.nextLine();
    }
}
