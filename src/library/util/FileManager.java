package library.util;

import java.io.*;
import java.util.*;

/**
 * Handles all File I/O for persistent data storage.
 * Uses Java Serialization to save/load ArrayLists.
 * Demonstrates: File I/O, generics, exception handling
 */
public class FileManager {

    // ── File paths (relative to project root) ─────────
    public static final String BOOKS_FILE        = "data/books.dat";
    public static final String MEMBERS_FILE      = "data/members.dat";
    public static final String TRANSACTIONS_FILE = "data/transactions.dat";
    public static final String COUNTER_FILE      = "data/counters.dat";

    // ── Save a list to file ───────────────────────────
    @SuppressWarnings("unchecked")
    public static <T> boolean saveList(String filePath, List<T> list) {
        try {
            File file = new File(filePath);
            file.getParentFile().mkdirs(); // create data/ folder if missing
            try (ObjectOutputStream oos = new ObjectOutputStream(
                    new BufferedOutputStream(new FileOutputStream(file)))) {
                oos.writeObject(new ArrayList<>(list));
                return true;
            }
        } catch (IOException e) {
            System.err.println("Save error [" + filePath + "]: " + e.getMessage());
            return false;
        }
    }

    // ── Load a list from file ─────────────────────────
    @SuppressWarnings("unchecked")
    public static <T> List<T> loadList(String filePath) {
        File file = new File(filePath);
        if (!file.exists()) return new ArrayList<>();
        try (ObjectInputStream ois = new ObjectInputStream(
                new BufferedInputStream(new FileInputStream(file)))) {
            return (List<T>) ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Load error [" + filePath + "]: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    // ── Save counter map (for ID generation) ─────────
    public static boolean saveCounters(Map<String, Integer> counters) {
        try {
            File file = new File(COUNTER_FILE);
            file.getParentFile().mkdirs();
            try (ObjectOutputStream oos = new ObjectOutputStream(
                    new BufferedOutputStream(new FileOutputStream(file)))) {
                oos.writeObject(new HashMap<>(counters));
                return true;
            }
        } catch (IOException e) {
            System.err.println("Counter save error: " + e.getMessage());
            return false;
        }
    }

    // ── Load counter map ──────────────────────────────
    @SuppressWarnings("unchecked")
    public static Map<String, Integer> loadCounters() {
        File file = new File(COUNTER_FILE);
        if (!file.exists()) return new HashMap<>();
        try (ObjectInputStream ois = new ObjectInputStream(
                new BufferedInputStream(new FileInputStream(file)))) {
            return (Map<String, Integer>) ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            return new HashMap<>();
        }
    }
}
