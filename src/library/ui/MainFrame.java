package library.ui;

import library.service.LibraryService;
import library.util.UIConstants;

import javax.swing.*;
import java.awt.*;

/**
 * Root JFrame — sidebar navigation + content panel switcher.
 * All panels are created once and swapped via CardLayout.
 */
public class MainFrame extends JFrame {

    private final LibraryService service;
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentPanel   = new JPanel(cardLayout);

    // Panels
    private DashboardPanel   dashboardPanel;
    private BooksPanel       booksPanel;
    private MembersPanel     membersPanel;
    private IssueReturnPanel issueReturnPanel;
    private TransactionsPanel transactionsPanel;

    // Nav buttons
    private JButton activeNavBtn;

    public MainFrame() {
        this.service = new LibraryService();
        initFrame();
        buildUI();
        showPanel("dashboard");
    }

    private void initFrame() {
        setTitle("LibraryMS — Library Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 720);
        setMinimumSize(new Dimension(900, 600));
        setLocationRelativeTo(null);
        getContentPane().setBackground(UIConstants.BG_DARK);

        // Save on close
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override public void windowClosing(java.awt.event.WindowEvent e) {
                service.saveAll();
            }
        });
    }

    private void buildUI() {
        setLayout(new BorderLayout());

        // ── Sidebar ───────────────────────────────────
        JPanel sidebar = new JPanel();
        sidebar.setBackground(UIConstants.BG_PANEL);
        sidebar.setPreferredSize(new Dimension(UIConstants.SIDEBAR_W, 0));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, UIConstants.BORDER));

        // Logo
        JPanel logoArea = new JPanel(new BorderLayout());
        logoArea.setOpaque(false);
        logoArea.setMaximumSize(new Dimension(Integer.MAX_VALUE, 72));
        logoArea.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, UIConstants.BORDER),
            BorderFactory.createEmptyBorder(16, 20, 16, 20)
        ));
        JLabel appName = new JLabel("LibraryMS");
        appName.setFont(new Font("Segoe UI", Font.BOLD, 17));
        appName.setForeground(UIConstants.TEXT_PRIMARY);
        JLabel appSub = new JLabel("Management System");
        appSub.setFont(UIConstants.FONT_SMALL);
        appSub.setForeground(UIConstants.TEXT_MUTED);
        JPanel logoText = new JPanel(new GridLayout(2, 1, 0, 2));
        logoText.setOpaque(false);
        logoText.add(appName); logoText.add(appSub);
        logoArea.add(logoText, BorderLayout.CENTER);
        sidebar.add(logoArea);

        sidebar.add(Box.createVerticalStrut(12));

        // Nav items
        String[][] navItems = {
            {"dashboard",     "▦  Dashboard"},
            {"books",         "📚  Books"},
            {"members",       "👤  Members"},
            {"issue-return",  "🔄  Issue / Return"},
            {"transactions",  "📋  Transactions"},
        };

        for (String[] item : navItems) {
            JButton btn = navButton(item[1], item[0]);
            sidebar.add(btn);
            sidebar.add(Box.createVerticalStrut(2));
        }

        sidebar.add(Box.createVerticalGlue());

        // Version at bottom
        JLabel ver = new JLabel("  v1.0.0  |  NUML BSCS", SwingConstants.CENTER);
        ver.setFont(UIConstants.FONT_SMALL);
        ver.setForeground(UIConstants.TEXT_MUTED);
        ver.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        ver.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, UIConstants.BORDER));
        sidebar.add(ver);
        sidebar.add(Box.createVerticalStrut(10));

        add(sidebar, BorderLayout.WEST);

        // ── Content panels ────────────────────────────
        dashboardPanel    = new DashboardPanel(service);
        booksPanel        = new BooksPanel(service);
        membersPanel      = new MembersPanel(service);
        issueReturnPanel  = new IssueReturnPanel(service);
        transactionsPanel = new TransactionsPanel(service);

        contentPanel.setBackground(UIConstants.BG_DARK);
        contentPanel.add(dashboardPanel,    "dashboard");
        contentPanel.add(booksPanel,        "books");
        contentPanel.add(membersPanel,      "members");
        contentPanel.add(issueReturnPanel,  "issue-return");
        contentPanel.add(transactionsPanel, "transactions");

        add(contentPanel, BorderLayout.CENTER);
    }

    private JButton navButton(String label, String panelKey) {
        JButton btn = new JButton(label) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (getBackground() != UIConstants.BG_PANEL) {
                    g2.setColor(getBackground());
                    g2.fillRoundRect(6, 0, getWidth() - 12, getHeight(), 8, 8);
                }
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setFont(UIConstants.FONT_NAV);
        btn.setForeground(UIConstants.TEXT_SECONDARY);
        btn.setBackground(UIConstants.BG_PANEL);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setContentAreaFilled(false);
        btn.setOpaque(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        btn.setPreferredSize(new Dimension(UIConstants.SIDEBAR_W, 40));
        btn.setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 0));

        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseEntered(java.awt.event.MouseEvent e) {
                if (btn != activeNavBtn) {
                    btn.setBackground(UIConstants.ACCENT_SOFT);
                    btn.setForeground(UIConstants.TEXT_PRIMARY);
                    btn.repaint();
                }
            }
            @Override public void mouseExited(java.awt.event.MouseEvent e) {
                if (btn != activeNavBtn) {
                    btn.setBackground(UIConstants.BG_PANEL);
                    btn.setForeground(UIConstants.TEXT_SECONDARY);
                    btn.repaint();
                }
            }
        });

        btn.addActionListener(e -> showPanel(panelKey));
        return btn;
    }

    private void showPanel(String key) {
        cardLayout.show(contentPanel, key);

        // Refresh the shown panel
        switch (key) {
            case "dashboard"    -> dashboardPanel.refresh();
            case "books"        -> booksPanel.refresh();
            case "members"      -> membersPanel.refresh();
            case "issue-return" -> issueReturnPanel.refresh();
            case "transactions" -> transactionsPanel.refresh();
        }
    }
}
