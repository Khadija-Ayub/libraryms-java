package library.model;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Represents a book issue/return transaction.
 * Contains fine calculation logic.
 */
public class Transaction implements Serializable {

    private static final long serialVersionUID = 1L;

    public enum Status { ISSUED, RETURNED, OVERDUE }

    // ── Fields ────────────────────────────────────────
    private String      transactionId;
    private String      memberId;
    private String      memberName;
    private String      bookId;
    private String      bookTitle;
    private LocalDate   issueDate;
    private LocalDate   dueDate;
    private LocalDate   returnDate;
    private Status      status;
    private double      fineAmount;
    private double      finePerDay;

    private static final int DUE_DAYS = 14; // 2-week loan period

    // ── Constructor ───────────────────────────────────
    public Transaction(String transactionId, Member member, Book book) {
        this.transactionId = transactionId;
        this.memberId      = member.getMemberId();
        this.memberName    = member.getName();
        this.bookId        = book.getBookId();
        this.bookTitle     = book.getTitle();
        this.issueDate     = LocalDate.now();
        this.dueDate       = LocalDate.now().plusDays(DUE_DAYS);
        this.status        = Status.ISSUED;
        this.fineAmount    = 0.0;
        this.finePerDay    = member.getFinePerDay();
    }

    // ── Fine calculation ──────────────────────────────
    public double calculateFine() {
        if (status == Status.RETURNED && returnDate != null) {
            long overdueDays = ChronoUnit.DAYS.between(dueDate, returnDate);
            return overdueDays > 0 ? overdueDays * finePerDay : 0;
        }
        // Still issued — calculate current overdue
        long overdueDays = ChronoUnit.DAYS.between(dueDate, LocalDate.now());
        return overdueDays > 0 ? overdueDays * finePerDay : 0;
    }

    public long getDaysOverdue() {
        LocalDate checkDate = (returnDate != null) ? returnDate : LocalDate.now();
        long days = ChronoUnit.DAYS.between(dueDate, checkDate);
        return Math.max(0, days);
    }

    public boolean isOverdue() {
        if (status == Status.RETURNED) return false;
        return LocalDate.now().isAfter(dueDate);
    }

    public long getDaysUntilDue() {
        return ChronoUnit.DAYS.between(LocalDate.now(), dueDate);
    }

    // ── Return action ─────────────────────────────────
    public void markReturned() {
        this.returnDate = LocalDate.now();
        this.fineAmount = calculateFine();
        this.status     = Status.RETURNED;
    }

    // ── Getters ───────────────────────────────────────
    public String    getTransactionId() { return transactionId; }
    public String    getMemberId()      { return memberId; }
    public String    getMemberName()    { return memberName; }
    public String    getBookId()        { return bookId; }
    public String    getBookTitle()     { return bookTitle; }
    public LocalDate getIssueDate()     { return issueDate; }
    public LocalDate getDueDate()       { return dueDate; }
    public LocalDate getReturnDate()    { return returnDate; }
    public Status    getStatus()        { return status; }
    public double    getFineAmount()    { return fineAmount; }
    public double    getFinePerDay()    { return finePerDay; }

    public void setStatus(Status status) { this.status = status; }

    @Override
    public String toString() {
        return String.format("TXN[%s] %s borrowed '%s' on %s | Due: %s | Status: %s | Fine: Rs.%.0f",
            transactionId, memberName, bookTitle, issueDate, dueDate, status, fineAmount);
    }
}
