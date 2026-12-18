package ui;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import model.*;
import service.LibraryService;

public class LibraryManagerGUI extends JFrame {
    private LibraryService service;
    private boolean isDarkMode = false;

    // UI Components
    private JPanel mainPanel, headerPanel, cardsPanel, leftPanel, rightPanel, footerPanel;
    private JLabel lblTitle, lblSubtitle, lblTotalVal, lblBorrowedVal, lblAlertVal, lblFooter;
    private JLabel lblDynamic1, lblDynamic2;
    private JComboBox<String> cmbCategory, cmbFilter;
    private JTextField txtId, txtTitle, txtAuthor, txtShelf, txtDynamic1, txtDynamic2, txtSearch;
    private JButton btnTheme, btnNewId, btnAdd, btnUpdate, btnDelete, btnClear;
    private JTable table;
    private DefaultTableModel tableModel;

    public LibraryManagerGUI() {
        service = new LibraryService();
        setTitle("LibVault - Library Book & Resource Manager");
        setSize(1200, 720);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        initComponents();
        applyTheme();
        refreshAll();
        generateId();
        setVisible(true);
    }

    private void initComponents() {
        mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBorder(new EmptyBorder(15, 20, 10, 20));

        // --- TOP HEADER & SUMMARY CARDS ---
        headerPanel = new JPanel(new BorderLayout(15, 10));
        JPanel titleBox = new JPanel(new GridLayout(2, 1));
        titleBox.setOpaque(false);
        lblTitle = new JLabel("LibVault");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 28));
        lblSubtitle = new JLabel("Library Book & Resource Manager");
        lblSubtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        titleBox.add(lblTitle);
        titleBox.add(lblSubtitle);

        cardsPanel = new JPanel(new GridLayout(1, 3, 15, 0));
        cardsPanel.setOpaque(false);
        lblTotalVal = new JLabel("0", SwingConstants.CENTER);
        lblBorrowedVal = new JLabel("0", SwingConstants.CENTER);
        lblAlertVal = new JLabel("0", SwingConstants.CENTER);

        cardsPanel.add(createStatCard("TOTAL RESOURCES", lblTotalVal, new Color(37, 99, 235)));
        cardsPanel.add(createStatCard("BORROWED BOOKS", lblBorrowedVal, new Color(217, 119, 6)));
        cardsPanel.add(createStatCard("LOW COPY ALERTS", lblAlertVal, new Color(220, 38, 38)));

        btnTheme = new JButton("Dark Mode");
        btnTheme.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnTheme.setFocusPainted(false);
        btnTheme.addActionListener(e -> {
            isDarkMode = !isDarkMode;
            btnTheme.setText(isDarkMode ? "Light Mode" : "Dark Mode");
            applyTheme();
        });

        JPanel rightTop = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        rightTop.setOpaque(false);
        rightTop.add(btnTheme);

        headerPanel.add(titleBox, BorderLayout.WEST);
        headerPanel.add(cardsPanel, BorderLayout.CENTER);
        headerPanel.add(rightTop, BorderLayout.EAST);
        mainPanel.add(headerPanel, BorderLayout.NORTH);

        // --- LEFT FORM PANEL ---
        leftPanel = new JPanel(new GridBagLayout());
        leftPanel.setPreferredSize(new Dimension(370, 0));
        leftPanel.setBorder(BorderFactory.createTitledBorder(null, "RESOURCE EDITOR", TitledBorder.LEFT, TitledBorder.TOP, new Font("Segoe UI", Font.BOLD, 13)));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(6, 10, 6, 10);
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;

        leftPanel.add(new JLabel("Resource Category:"), gbc);
        gbc.gridy++;
        cmbCategory = new JComboBox<>(new String[]{"Academic Book", "Reference Journal"});
        cmbCategory.addActionListener(e -> updateDynamicLabels());
        leftPanel.add(cmbCategory, gbc);

        gbc.gridy++;
        leftPanel.add(new JLabel("Auto-Generated Resource ID:"), gbc);
        gbc.gridy++;
        gbc.gridwidth = 1; gbc.weightx = 0.7;
        txtId = new JTextField();
        txtId.setEditable(false);
        txtId.setFont(new Font("Segoe UI", Font.BOLD, 13));
        leftPanel.add(txtId, gbc);

        gbc.gridx = 1; gbc.weightx = 0.3;
        btnNewId = new JButton("New ID");
        btnNewId.addActionListener(e -> generateId());
        leftPanel.add(btnNewId, gbc);

        gbc.gridx = 0; gbc.gridy++; gbc.gridwidth = 2; gbc.weightx = 1.0;
        leftPanel.add(new JLabel("Book / Journal Title:"), gbc);
        gbc.gridy++;
        txtTitle = new JTextField();
        leftPanel.add(txtTitle, gbc);

        gbc.gridy++;
        leftPanel.add(new JLabel("Author / Publisher Name:"), gbc);
        gbc.gridy++;
        txtAuthor = new JTextField();
        leftPanel.add(txtAuthor, gbc);

        gbc.gridy++;
        leftPanel.add(new JLabel("Shelf / Rack Location:"), gbc);
        gbc.gridy++;
        txtShelf = new JTextField();
        leftPanel.add(txtShelf, gbc);

        gbc.gridy++;
        lblDynamic1 = new JLabel("ISBN Number:");
        leftPanel.add(lblDynamic1, gbc);
        gbc.gridy++;
        txtDynamic1 = new JTextField();
        leftPanel.add(txtDynamic1, gbc);

        gbc.gridy++;
        lblDynamic2 = new JLabel("Borrower Name & ID (Leave blank if Available):");
        leftPanel.add(lblDynamic2, gbc);
        gbc.gridy++;
        txtDynamic2 = new JTextField();
        leftPanel.add(txtDynamic2, gbc);

        // Action Buttons
        JPanel btnGrid = new JPanel(new GridLayout(2, 2, 8, 8));
        btnGrid.setOpaque(false);
        btnAdd = new JButton("Add Resource");
        btnAdd.setBackground(new Color(37, 99, 235));
        btnAdd.setForeground(Color.WHITE);
        btnUpdate = new JButton("Update Selected");
        btnDelete = new JButton("Delete Resource");
        btnDelete.setBackground(new Color(220, 38, 38));
        btnDelete.setForeground(Color.WHITE);
        btnClear = new JButton("Clear Form");

        btnGrid.add(btnAdd);
        btnGrid.add(btnUpdate);
        btnGrid.add(btnDelete);
        btnGrid.add(btnClear);

        gbc.gridy++;
        gbc.insets = new Insets(15, 10, 10, 10);
        leftPanel.add(btnGrid, gbc);

        mainPanel.add(leftPanel, BorderLayout.WEST);

        // --- RIGHT TABLE PANEL ---
        rightPanel = new JPanel(new BorderLayout(10, 10));
        JPanel searchBar = new JPanel(new BorderLayout(10, 0));
        searchBar.setOpaque(false);

        JPanel searchLeft = new JPanel(new BorderLayout(5, 0));
        searchLeft.setOpaque(false);
        searchLeft.add(new JLabel("Search Title/ID: "), BorderLayout.WEST);
        txtSearch = new JTextField();
        txtSearch.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { refreshTable(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { refreshTable(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { refreshTable(); }
        });
        searchLeft.add(txtSearch, BorderLayout.CENTER);

        JPanel filterRight = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
        filterRight.setOpaque(false);
        filterRight.add(new JLabel("Filter:"));
        cmbFilter = new JComboBox<>(new String[]{"All Resources", "Academic Book", "Reference Journal", "Borrowed / Low Stock"});
        cmbFilter.addActionListener(e -> refreshTable());
        filterRight.add(cmbFilter);

        searchBar.add(searchLeft, BorderLayout.CENTER);
        searchBar.add(filterRight, BorderLayout.EAST);
        rightPanel.add(searchBar, BorderLayout.NORTH);

        String[] cols = {"Resource ID", "Title", "Author/Publisher", "Category", "Shelf Location", "Spec / Threshold", "Status"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        table = new JTable(tableModel);
        table.setRowHeight(28);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) loadSelectedRow();
        });

        rightPanel.add(new JScrollPane(table), BorderLayout.CENTER);
        mainPanel.add(rightPanel, BorderLayout.CENTER);

        // --- FOOTER ---
        footerPanel = new JPanel(new BorderLayout());
        footerPanel.setOpaque(false);
        JLabel tipLabel = new JLabel("Tip: IDs are generated automatically. Click any table row to edit or update borrow/copy status.");
        tipLabel.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        lblFooter = new JLabel("© 2026 Musfiq (ID: 252-35-604), Dept of SWE, DIU");
        lblFooter.setFont(new Font("Segoe UI", Font.BOLD, 12));

        footerPanel.add(tipLabel, BorderLayout.WEST);
        footerPanel.add(lblFooter, BorderLayout.EAST);
        mainPanel.add(footerPanel, BorderLayout.SOUTH);

        add(mainPanel);

        // Listeners
        btnAdd.addActionListener(e -> addResource());
        btnUpdate.addActionListener(e -> updateResource());
        btnDelete.addActionListener(e -> deleteResource());
        btnClear.addActionListener(e -> clearForm());
    }

    private JPanel createStatCard(String title, JLabel valLabel, Color accent) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(accent, 2),
            new EmptyBorder(8, 12, 8, 12)
        ));
        JLabel lblT = new JLabel(title, SwingConstants.CENTER);
        lblT.setFont(new Font("Segoe UI", Font.BOLD, 11));
        valLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        valLabel.setForeground(accent);
        card.add(lblT, BorderLayout.NORTH);
        card.add(valLabel, BorderLayout.CENTER);
        return card;
    }

    private void updateDynamicLabels() {
        String cat = (String) cmbCategory.getSelectedItem();
        if ("Academic Book".equals(cat)) {
            lblDynamic1.setText("ISBN Number:");
            lblDynamic2.setText("Borrower Name & ID (Blank = Available):");
        } else {
            lblDynamic1.setText("Available Copies (Number):");
            lblDynamic2.setText("Minimum Alert Limit (Number):");
        }
        generateId();
    }

    private void generateId() {
        txtId.setText(service.generateNextId((String) cmbCategory.getSelectedItem()));
    }

    private void addResource() {
        LibraryItem item = buildItemFromForm(txtId.getText());
        if (item == null) return;
        if (service.searchById(item.getItemId()) != null) {
            JOptionPane.showMessageDialog(this, "ID already exists! Click 'New ID' first.");
            return;
        }
        service.addItem(item);
        refreshAll();
        clearForm();
        JOptionPane.showMessageDialog(this, "Resource added successfully!");
    }

    private void updateResource() {
        String id = txtId.getText().trim();
        if (service.searchById(id) == null) {
            JOptionPane.showMessageDialog(this, "Select a valid resource from the table to update!");
            return;
        }
        LibraryItem updated = buildItemFromForm(id);
        if (updated == null) return;
        service.updateItem(id, updated);
        refreshAll();
        clearForm();
        JOptionPane.showMessageDialog(this, "Resource updated successfully!");
    }

    private void deleteResource() {
        String id = txtId.getText().trim();
        if (service.searchById(id) == null) {
            JOptionPane.showMessageDialog(this, "Select a resource from the table to delete!");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this, "Delete resource " + id + "?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            service.deleteItem(id);
            refreshAll();
            clearForm();
        }
    }

    private LibraryItem buildItemFromForm(String id) {
        String cat = (String) cmbCategory.getSelectedItem();
        String title = txtTitle.getText().trim();
        String author = txtAuthor.getText().trim();
        String shelf = txtShelf.getText().trim();
        String d1 = txtDynamic1.getText().trim();
        String d2 = txtDynamic2.getText().trim();

        if (title.isEmpty() || author.isEmpty() || shelf.isEmpty() || d1.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill all required fields!");
            return null;
        }

        if ("Academic Book".equals(cat)) {
            return new AcademicBook(id, title, author, shelf, d1, d2);
        } else {
            try {
                int copies = Integer.parseInt(d1);
                int min = d2.isEmpty() ? 3 : Integer.parseInt(d2);
                return new ReferenceJournal(id, title, author, shelf, copies, min);
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Copies and Alert Limit must be valid numbers!");
                return null;
            }
        }
    }

    private void loadSelectedRow() {
        int row = table.getSelectedRow();
        if (row < 0) return;
        String id = tableModel.getValueAt(row, 0).toString();
        LibraryItem item = service.searchById(id);
        if (item == null) return;

        cmbCategory.setSelectedItem(item.getCategory());
        txtId.setText(item.getItemId());
        txtTitle.setText(item.getTitle());
        txtAuthor.setText(item.getAuthorOrPublisher());
        txtShelf.setText(item.getShelfLocation());

        if (item instanceof AcademicBook) {
            AcademicBook b = (AcademicBook) item;
            txtDynamic1.setText(b.getIsbn());
            txtDynamic2.setText(b.getBorrowerInfo());
        } else if (item instanceof ReferenceJournal) {
            ReferenceJournal j = (ReferenceJournal) item;
            txtDynamic1.setText(String.valueOf(j.getAvailableCopies()));
            txtDynamic2.setText(String.valueOf(j.getMinAlertLimit()));
        }
    }

    private void clearForm() {
        txtTitle.setText("");
        txtAuthor.setText("");
        txtShelf.setText("");
        txtDynamic1.setText("");
        txtDynamic2.setText("");
        table.clearSelection();
        generateId();
    }

    private void refreshAll() {
        lblTotalVal.setText(String.valueOf(service.getTotalCount()));
        lblBorrowedVal.setText(String.valueOf(service.getBorrowedCount()));
        lblAlertVal.setText(String.valueOf(service.getLowStockCount()));
        refreshTable();
    }

    private void refreshTable() {
        tableModel.setRowCount(0);
        String query = txtSearch.getText().trim().toLowerCase();
        String filter = (String) cmbFilter.getSelectedItem();

        for (LibraryItem item : service.getAllItems()) {
            boolean matchesSearch = item.getTitle().toLowerCase().contains(query) || item.getItemId().toLowerCase().contains(query);
            boolean matchesFilter = true;

            if ("Academic Book".equals(filter)) matchesFilter = item instanceof AcademicBook;
            else if ("Reference Journal".equals(filter)) matchesFilter = item instanceof ReferenceJournal;
            else if ("Borrowed / Low Stock".equals(filter)) {
                matchesFilter = (item instanceof AcademicBook && ((AcademicBook) item).isBorrowed()) ||
                                (item instanceof ReferenceJournal && ((ReferenceJournal) item).isLowStock());
            }

            if (matchesSearch && matchesFilter) {
                tableModel.addRow(new Object[]{
                    item.getItemId(), item.getTitle(), item.getAuthorOrPublisher(),
                    item.getCategory(), item.getShelfLocation(), item.getSpecOrStockInfo(), item.getStatus()
                });
            }
        }
    }

    private void applyTheme() {
        Color bg = isDarkMode ? new Color(30, 30, 36) : new Color(245, 247, 250);
        Color panelBg = isDarkMode ? new Color(40, 42, 50) : Color.WHITE;
        Color fg = isDarkMode ? new Color(235, 235, 240) : new Color(30, 30, 35);

        mainPanel.setBackground(bg);
        headerPanel.setBackground(bg);
        leftPanel.setBackground(panelBg);
        rightPanel.setBackground(bg);
        footerPanel.setBackground(bg);

        // Title & Footer text
        lblTitle.setForeground(isDarkMode ? new Color(96, 165, 250) : new Color(30, 64, 175));
        lblSubtitle.setForeground(fg);
        lblFooter.setForeground(fg);

        // বামপাশের ফর্মের বর্ডার এবং সব লেবেল সাদা/কালো করা
        leftPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(isDarkMode ? new Color(90, 95, 110) : Color.GRAY),
            "RESOURCE EDITOR", TitledBorder.LEFT, TitledBorder.TOP,
            new Font("Segoe UI", Font.BOLD, 13), fg
        ));
        updateComponentColors(leftPanel, fg);
        updateComponentColors(rightPanel, fg);
        updateComponentColors(footerPanel, fg);

        // Table এবং তার নিচের খালি জায়গা ডার্ক করা
        table.setBackground(panelBg);
        table.setForeground(fg);
        table.setGridColor(isDarkMode ? new Color(70, 72, 85) : new Color(220, 224, 230));
        table.getTableHeader().setBackground(isDarkMode ? new Color(55, 58, 70) : new Color(226, 232, 240));
        table.getTableHeader().setForeground(fg);

        if (table.getParent() != null) {
            table.getParent().setBackground(panelBg);
        }
        repaint();
    }

    private void updateComponentColors(Container container, Color fg) {
        for (Component c : container.getComponents()) {
            if (c instanceof JLabel) {
                c.setForeground(fg);
            } else if (c instanceof Container && !(c instanceof JButton) && !(c instanceof JComboBox) && !(c instanceof JTable)) {
                updateComponentColors((Container) c, fg);
            }
        }
    }}