package library.ui;

import library.model.*;
import library.service.LibraryService;
import library.util.UIConstants;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class MembersPanel extends JPanel {

    private final LibraryService service;
    private DefaultTableModel tableModel;
    private JTable table;

    public MembersPanel(LibraryService service) {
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

        JLabel title = new JLabel("Members");
        title.setFont(UIConstants.FONT_TITLE);
        title.setForeground(UIConstants.TEXT_PRIMARY);
        header.add(title, BorderLayout.WEST);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        JButton btnAdd    = StyledComponents.successButton("+ Add Member");
        JButton btnDelete = StyledComponents.dangerButton("Delete");
        JButton btnView   = StyledComponents.ghostButton("View History");
        actions.add(btnView); actions.add(btnAdd); actions.add(btnDelete);
        header.add(actions, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        // ── Table ─────────────────────────────────────
        String[] cols = {"Member ID", "Name", "Type", "Email", "Phone", "Extra Info", "Max Books"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        StyledComponents.styleTable(table);
        table.getColumnModel().getColumn(1).setPreferredWidth(160);
        table.getColumnModel().getColumn(3).setPreferredWidth(180);
        add(StyledComponents.styledScrollPane(table), BorderLayout.CENTER);

        // ── Actions ───────────────────────────────────
        btnAdd.addActionListener(e    -> showAddDialog());
        btnDelete.addActionListener(e -> deleteSelected());
        btnView.addActionListener(e   -> showHistory());
        refresh();
    }

    public void refresh() {
        tableModel.setRowCount(0);
        for (Member m : service.getAllMembers()) {
            String extra = (m instanceof StudentMember)
                ? ((StudentMember) m).getDepartment()
                : ((FacultyMember) m).getDesignation();
            tableModel.addRow(new Object[]{
                m.getMemberId(), m.getName(), m.getMemberType(),
                m.getEmail(), m.getPhone(), extra, m.getMaxBooksAllowed()
            });
        }
    }

    private void showAddDialog() {
        JDialog dlg = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Add Member", true);
        dlg.setSize(440, 440);
        dlg.setLocationRelativeTo(this);
        dlg.getContentPane().setBackground(UIConstants.BG_CARD);
        dlg.setLayout(new BorderLayout());

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(UIConstants.BG_CARD);
        form.setBorder(BorderFactory.createEmptyBorder(20, 24, 10, 24));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1.0;
        gbc.insets = new Insets(5, 0, 5, 0);

        JComboBox<String> cboType  = StyledComponents.styledCombo("Student", "Faculty");
        JTextField fName   = StyledComponents.styledField("");
        JTextField fEmail  = StyledComponents.styledField("");
        JTextField fPhone  = StyledComponents.styledField("");
        JTextField fExtra  = StyledComponents.styledField("Department / Designation");
        JLabel     lblExtra= StyledComponents.formLabel("Department *");

        cboType.addActionListener(e -> {
            boolean student = cboType.getSelectedItem().equals("Student");
            lblExtra.setText(student ? "Department *" : "Designation *");
        });

        Object[][] rows = {
            {"Member Type", cboType},{"Name *", fName},{"Email *", fEmail},
            {"Phone", fPhone},{lblExtra.getText(), fExtra}
        };

        int i = 0;
        for (Object[] row : rows) {
            gbc.gridy = i++; form.add(StyledComponents.formLabel(row[0].toString()), gbc);
            gbc.gridy = i++; form.add((Component) row[1], gbc);
        }

        dlg.add(form, BorderLayout.CENTER);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        btnPanel.setBackground(UIConstants.BG_CARD);
        JButton btnSave = StyledComponents.primaryButton("Add Member");
        JButton btnCancel = StyledComponents.ghostButton("Cancel");
        btnPanel.add(btnCancel); btnPanel.add(btnSave);
        dlg.add(btnPanel, BorderLayout.SOUTH);

        btnCancel.addActionListener(e -> dlg.dispose());
        btnSave.addActionListener(e -> {
            String name = fName.getText().trim(), email = fEmail.getText().trim();
            String phone = fPhone.getText().trim(), extra = fExtra.getText().trim();
            String type = (String) cboType.getSelectedItem();

            if (name.isEmpty() || email.isEmpty() || extra.isEmpty()) {
                JOptionPane.showMessageDialog(dlg, "Name, Email, and " + (type.equals("Student") ? "Department" : "Designation") + " are required.", "Validation", JOptionPane.WARNING_MESSAGE);
                return;
            }
            Member member = type.equals("Student")
                ? new StudentMember(service.generateMemberId("Student"), name, email, phone, extra)
                : new FacultyMember(service.generateMemberId("Faculty"), name, email, phone, extra);
            service.addMember(member);
            refresh(); dlg.dispose();
            JOptionPane.showMessageDialog(this, "Member added! ID: " + member.getMemberId(), "Success", JOptionPane.INFORMATION_MESSAGE);
        });
        dlg.setVisible(true);
    }

    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Select a member first.", "No Selection", JOptionPane.WARNING_MESSAGE); return; }
        String id = (String) tableModel.getValueAt(row, 0);
        String name = (String) tableModel.getValueAt(row, 1);
        int confirm = JOptionPane.showConfirmDialog(this, "Delete member \"" + name + "\"?", "Confirm", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm == JOptionPane.YES_OPTION) {
            boolean ok = service.deleteMember(id);
            if (!ok) JOptionPane.showMessageDialog(this, "Cannot delete: member has active loans.", "Error", JOptionPane.ERROR_MESSAGE);
            else refresh();
        }
    }

    private void showHistory() {
        int row = table.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Select a member first.", "No Selection", JOptionPane.WARNING_MESSAGE); return; }
        String id = (String) tableModel.getValueAt(row, 0);
        String name = (String) tableModel.getValueAt(row, 1);

        JDialog dlg = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "History — " + name, true);
        dlg.setSize(720, 380); dlg.setLocationRelativeTo(this);
        dlg.getContentPane().setBackground(UIConstants.BG_CARD);

        String[] cols = {"Txn ID","Book","Issue Date","Due Date","Return Date","Status","Fine (Rs.)"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) { @Override public boolean isCellEditable(int r,int c){return false;} };
        JTable t = new JTable(model); StyledComponents.styleTable(t);

        service.getTransactionsByMember(id).forEach(txn -> model.addRow(new Object[]{
            txn.getTransactionId(), txn.getBookTitle(), txn.getIssueDate(),
            txn.getDueDate(), txn.getReturnDate() != null ? txn.getReturnDate() : "—",
            txn.getStatus(), String.format("%.0f", txn.getFineAmount())
        }));

        dlg.add(StyledComponents.styledScrollPane(t));
        dlg.setVisible(true);
    }
}
