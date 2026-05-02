package library.model;

/**
 * Faculty member — can borrow up to 7 books, Rs.10/day fine.
 * Demonstrates: Inheritance, Polymorphism
 */
public class FacultyMember extends Member {

    private static final long serialVersionUID = 1L;
    private String designation;

    public FacultyMember(String memberId, String name, String email, String phone, String designation) {
        super(memberId, name, email, phone);
        this.designation     = designation;
        this.maxBooksAllowed = 7;
    }

    @Override
    public String getMemberType() { return "Faculty"; }

    @Override
    public double getFinePerDay() { return 10.0; }  // Rs. 10 per day

    public String getDesignation()            { return designation; }
    public void setDesignation(String d)      { this.designation = d; }

    @Override
    public String toString() {
        return super.toString() + " | Designation: " + designation;
    }
}
