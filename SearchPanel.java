package medicineavailabilityfinder;

import medicineavailabilityfinder.MedicineDAO;
import medicineavailabilityfinder.Medicine;
import medicineavailabilityfinder.Pharmacy;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.util.List;

public class SearchPanel extends JPanel {

    private final MedicineDAO dao = new MedicineDAO();

    private JTextField        searchField;
    private JComboBox<String> categoryBox;
    private JTable            medicineTable;
    private DefaultTableModel tableModel;
    private JTextArea         detailArea;
    private JTable            pharmacyTable;
    private DefaultTableModel pharmacyModel;
    private JLabel            stockLabel;

    public SearchPanel() {
        setLayout(new BorderLayout(10, 10));
        setBackground(new Color(245, 248, 255));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        buildUI();
        loadAllMedicines();
    }

    private void buildUI() {
        // TOP: Title bar
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        topPanel.setBackground(new Color(33, 97, 140));
        topPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JLabel title = new JLabel("💊 MediFind — Medicine Availability Finder");
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        title.setForeground(Color.WHITE);
        topPanel.add(title);
        add(topPanel, BorderLayout.NORTH);

        // CENTER SPLIT
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        splitPane.setDividerLocation(480);
        splitPane.setBackground(new Color(245, 248, 255));

        // LEFT: Search + Medicine table
        JPanel leftPanel = new JPanel(new BorderLayout(8, 8));
        leftPanel.setBackground(new Color(245, 248, 255));

        JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 5));
        searchBar.setBackground(new Color(245, 248, 255));

        searchField = new JTextField(18);
        searchField.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        JButton searchBtn = styledButton("🔍 Search", new Color(33, 97, 140));
        JButton clearBtn  = styledButton("✖ Clear",   new Color(150, 150, 150));

        List<String> cats = dao.getCategories();
        categoryBox = new JComboBox<>(cats.toArray(new String[0]));
        categoryBox.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        searchBar.add(new JLabel("Search:"));
        searchBar.add(searchField);
        searchBar.add(searchBtn);
        searchBar.add(clearBtn);
        searchBar.add(new JLabel(" | Category:"));
        searchBar.add(categoryBox);

        // Medicine Table
        String[] cols = {"ID", "Name", "Category", "Manufacturer", "Price (Rs.)", "Stock", "Expiry"};
        tableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        medicineTable = new JTable(tableModel);
        medicineTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        medicineTable.setRowHeight(24);
        medicineTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        medicineTable.getTableHeader().setBackground(new Color(33, 97, 140));
        medicineTable.getTableHeader().setForeground(Color.WHITE);
        medicineTable.setSelectionBackground(new Color(174, 214, 241));
        medicineTable.setRowSorter(new TableRowSorter<>(tableModel));
        medicineTable.getColumnModel().getColumn(0).setMinWidth(0);
        medicineTable.getColumnModel().getColumn(0).setMaxWidth(0);

        medicineTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) onMedicineSelected();
        });

        leftPanel.add(searchBar, BorderLayout.NORTH);
        leftPanel.add(new JScrollPane(medicineTable), BorderLayout.CENTER);

        // RIGHT: Details + Pharmacies
        JPanel rightPanel = new JPanel(new BorderLayout(8, 8));
        rightPanel.setBackground(new Color(245, 248, 255));

        JPanel detailCard = new JPanel(new BorderLayout());
        detailCard.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(33, 97, 140), 1),
            "Medicine Details", 0, 0,
            new Font("Segoe UI", Font.BOLD, 13), new Color(33, 97, 140)));
        detailCard.setBackground(Color.WHITE);

        detailArea = new JTextArea(6, 25);
        detailArea.setEditable(false);
        detailArea.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        detailArea.setBackground(Color.WHITE);
        detailArea.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));
        detailCard.add(new JScrollPane(detailArea), BorderLayout.CENTER);

        stockLabel = new JLabel(" ");
        stockLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        stockLabel.setBorder(BorderFactory.createEmptyBorder(0, 8, 6, 0));
        detailCard.add(stockLabel, BorderLayout.SOUTH);

        JPanel pharmCard = new JPanel(new BorderLayout());
        pharmCard.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(39, 174, 96), 1),
            "Available At Pharmacies", 0, 0,
            new Font("Segoe UI", Font.BOLD, 13), new Color(39, 174, 96)));
        pharmCard.setBackground(Color.WHITE);

        String[] pharmCols = {"Pharmacy Name", "Area", "Phone", "Open Hours"};
        pharmacyModel = new DefaultTableModel(pharmCols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        pharmacyTable = new JTable(pharmacyModel);
        pharmacyTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        pharmacyTable.setRowHeight(22);
        pharmacyTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        pharmacyTable.getTableHeader().setBackground(new Color(39, 174, 96));
        pharmacyTable.getTableHeader().setForeground(Color.WHITE);
        pharmCard.add(new JScrollPane(pharmacyTable), BorderLayout.CENTER);

        JSplitPane rightSplit = new JSplitPane(JSplitPane.VERTICAL_SPLIT, detailCard, pharmCard);
        rightSplit.setDividerLocation(200);
        rightPanel.add(rightSplit, BorderLayout.CENTER);

        splitPane.setLeftComponent(leftPanel);
        splitPane.setRightComponent(rightPanel);
        add(splitPane, BorderLayout.CENTER);

        // Actions
        searchBtn.addActionListener(e -> performSearch());
        clearBtn.addActionListener(e  -> { searchField.setText(""); loadAllMedicines(); });
        categoryBox.addActionListener(e -> filterByCategory());
        searchField.addActionListener(e -> performSearch());
    }

    private void loadAllMedicines() {
        populateTable(dao.getAllMedicines());
    }

    private void performSearch() {
        String kw = searchField.getText().trim();
        if (kw.isEmpty()) { loadAllMedicines(); return; }
        List<Medicine> results = dao.searchByName(kw);
        populateTable(results);
        if (results.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "No medicine found for: \"" + kw + "\"",
                "Not Found", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void filterByCategory() {
        String cat = (String) categoryBox.getSelectedItem();
        if (cat == null || cat.equals("All")) { loadAllMedicines(); return; }
        populateTable(dao.getByCategory(cat));
    }

    private void onMedicineSelected() {
        int row = medicineTable.getSelectedRow();
        if (row < 0) return;
        int id = (int) tableModel.getValueAt(row, 0);

        Medicine med = dao.getAllMedicines().stream()
                          .filter(m -> m.getId() == id)
                          .findFirst().orElse(null);
        if (med == null) return;

        detailArea.setText(
            "Name        : " + med.getName() + "\n" +
            "Category    : " + med.getCategory() + "\n" +
            "Manufacturer: " + med.getManufacturer() + "\n" +
            "Price       : Rs. " + med.getPrice() + "\n" +
            "Expiry      : " + med.getExpiryDate() + "\n\n" +
            "Description : " + med.getDescription()
        );

        int qty = med.getQuantity();
        if (qty <= 0) {
            stockLabel.setText("  ❌ OUT OF STOCK");
            stockLabel.setForeground(Color.RED);
        } else if (qty < 10) {
            stockLabel.setText("  ⚠️ Low Stock: " + qty + " units left");
            stockLabel.setForeground(new Color(200, 100, 0));
        } else {
            stockLabel.setText("  ✅ In Stock: " + qty + " units");
            stockLabel.setForeground(new Color(39, 174, 96));
        }

        pharmacyModel.setRowCount(0);
        List<Pharmacy> pharmacies = dao.getPharmaciesForMedicine(id);
        if (pharmacies.isEmpty()) {
            pharmacyModel.addRow(new Object[]{"No pharmacies found", "", "", ""});
        } else {
            for (Pharmacy p : pharmacies) {
                pharmacyModel.addRow(new Object[]{p.getName(), p.getArea(), p.getPhone(), p.getOpenHours()});
            }
        }
    }

    public void populateTable(List<Medicine> medicines) {
        tableModel.setRowCount(0);
        for (Medicine m : medicines) {
            tableModel.addRow(new Object[]{
                m.getId(), m.getName(), m.getCategory(),
                m.getManufacturer(), m.getPrice(), m.getQuantity(), m.getExpiryDate()
            });
        }
        detailArea.setText("");
        pharmacyModel.setRowCount(0);
        stockLabel.setText(" ");
    }

    private JButton styledButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setBorder(BorderFactory.createEmptyBorder(6, 14, 6, 14));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }
}