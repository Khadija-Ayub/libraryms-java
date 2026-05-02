package library.service;

import library.model.*;
import library.util.FileManager;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Central service layer — all library operations go through here.
 * Demonstrates: HashMap for O(1) lookup, ArrayList for ordered storage,
 *               Collections.sort(), stream filtering
 */
public class LibraryService {

    // ── Data stores ───────────────────────────────────
    // HashMap for O(1) lookup by ID
    private final Map<String, Book>        bookMap;
    private final Map<String, Member>      memberMap;
    private final Map<String, Transaction> transactionMap;

    // ArrayList for ordered iteration
    private final List<Book>        bookList;
    private final List<Member>      memberList;
    private final List<Transaction> transactionList;

    // ID counters
    private final Map<String, Integer> counters;

    // ── Constructor ───────────────────────────────────
    public LibraryService() {
        // Load from file
        bookList        = FileManager.loadList(FileManager.BOOKS_FILE);
        memberList      = FileManager.loadList(FileManager.MEMBERS_FILE);
        transactionList = FileManager.loadList(FileManager.TRANSACTIONS_FILE);
        counters        = FileManager.loadCounters();

        // Build HashMaps from loaded lists (fast lookup)
        bookMap        = new HashMap<>();
        memberMap      = new HashMap<>();
        transactionMap = new HashMap<>();

        bookList.forEach(b  -> bookMap.put(b.getBookId(), b));
        memberList.forEach(m -> memberMap.put(m.getMemberId(), m));
        transactionList.forEach(t -> transactionMap.put(t.getTransactionId(), t));

        // Seed demo data if empty
        if (bookList.isEmpty()) seedDemoData();
    }

    // ── ID Generators ─────────────────────────────────
    public String generateBookId() {
        int n = counters.getOrDefault("book", 0) + 1;
        counters.put("book", n);
        return String.format("BK%04d", n);
    }

    public String generateMemberId(String type) {
        String key = "member_" + type;
        int n = counters.getOrDefault(key, 0) + 1;
        counters.put(key, n);
        return String.format("%s%04d", type.equals("Student") ? "STU" : "FAC", n);
    }

    public String generateTransactionId() {
        int n = counters.getOrDefault("txn", 0) + 1;
        counters.put("txn", n);
        return String.format("TXN%06d", n);
    }

    // ── BOOK OPERATIONS ───────────────────────────────

    public boolean addBook(Book book) {
        if (bookMap.containsKey(book.getBookId())) return false;
        bookMap.put(book.getBookId(), book);
        bookList.add(book);
        saveAll();
        return true;
    }

    public boolean deleteBook(String bookId) {
        Book book = bookMap.remove(bookId);
        if (book == null) return false;
        bookList.remove(book);
        saveAll();
        return true;
    }

    public Book findBook(String bookId)         { return bookMap.get(bookId); }
    public List<Book> getAllBooks()              { return Collections.unmodifiableList(bookList); }

    /** Search books by title or author (case-insensitive) */
    public List<Book> searchBooks(String query) {
        String q = query.toLowerCase().trim();
        return bookList.stream()
            .filter(b -> b.getTitle().toLowerCase().contains(q)
                      || b.getAuthor().toLowerCase().contains(q)
                      || b.getGenre().toLowerCase().contains(q)
                      || b.getBookId().toLowerCase().contains(q))
            .collect(Collectors.toList());
    }

    /** Sort books by title (uses Comparable) */
    public List<Book> getBooksSortedByTitle() {
        List<Book> sorted = new ArrayList<>(bookList);
        Collections.sort(sorted);
        return sorted;
    }

    /** Sort books by author */
    public List<Book> getBooksSortedByAuthor() {
        List<Book> sorted = new ArrayList<>(bookList);
        sorted.sort(Comparator.comparing(Book::getAuthor, String.CASE_INSENSITIVE_ORDER));
        return sorted;
    }

    // ── MEMBER OPERATIONS ─────────────────────────────

    public boolean addMember(Member member) {
        if (memberMap.containsKey(member.getMemberId())) return false;
        memberMap.put(member.getMemberId(), member);
        memberList.add(member);
        saveAll();
        return true;
    }

    public boolean deleteMember(String memberId) {
        // Block deletion if member has active loans
        long active = transactionList.stream()
            .filter(t -> t.getMemberId().equals(memberId)
                      && t.getStatus() == Transaction.Status.ISSUED)
            .count();
        if (active > 0) return false;

        Member m = memberMap.remove(memberId);
        if (m == null) return false;
        memberList.remove(m);
        saveAll();
        return true;
    }

    public Member findMember(String memberId)       { return memberMap.get(memberId); }
    public List<Member> getAllMembers()              { return Collections.unmodifiableList(memberList); }

    public List<Member> searchMembers(String query) {
        String q = query.toLowerCase().trim();
        return memberList.stream()
            .filter(m -> m.getName().toLowerCase().contains(q)
                      || m.getMemberId().toLowerCase().contains(q)
                      || m.getEmail().toLowerCase().contains(q))
            .collect(Collectors.toList());
    }

    // ── TRANSACTION OPERATIONS ────────────────────────

    /**
     * Issue a book to a member.
     * Returns error message or null on success.
     */
    public String issueBook(String memberId, String bookId) {
        Member member = memberMap.get(memberId);
        Book   book   = bookMap.get(bookId);

        if (member == null) return "Member not found: " + memberId;
        if (book   == null) return "Book not found: " + bookId;
        if (!book.isAvailable()) return "No copies available for: " + book.getTitle();

        // Check active loans count
        long activeLoans = transactionList.stream()
            .filter(t -> t.getMemberId().equals(memberId)
                      && t.getStatus() == Transaction.Status.ISSUED)
            .count();

        if (activeLoans >= member.getMaxBooksAllowed()) {
            return member.getName() + " has reached the limit of "
                + member.getMaxBooksAllowed() + " books.";
        }

        // Check if member already has THIS book
        boolean alreadyHas = transactionList.stream()
            .anyMatch(t -> t.getMemberId().equals(memberId)
                        && t.getBookId().equals(bookId)
                        && t.getStatus() == Transaction.Status.ISSUED);
        if (alreadyHas) return member.getName() + " already has this book issued.";

        // All checks passed — issue
        book.issueOne();
        Transaction txn = new Transaction(generateTransactionId(), member, book);
        transactionMap.put(txn.getTransactionId(), txn);
        transactionList.add(txn);
        saveAll();
        return null; // null = success
    }

    /**
     * Return a book.
     * Returns the Transaction (for fine display) or null if not found.
     */
    public Transaction returnBook(String transactionId) {
        Transaction txn = transactionMap.get(transactionId);
        if (txn == null || txn.getStatus() == Transaction.Status.RETURNED) return null;

        Book book = bookMap.get(txn.getBookId());
        if (book != null) book.returnOne();

        txn.markReturned();
        saveAll();
        return txn;
    }

    public List<Transaction> getAllTransactions()   { return Collections.unmodifiableList(transactionList); }

    public List<Transaction> getActiveTransactions() {
        return transactionList.stream()
            .filter(t -> t.getStatus() == Transaction.Status.ISSUED)
            .collect(Collectors.toList());
    }

    public List<Transaction> getOverdueTransactions() {
        return transactionList.stream()
            .filter(Transaction::isOverdue)
            .collect(Collectors.toList());
    }

    public List<Transaction> getTransactionsByMember(String memberId) {
        return transactionList.stream()
            .filter(t -> t.getMemberId().equals(memberId))
            .collect(Collectors.toList());
    }

    // ── STATISTICS ────────────────────────────────────
    public int getTotalBooks()       { return bookList.size(); }
    public int getTotalMembers()     { return memberList.size(); }
    public int getActiveLoans()      { return (int) transactionList.stream().filter(t -> t.getStatus() == Transaction.Status.ISSUED).count(); }
    public int getOverdueCount()     { return getOverdueTransactions().size(); }
    public int getReturnedCount()    { return (int) transactionList.stream().filter(t -> t.getStatus() == Transaction.Status.RETURNED).count(); }

    public double getTotalFinesCollected() {
        return transactionList.stream()
            .filter(t -> t.getStatus() == Transaction.Status.RETURNED)
            .mapToDouble(Transaction::getFineAmount)
            .sum();
    }

    /** Most borrowed books (top 5) */
    public List<Book> getMostBorrowedBooks() {
        List<Book> sorted = new ArrayList<>(bookList);
        sorted.sort((a, b) -> Integer.compare(b.getIssuedCount(), a.getIssuedCount()));
        return sorted.stream().limit(5).collect(Collectors.toList());
    }

    // ── SAVE ALL ──────────────────────────────────────
    public void saveAll() {
        FileManager.saveList(FileManager.BOOKS_FILE, bookList);
        FileManager.saveList(FileManager.MEMBERS_FILE, memberList);
        FileManager.saveList(FileManager.TRANSACTIONS_FILE, transactionList);
        FileManager.saveCounters(counters);
    }

    // ── SEED DATA ─────────────────────────────────────
    private void seedDemoData() {
        // Books
        String[] ids     = {"BK0001","BK0002","BK0003","BK0004","BK0005","BK0006"};
        String[] titles  = {"Clean Code","The Pragmatic Programmer","Head First Java",
                            "Introduction to Algorithms","Design Patterns","You Don't Know JS"};
        String[] authors = {"Robert C. Martin","Andrew Hunt & David Thomas","Kathy Sierra",
                            "Cormen et al.","Gang of Four","Kyle Simpson"};
        String[] genres  = {"Programming","Programming","Java","Algorithms","Design","JavaScript"};
        int[]    copies  = {3, 2, 4, 2, 3, 2};

        counters.put("book", 6);
        for (int i = 0; i < ids.length; i++) {
            Book b = new Book(ids[i], titles[i], authors[i], genres[i], copies[i]);
            bookMap.put(ids[i], b);
            bookList.add(b);
        }

        // Students
        StudentMember s1 = new StudentMember("STU0001", "Ahmed Ali",    "ahmed@numl.edu.pk",  "0312-1234567", "Computer Science");
        StudentMember s2 = new StudentMember("STU0002", "Fatima Noor",  "fatima@numl.edu.pk", "0321-2345678", "Software Engineering");
        FacultyMember f1 = new FacultyMember("FAC0001", "Dr. Sara Khan","sara@numl.edu.pk",   "0333-3456789", "Assistant Professor");

        counters.put("member_Student", 2);
        counters.put("member_Faculty", 1);
        counters.put("txn", 0);

        for (Member m : new Member[]{s1, s2, f1}) {
            memberMap.put(m.getMemberId(), m);
            memberList.add(m);
        }

        saveAll();
    }
}
