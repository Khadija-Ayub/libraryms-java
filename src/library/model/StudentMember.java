package library.model;

/**
 * Student member — can borrow up to 3 books, Rs.5/day fine.
 * Demonstrates: Inheritance, method overriding (Polymorphism)
 */
public class StudentMember extends Member {

    private static final long serialVersionUID = 1L;
    private String department;

    public StudentMember(String memberId, String name, String email, String phone, String department) {
        super(memberId, name, email, phone);
        this.department      = department;
        this.maxBooksAllowed = 3;
    }

    @Override
    public String getMemberType()  { return "Student"; }

    @Override
    public double getFinePerDay()  { return 5.0; }  // Rs. 5 per day

    public String getDepartment()  { return department; }
    public void setDepartment(String d) { this.department = d; }

    @Override
    public String toString() {
        return super.toString() + " | Dept: " + department;
    }
}
