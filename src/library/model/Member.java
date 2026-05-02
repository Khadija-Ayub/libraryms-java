package library.model;

import java.io.Serializable;

/**
 * Abstract base class for library members.
 * Demonstrates: Abstract class, Encapsulation, Inheritance base
 */
public abstract class Member implements Serializable {

    private static final long serialVersionUID = 1L;

    // ── Fields ────────────────────────────────────────
    protected String memberId;
    protected String name;
    protected String email;
    protected String phone;
    protected int    maxBooksAllowed;   // varies by member type

    // ── Constructor ───────────────────────────────────
    public Member(String memberId, String name, String email, String phone) {
        this.memberId = memberId;
        this.name     = name;
        this.email    = email;
        this.phone    = phone;
    }

    // ── Abstract methods (polymorphism) ───────────────
    public abstract String getMemberType();
    public abstract double getFinePerDay();

    // ── Common logic ──────────────────────────────────
    public int getMaxBooksAllowed() { return maxBooksAllowed; }

    @Override
    public String toString() {
        return String.format("[%s] %s (%s) | %s | Max books: %d",
            memberId, name, getMemberType(), email, maxBooksAllowed);
    }

    // ── Getters & Setters ─────────────────────────────
    public String getMemberId()  { return memberId; }
    public String getName()      { return name; }
    public String getEmail()     { return email; }
    public String getPhone()     { return phone; }

    public void setName(String name)   { this.name = name; }
    public void setEmail(String email) { this.email = email; }
    public void setPhone(String phone) { this.phone = phone; }
}
