package library.ui;

import library.model.Transaction;
import library.service.LibraryService;
import library.util.UIConstants;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class TransactionsPanel extends JPanel {

    private final LibraryService service;
    private DefaultTableModel tableModel;
    private JTable table;

    public TransactionsPanel(LibraryService service) {
        this.service = service;
        setBackground(UIConstants.BG_DARK);
        setLayout(new BorderLayout(0, 16));
        setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));
        build();
    }

    private void build() {
        // ── Header ────────────────────────────────────
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JLabel title = new JLabel("Transaction History");
        title.setFont(UIConstants.FONT_TITLE);
        title.setForeground(UIConstants.TEXT_PRIMARY);
        header.add(title, BorderLayout.WEST);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        JButton btnAll      = StyledComponents.ghostButton("All");
        JButton btnActive   = StyledComponents.ghostButton("Active");
        JButton btnOverdue  = StyledComponents.dangerButton("Overdue");
        JButton btnReturned = StyledComponents.ghostButton("Returned");
        actions.add(btnAll); actions.add(btnActive); actions.add(btnOverdue); actions.add(btnReturned);
        header.add(actions, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        // ── Table ─────────────────────────────────────
        String[] cols = {"Txn ID", "Member", "Book Title", "Issue Date", "Due Date", "Return Date", "Status", "Fine (Rs.)"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        StyledComponents.styleTable(table);
        table.getColumnModel().getColumn(2).setPreferredWidth(200);
        add(StyledComponents.styledScrollPane(table), BorderLayout.CENTER);

        // Summary bar
        JPanel summary = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 6));
        summary.setBackground(UIConstants.BG_PANEL);
        summary.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, UIConstants.BORDER));

        JLabel lblFines = new JLabel("Total fines collected: Rs. " + String.format("%.0f", service.getTotalFinesCollected()));
        lblFines.setFont(UIConstants.FONT_SMALL);
        lblFines.setForeground(UIConstants.TEXT_SECONDARY);
        summary.add(lblFines);
        add(summary, BorderLayout.SOUTH);

        // ── Actions ───────────────────────────────────
        btnAll.addActionListener(e      -> loadTxns(service.getAllTransactions()));
        btnActive.addActionListener(e   -> loadTxns(service.getActiveTransactions()));
        btnOverdue.addActionListener(e  -> loadTxns(service.getOverdueTransactions()));
        btnReturned.addActionListener(e -> loadTxns(service.getAllTransactions().stream()
            .filter(t -> t.getStatus() == Transaction.Status.RETURNED)
            .collect(java.util.stream.Collectors.toList())));

        refresh();
    }

    private void loadTxns(List<Transaction> list) {
        tableModel.setRowCount(0);
        for (Transaction t : list) {
            tableModel.addRow(new Object[]{
                t.getTransactionId(),
                t.getMemberName(),
                t.getBookTitle(),
                t.getIssueDate(),
                t.getDueDate(),
                t.getReturnDate() != null ? t.getReturnDate() : "—",
                t.getStatus(),
                t.getFineAmount() > 0 ? String.format("%.0f", t.getFineAmount()) : "—"
            });
        }
    }

    public void refresh() { loadTxns(service.getAllTransactions()); }
}
