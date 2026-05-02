package library.ui;

import library.model.Book;
import library.service.LibraryService;
import library.util.UIConstants;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class BooksPanel extends JPanel {

    private final LibraryService service;
    private DefaultTableModel tableModel;
    private JTable table;
    private JTextField searchField;

    public BooksPanel(LibraryService service) {
        this.service = service;
        setBackground(UIConstants.BG_DARK);
        setLayout(new BorderLayout(0, 16));
        setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));
        build();
    }

    private void build() {
        // ── Header ────────────────────────────────────
        JPanel header = new JPanel(new BorderLayout(12, 0));
        header.setOpaque(false);

        JLabel title = new JLabel("Books");
        title.setFont(UIConstants.FONT_TITLE);
        title.setForeground(UIConstants.TEXT_PRIMARY);
        header.add(title, BorderLayout.WEST);

        JPanel headerRight = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        headerRight.setOpaque(false);

        searchField = StyledComponents.styledField("Search by title, author, genre…");
        searchField.setPreferredSize(new Dimension(260, 34));

        JButton btnSearch  = StyledComponents.primaryButton("Search");
        JButton btnAll     = StyledComponents.ghostButton("Show All");
        JButton btnByTitle = StyledComponents.ghostButton("Sort: Title");
        JButton btnByAuthor= StyledComponents.ghostButton("Sort: Author");
        JButton btnAdd     = StyledComponents.successButton("+ Add Book");
        JButton btnDelete  = StyledComponents.dangerButton("Delete");

        headerRight.add(searchField);
        headerRight.add(btnSearch);
        headerRight.add(btnAll);
        headerRight.add(btnByTitle);
        headerRight.add(btnByAuthor);
        headerRight.add(btnAdd);
        headerRight.add(btnDelete);

        header.add(headerRight, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        // ── Table ─────────────────────────────────────
        String[] cols = {"Book ID", "Title", "Author", "Genre", "Available", "Total", "Times Issued"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        StyledComponents.styleTable(table);
        table.getColumnModel().getColumn(0).setPreferredWidth(80);
        table.getColumnModel().getColumn(1).setPreferredWidth(220);
        table.getColumnModel().getColumn(2).setPreferredWidth(160);

        JScrollPane sp = StyledComponents.styledScrollPane(table);
        add(sp, BorderLayout.CENTER);

        // ── Button actions ────────────────────────────
        btnSearch.addActionListener(e -> {
            String q = searchField.getText().trim();
            if (!q.isEmpty() && !q.equals("Search by title, author, genre…"))
                loadBooks(service.searchBooks(q));
        });
        searchField.addActionListener(e -> btnSearch.doClick());

        btnAll.addActionListener(e    -> loadBooks(service.getAllBooks()));
        btnByTitle.addActionListener(e -> loadBooks(service.getBooksSortedByTitle()));
        btnByAuthor.addActionListener(e -> loadBooks(service.getBooksSortedByAuthor()));
        btnAdd.addActionListener(e    -> showAddDialog());
        btnDelete.addActionListener(e -> deleteSelected());

        refresh();
    }

    private void loadBooks(List<Book> books) {
        tableModel.setRowCount(0);
        for (Book b : books) {
            tableModel.addRow(new Object[]{
                b.getBookId(), b.getTitle(), b.getAuthor(),
                b.getGenre(), b.getAvailableCopies(), b.getTotalCopies(), b.getIssuedCount()
            });
        }
    }

    public void refresh() { loadBooks(service.getAllBooks()); }

    private void showAddDialog() {
        JDialog dlg = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Add New Book", true);
        dlg.setSize(420, 380);
        dlg.setLocationRelativeTo(this);
        dlg.getContentPane().setBackground(UIConstants.BG_CARD);
        dlg.setLayout(new BorderLayout());

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(UIConstants.BG_CARD);
        form.setBorder(BorderFactory.createEmptyBorder(20, 24, 10, 24));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(6, 0, 6, 0);
        gbc.weightx = 1.0;

        JTextField fTitle  = StyledComponents.styledField("");
        JTextField fAuthor = StyledComponents.styledField("");
        JTextField fGenre  = StyledComponents.styledField("");
        JTextField fCopies = StyledComponents.styledField("");

        String[][] fields = {{"Title *", null}, {"Author *", null}, {"Genre", null}, {"Total Copies *", null}};
        JTextField[] inputs = {fTitle, fAuthor, fGenre, fCopies};

        for (int i = 0; i < inputs.length; i++) {
            gbc.gridy = i * 2; gbc.gridx = 0;
            form.add(StyledComponents.formLabel(fields[i][0]), gbc);
            gbc.gridy = i * 2 + 1;
            form.add(inputs[i], gbc);
        }

        dlg.add(form, BorderLayout.CENTER);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        btnPanel.setBackground(UIConstants.BG_CARD);
        JButton btnSave   = StyledComponents.primaryButton("Add Book");
        JButton btnCancel = StyledComponents.ghostButton("Cancel");
        btnPanel.add(btnCancel);
        btnPanel.add(btnSave);
        dlg.add(btnPanel, BorderLayout.SOUTH);

        btnCancel.addActionListener(e -> dlg.dispose());
        btnSave.addActionListener(e -> {
            String title = fTitle.getText().trim(), author = fAuthor.getText().trim();
            String genre = fGenre.getText().trim(); String copiesStr = fCopies.getText().trim();
            if (title.isEmpty() || author.isEmpty() || copiesStr.isEmpty()) {
                JOptionPane.showMessageDialog(dlg, "Title, Author, and Copies are required.", "Validation", JOptionPane.WARNING_MESSAGE);
                return;
            }
            int copies;
            try { copies = Integer.parseInt(copiesStr); if (copies < 1) throw new NumberFormatException(); }
            catch (NumberFormatException ex) { JOptionPane.showMessageDialog(dlg, "Copies must be a positive number.", "Validation", JOptionPane.WARNING_MESSAGE); return; }

            String id = service.generateBookId();
            Book book = new Book(id, title, author, genre.isEmpty() ? "General" : genre, copies);
            service.addBook(book);
            refresh();
            dlg.dispose();
            JOptionPane.showMessageDialog(this, "Book added! ID: " + id, "Success", JOptionPane.INFORMATION_MESSAGE);
        });
        dlg.setVisible(true);
    }

    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Please select a book to delete.", "No Selection", JOptionPane.WARNING_MESSAGE); return; }
        String bookId = (String) tableModel.getValueAt(row, 0);
        String title  = (String) tableModel.getValueAt(row, 1);
        int avail     = (int)    tableModel.getValueAt(row, 4);
        int total     = (int)    tableModel.getValueAt(row, 5);

        if (avail < total) { JOptionPane.showMessageDialog(this, "Cannot delete: some copies are currently issued.", "Cannot Delete", JOptionPane.ERROR_MESSAGE); return; }
        int confirm = JOptionPane.showConfirmDialog(this, "Delete \"" + title + "\"?", "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm == JOptionPane.YES_OPTION) { service.deleteBook(bookId); refresh(); }
    }
}
