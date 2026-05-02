package library.ui;

import library.model.*;
import library.service.LibraryService;
import library.util.UIConstants;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class IssueReturnPanel extends JPanel {

    private final LibraryService service;
    private DefaultTableModel activeModel;
    private JTable activeTable;

    public IssueReturnPanel(LibraryService service) {
        this.service = service;
        setBackground(UIConstants.BG_DARK);
        setLayout(new BorderLayout(0, 20));
        setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));
        build();
    }

    private void build() {
        JLabel title = new JLabel("Issue & Return Books");
        title.setFont(UIConstants.FONT_TITLE);
        title.setForeground(UIConstants.TEXT_PRIMARY);
        add(title, BorderLayout.NORTH);

        JPanel center = new JPanel(new GridLayout(1, 2, 20, 0));
        center.setOpaque(false);

        center.add(buildIssueCard());
        center.add(buildReturnCard());
        add(center, BorderLayout.CENTER);

        // ── Active loans table ────────────────────────
        JPanel bottom = new JPanel(new BorderLayout(0, 10));
        bottom.setOpaque(false);

        JLabel lbl = StyledComponents.heading("Currently Issued Books");
        lbl.setForeground(UIConstants.TEXT_PRIMARY);
        bottom.add(lbl, BorderLayout.NORTH);

        String[] cols = {"Txn ID", "Member ID", "Member Name", "Book Title", "Issue Date", "Due Date", "Days Left", "Fine So Far"};
        activeModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        activeTable = new JTable(activeModel);
        StyledComponents.styleTable(activeTable);

        JScrollPane sp = StyledComponents.styledScrollPane(activeTable);
        sp.setPreferredSize(new Dimension(0, 180));
        bottom.add(sp, BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);

        refresh();
    }

    private JPanel buildIssueCard() {
        RoundedPanel card = new RoundedPanel(UIConstants.CARD_RADIUS, UIConstants.BG_CARD, UIConstants.BORDER);
        card.setLayout(new BorderLayout());
        card.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel heading = StyledComponents.heading("📤  Issue Book");
        heading.setForeground(UIConstants.SUCCESS);
        heading.setBorder(BorderFactory.createEmptyBorder(0, 0, 16, 0));

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1.0; gbc.insets = new Insets(5, 0, 5, 0);

        JTextField fMember = StyledComponents.styledField("Member ID (e.g. STU0001)");
        JTextField fBook   = StyledComponents.styledField("Book ID (e.g. BK0001)");

        gbc.gridy = 0; form.add(StyledComponents.formLabel("Member ID *"), gbc);
        gbc.gridy = 1; form.add(fMember, gbc);
        gbc.gridy = 2; form.add(StyledComponents.formLabel("Book ID *"), gbc);
        gbc.gridy = 3; form.add(fBook, gbc);

        JButton btnIssue = StyledComponents.successButton("Issue Book →");
        btnIssue.setPreferredSize(new Dimension(Integer.MAX_VALUE, 38));
        gbc.gridy = 4; gbc.insets = new Insets(14, 0, 0, 0);
        form.add(btnIssue, gbc);

        // Member info preview
        JLabel lblPreview = new JLabel(" ");
        lblPreview.setFont(UIConstants.FONT_SMALL);
        lblPreview.setForeground(UIConstants.TEXT_SECONDARY);
        gbc.gridy = 5; gbc.insets = new Insets(6, 0, 0, 0);
        form.add(lblPreview, gbc);

        fMember.addActionListener(e -> {
            Member m = service.findMember(fMember.getText().trim().toUpperCase());
            lblPreview.setText(m != null ? "✓ " + m.getName() + " (" + m.getMemberType() + ")" : "Member not found");
            lblPreview.setForeground(m != null ? UIConstants.SUCCESS : UIConstants.DANGER);
        });

        btnIssue.addActionListener(e -> {
            String mid = fMember.getText().trim().toUpperCase();
            String bid = fBook.getText().trim().toUpperCase();
            if (mid.isEmpty() || bid.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Both Member ID and Book ID are required.", "Validation", JOptionPane.WARNING_MESSAGE);
                return;
            }
            String error = service.issueBook(mid, bid);
            if (error == null) {
                Book book = service.findBook(bid);
                JOptionPane.showMessageDialog(this,
                    "✓ Book issued successfully!\n\n" +
                    "Book: " + (book != null ? book.getTitle() : bid) + "\n" +
                    "Due in: 14 days",
                    "Issued", JOptionPane.INFORMATION_MESSAGE);
                fMember.setText(""); fBook.setText(""); lblPreview.setText(" ");
                refresh();
            } else {
                JOptionPane.showMessageDialog(this, error, "Cannot Issue", JOptionPane.ERROR_MESSAGE);
            }
        });

        card.add(heading, BorderLayout.NORTH);
        card.add(form, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildReturnCard() {
        RoundedPanel card = new RoundedPanel(UIConstants.CARD_RADIUS, UIConstants.BG_CARD, UIConstants.BORDER);
        card.setLayout(new BorderLayout());
        card.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel heading = StyledComponents.heading("📥  Return Book");
        heading.setForeground(UIConstants.INFO);
        heading.setBorder(BorderFactory.createEmptyBorder(0, 0, 16, 0));

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1.0; gbc.insets = new Insets(5, 0, 5, 0);

        JTextField fTxn = StyledComponents.styledField("Transaction ID (e.g. TXN000001)");

        gbc.gridy = 0; form.add(StyledComponents.formLabel("Transaction ID *"), gbc);
        gbc.gridy = 1; form.add(fTxn, gbc);

        // Fine preview
        JLabel lblFine = new JLabel(" ");
        lblFine.setFont(UIConstants.FONT_BODY);
        lblFine.setForeground(UIConstants.WARNING);
        gbc.gridy = 2; gbc.insets = new Insets(10, 0, 0, 0);
        form.add(lblFine, gbc);

        fTxn.addActionListener(e -> previewFine(fTxn.getText().trim().toUpperCase(), lblFine));

        JButton btnPreview = StyledComponents.ghostButton("Preview Fine");
        JButton btnReturn  = StyledComponents.primaryButton("Process Return →");

        btnPreview.addActionListener(e -> previewFine(fTxn.getText().trim().toUpperCase(), lblFine));
        btnReturn.addActionListener(e -> {
            String txnId = fTxn.getText().trim().toUpperCase();
            if (txnId.isEmpty()) { JOptionPane.showMessageDialog(this, "Enter Transaction ID.", "Validation", JOptionPane.WARNING_MESSAGE); return; }
            Transaction txn = service.returnBook(txnId);
            if (txn == null) {
                JOptionPane.showMessageDialog(this, "Transaction not found or already returned.", "Error", JOptionPane.ERROR_MESSAGE);
            } else {
                String msg = "✓ Book returned: " + txn.getBookTitle() + "\n" +
                    "Member: " + txn.getMemberName() + "\n";
                if (txn.getFineAmount() > 0)
                    msg += "⚠ Fine Collected: Rs. " + String.format("%.0f", txn.getFineAmount()) + " (" + txn.getDaysOverdue() + " days overdue)";
                else
                    msg += "No fine — returned on time!";
                JOptionPane.showMessageDialog(this, msg, "Return Processed", JOptionPane.INFORMATION_MESSAGE);
                fTxn.setText(""); lblFine.setText(" ");
                refresh();
            }
        });

        JPanel btnRow = new JPanel(new GridLayout(1, 2, 8, 0));
        btnRow.setOpaque(false);
        btnRow.add(btnPreview); btnRow.add(btnReturn);
        gbc.gridy = 3; gbc.insets = new Insets(14, 0, 0, 0);
        form.add(btnRow, gbc);

        card.add(heading, BorderLayout.NORTH);
        card.add(form, BorderLayout.CENTER);
        return card;
    }

    private void previewFine(String txnId, JLabel lblFine) {
        // Find active transaction matching id
        service.getAllTransactions().stream()
            .filter(t -> t.getTransactionId().equals(txnId) && t.getStatus() == Transaction.Status.ISSUED)
            .findFirst()
            .ifPresentOrElse(t -> {
                double fine = t.calculateFine();
                if (fine > 0)
                    lblFine.setText("⚠ Fine: Rs. " + String.format("%.0f", fine) + " (" + t.getDaysOverdue() + " days overdue)");
                else
                    lblFine.setText("✓ No fine — still within due date.");
            }, () -> lblFine.setText("Transaction not found or already returned."));
    }

    public void refresh() {
        activeModel.setRowCount(0);
        for (Transaction t : service.getActiveTransactions()) {
            long daysLeft = t.getDaysUntilDue();
            double fine   = t.calculateFine();
            activeModel.addRow(new Object[]{
                t.getTransactionId(), t.getMemberId(), t.getMemberName(),
                t.getBookTitle(), t.getIssueDate(), t.getDueDate(),
                daysLeft >= 0 ? daysLeft + "d" : "OVERDUE",
                fine > 0 ? "Rs. " + String.format("%.0f", fine) : "—"
            });
        }
    }
}
