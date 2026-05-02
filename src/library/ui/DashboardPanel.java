package library.ui;

import library.model.Transaction;
import library.service.LibraryService;
import library.util.UIConstants;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * Dashboard panel — shows stats, overdue alerts, and recent activity.
 */
public class DashboardPanel extends JPanel {

    private final LibraryService service;

    // Stat labels (updated on refresh)
    private JLabel lblBooks, lblMembers, lblActive, lblOverdue;
    private DefaultTableModel overdueModel;
    private JLabel lblAlert;

    public DashboardPanel(LibraryService service) {
        this.service = service;
        setBackground(UIConstants.BG_DARK);
        setLayout(new BorderLayout(0, 20));
        setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));
        build();
    }

    private void build() {
        // ── Title ─────────────────────────────────────
        JLabel title = new JLabel("Dashboard");
        title.setFont(UIConstants.FONT_TITLE);
        title.setForeground(UIConstants.TEXT_PRIMARY);
        add(title, BorderLayout.NORTH);

        JPanel center = new JPanel();
        center.setOpaque(false);
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));

        center.add(Box.createVerticalStrut(16));

        // ── Overdue alert banner ───────────────────────
        lblAlert = new JLabel("", SwingConstants.CENTER);
        lblAlert.setFont(UIConstants.FONT_BODY);
        lblAlert.setForeground(UIConstants.WARNING);
        lblAlert.setOpaque(true);
        lblAlert.setBackground(new Color(245, 158, 11, 30));
        lblAlert.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(245, 158, 11, 80), 1, true),
            BorderFactory.createEmptyBorder(10, 16, 10, 16)
        ));
        lblAlert.setAlignmentX(Component.LEFT_ALIGNMENT);
        lblAlert.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        center.add(lblAlert);
        center.add(Box.createVerticalStrut(20));

        // ── Stat cards row ─────────────────────────────
        JPanel statsRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 0));
        statsRow.setOpaque(false);
        statsRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        lblBooks   = new JLabel("0"); lblMembers = new JLabel("0");
        lblActive  = new JLabel("0"); lblOverdue = new JLabel("0");

        statsRow.add(makeStatCard(lblBooks,   "Total Books",    UIConstants.ACCENT));
        statsRow.add(makeStatCard(lblMembers, "Members",        UIConstants.INFO));
        statsRow.add(makeStatCard(lblActive,  "Active Loans",   UIConstants.SUCCESS));
        statsRow.add(makeStatCard(lblOverdue, "Overdue",        UIConstants.DANGER));

        center.add(statsRow);
        center.add(Box.createVerticalStrut(24));

        // ── Overdue table ──────────────────────────────
        JLabel overdueTitle = StyledComponents.heading("⚠  Overdue Books");
        overdueTitle.setForeground(UIConstants.WARNING);
        overdueTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        center.add(overdueTitle);
        center.add(Box.createVerticalStrut(10));

        String[] cols = {"Transaction ID", "Member", "Book Title", "Due Date", "Days Overdue", "Fine (Rs.)"};
        overdueModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable overdueTable = new JTable(overdueModel);
        StyledComponents.styleTable(overdueTable);
        JScrollPane sp = StyledComponents.styledScrollPane(overdueTable);
        sp.setPreferredSize(new Dimension(0, 200));
        sp.setAlignmentX(Component.LEFT_ALIGNMENT);
        sp.setMaximumSize(new Dimension(Integer.MAX_VALUE, 220));
        center.add(sp);

        add(center, BorderLayout.CENTER);
        refresh();
    }

    private RoundedPanel makeStatCard(JLabel valueLbl, String label, Color accent) {
        RoundedPanel card = new RoundedPanel(UIConstants.CARD_RADIUS, UIConstants.BG_CARD, UIConstants.BORDER);
        card.setLayout(new GridBagLayout());
        card.setPreferredSize(new Dimension(160, 90));

        JPanel inner = new JPanel();
        inner.setOpaque(false);
        inner.setLayout(new BoxLayout(inner, BoxLayout.Y_AXIS));

        valueLbl.setFont(new Font("Segoe UI", Font.BOLD, 28));
        valueLbl.setForeground(accent);
        valueLbl.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblLabel = new JLabel(label);
        lblLabel.setFont(UIConstants.FONT_SMALL);
        lblLabel.setForeground(UIConstants.TEXT_SECONDARY);
        lblLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        inner.add(valueLbl);
        inner.add(Box.createVerticalStrut(3));
        inner.add(lblLabel);
        card.add(inner);
        return card;
    }

    /** Call this whenever data changes to refresh all displayed values */
    public void refresh() {
        lblBooks.setText(String.valueOf(service.getTotalBooks()));
        lblMembers.setText(String.valueOf(service.getTotalMembers()));
        lblActive.setText(String.valueOf(service.getActiveLoans()));
        lblOverdue.setText(String.valueOf(service.getOverdueCount()));

        int overdue = service.getOverdueCount();
        if (overdue > 0) {
            lblAlert.setText("⚠  " + overdue + " book" + (overdue > 1 ? "s are" : " is")
                + " overdue! Please follow up with members.");
            lblAlert.setVisible(true);
        } else {
            lblAlert.setVisible(false);
        }

        // Refresh overdue table
        overdueModel.setRowCount(0);
        List<Transaction> list = service.getOverdueTransactions();
        for (Transaction t : list) {
            overdueModel.addRow(new Object[]{
                t.getTransactionId(),
                t.getMemberName(),
                t.getBookTitle(),
                t.getDueDate().toString(),
                t.getDaysOverdue() + " days",
                String.format("Rs. %.0f", t.calculateFine())
            });
        }
    }
}
