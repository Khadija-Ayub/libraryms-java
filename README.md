# 📚 LibraryMS — Java Swing Desktop Library Management System (OOP + File I/O Project)

> A full-featured GUI-based Library Management System built with Java Swing. Demonstrates core OOP principles (inheritance, encapsulation, polymorphism, abstraction), file I/O persistence, and data structures (HashMap + ArrayList) for efficient book and member management.

---

## 📸 Screenshots

📌 Screenshots will be available after first setup or in /screenshots folder.

| Dashboard | Books | Issue / Return | Transactions |
|---|---|---|---|
| ![Dashboard](screenshots/dashboard.png) | ![Books](screenshots/books.png) | ![Issue](screenshots/issue.png) | ![Transactions](screenshots/transactions.png) |

---

## 🎯 Project Purpose

This project was developed to demonstrate core Object-Oriented Programming concepts in a real-world application by simulating a library management system with persistent storage and interactive GUI.

## ✨ Features

### 📊 Dashboard
- ✅ Live stats — total books, members, active loans, overdue count
- ✅ Overdue alert banner when books are past due date
- ✅ Overdue books table with fine amounts

### 📚 Books
- ✅ Add, delete, and view all books
- ✅ Search by title, author, genre, or book ID
- ✅ Sort by title (uses `Comparable`) or author (uses `Comparator`)
- ✅ Track available copies and total issue count

### 👤 Members
- ✅ Two member types — **Student** (max 3 books, Rs.5/day fine) and **Faculty** (max 7 books, Rs.10/day fine)
- ✅ Add and delete members
- ✅ View full borrowing history per member
- ✅ Block deletion if member has active loans

### 🔄 Issue / Return
- ✅ Issue books with full validation (availability, limit, duplicate check)
- ✅ Return with automatic fine calculation
- ✅ Fine preview before processing return
- ✅ Active loans table with days remaining / overdue status

### 📋 Transactions
- ✅ Full transaction history
- ✅ Filter by All / Active / Overdue / Returned
- ✅ Total fines collected summary

### 💾 Persistence
- ✅ All data auto-saved to `data/` folder on every change and on app close
- ✅ Uses Java Object Serialization (File I/O)
- ✅ Data survives restarts — reloaded on next launch

---

## 🛠️ Tech Stack

| Technology | Usage |
|------------|-------|
| Java 17+ | Core language |
| Java Swing | GUI framework |
| OOP | Inheritance, Encapsulation, Polymorphism, Abstraction |
| Java Collections | `HashMap` (O(1) lookup), `ArrayList`, `Collections.sort()` |
| Java Streams | Filtering and searching with `stream().filter()` |
| File I/O | `ObjectOutputStream` / `ObjectInputStream` for persistence |
| `java.time` | `LocalDate` for issue/due/return date tracking |

---

## 🗂️ Project Structure

```
LibraryMS/
├── src/
│   └── library/
│       ├── Main.java                    ← Entry point (run this)
│       ├── model/
│       │   ├── Book.java                ← Book entity (Comparable)
│       │   ├── Member.java              ← Abstract base class
│       │   ├── StudentMember.java       ← Extends Member (Polymorphism)
│       │   ├── FacultyMember.java       ← Extends Member (Polymorphism)
│       │   └── Transaction.java         ← Issue/return record + fine calc
│       ├── service/
│       │   └── LibraryService.java      ← All business logic + data structures
│       ├── ui/
│       │   ├── MainFrame.java           ← Root JFrame + sidebar navigation
│       │   ├── DashboardPanel.java      ← Stats + overdue alerts
│       │   ├── BooksPanel.java          ← Book CRUD + search/sort
│       │   ├── MembersPanel.java        ← Member management
│       │   ├── IssueReturnPanel.java    ← Issue/return workflow
│       │   ├── TransactionsPanel.java   ← Full history
│       │   ├── RoundedPanel.java        ← Custom rounded card component
│       │   └── StyledComponents.java    ← UI factory (buttons, tables, fields)
│       └── util/
│           ├── FileManager.java         ← File I/O (save/load lists)
│           └── UIConstants.java         ← Design tokens (colours, fonts, sizes)
└── data/                                ← Auto-created on first run
    ├── books.dat
    ├── members.dat
    ├── transactions.dat
    └── counters.dat
```

---

## ⚙️ Setup in NetBeans

1. **Clone the repository**
   ```bash
   git clone https://github.com/YOUR_USERNAME/libraryms-java.git
   ```

2. **Open in NetBeans**
   - File → Open Project → select the `LibraryMS` folder

3. **Set the main class**
   - Right-click project → Properties → Run → Main Class → `library.Main`

4. **Run**
   - Press `F6` or click the green Run button

5. **Data folder**
   - A `data/` folder is created automatically in your project root on first run
   - Demo data (6 books, 3 members) is pre-loaded on first launch

---

## 🎯 OOP Concepts Demonstrated

| Concept | Where Used |
|---------|-----------|
| **Abstraction** | `Member` is abstract — you can't create a plain "Member", only Student or Faculty |
| **Inheritance** | `StudentMember` and `FacultyMember` both extend `Member` |
| **Polymorphism** | `getFinePerDay()` and `getMemberType()` behave differently per subclass |
| **Encapsulation** | All fields private, accessed via getters/setters |
| **Comparable** | `Book` implements `Comparable<Book>` for natural title-based sorting |
| **Generics** | `FileManager.saveList<T>()` works for any type |

---

## 🚀 Key Highlights

- Real-world CRUD system with persistent storage
- Clean layered architecture (UI, Service, Model, Utility)
- Fully object-oriented design (Inheritance + Polymorphism)
- File-based database simulation using Java serialization
- Responsive Java Swing GUI with modular components



## 🔮 Future Improvements

- Replace file storage with MySQL database
- Add login system with roles (Admin / Librarian)
- Export reports as PDF
- Improve UI using JavaFX or web-based frontend
- Add barcode-based book issuing system


## 🙋‍♀️ Author

**Khadija Ayub**
- GitHub: [@Khadija-Ayub](https://github.com/Khadija-Ayub)
- Email: khadijaayub19@gmail.com

---

## 📄 License

This project is for learning purpose.
