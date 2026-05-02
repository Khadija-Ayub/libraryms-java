package library.model;

import java.io.Serializable;

/**
 * Represents a book in the library.
 * Demonstrates: Encapsulation, Serializable for File I/O
 */
public class Book implements Serializable, Comparable<Book> {

    private static final long serialVersionUID = 1L;

    // ── Fields ────────────────────────────────────────
    private String bookId;
    private String title;
    private String author;
    private String genre;
    private int    totalCopies;
    private int    availableCopies;
    private int    issuedCount;     // total times issued (for stats)

    // ── Constructor ───────────────────────────────────
    public Book(String bookId, String title, String author, String genre, int totalCopies) {
        this.bookId          = bookId;
        this.title           = title;
        this.author          = author;
        this.genre           = genre;
        this.totalCopies     = totalCopies;
        this.availableCopies = totalCopies;
        this.issuedCount     = 0;
    }

    // ── Business logic ────────────────────────────────
    public boolean isAvailable()  { return availableCopies > 0; }

    public boolean issueOne() {
        if (availableCopies <= 0) return false;
        availableCopies--;
        issuedCount++;
        return true;
    }

    public boolean returnOne() {
        if (availableCopies >= totalCopies) return false;
        availableCopies++;
        return true;
    }

    // ── Comparable: sort by title ─────────────────────
    @Override
    public int compareTo(Book other) {
        return this.title.compareToIgnoreCase(other.title);
    }

    // ── toString ──────────────────────────────────────
    @Override
    public String toString() {
        return String.format("[%s] %s — %s (%s) | Available: %d/%d",
            bookId, title, author, genre, availableCopies, totalCopies);
    }

    // ── Getters & Setters ─────────────────────────────
    public String getBookId()           { return bookId; }
    public String getTitle()            { return title; }
    public String getAuthor()           { return author; }
    public String getGenre()            { return genre; }
    public int    getTotalCopies()      { return totalCopies; }
    public int    getAvailableCopies()  { return availableCopies; }
    public int    getIssuedCount()      { return issuedCount; }

    public void setTitle(String title)                       { this.title = title; }
    public void setAuthor(String author)                     { this.author = author; }
    public void setGenre(String genre)                       { this.genre = genre; }
    public void setTotalCopies(int totalCopies)              { this.totalCopies = totalCopies; }
    public void setAvailableCopies(int availableCopies)      { this.availableCopies = availableCopies; }
}
