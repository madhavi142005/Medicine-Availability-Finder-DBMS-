package medicineavailabilityfinder;

import medicineavailabilityfinder.MedicineDAO;
import medicineavailabilityfinder.Medicine;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class AdminPanel extends JPanel {

    private final MedicineDAO dao = new MedicineDAO();

    private JTable         table;
    private DefaultTableModel model;

    private JTextField    nameField, manufacturerField, priceField,
                          quantityField, expiryField, descField;
    private JComboBox<String> categoryBox;
    private JLabel        formTitle;
    private int           selectedId = -1;

    public AdminPanel() {
        setLayout(new BorderLayout(10, 10));
        setBackground(new Color(245, 248, 255));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        buildUI();
        loadTable();
    }

    private void buildUI() {
        JLabel header = new JLabel("  🛠 Admin Panel — Manage Medicines");
        header.setFont(new Font("Segoe UI", Font.BOLD, 16));
        header.setForeground(Color.WHITE);
        header.setOpaque(true);
        header.setBackground(new Color(33, 97, 140));
        header.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(header, BorderLayout.NORTH);

        String[] cols = {"ID", "Name", "Category", "Manufacturer", "Price", "Stock", "Expiry"};
        model = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(model);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setRowHeight(24);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        table.getTableHeader().setBackground(new Color(33, 97, 140));
        table.getTableHeader().setForeground(Color.WHITE);
        table.setSelectionBackground(new Color(174, 214, 241));
        table.getColumnModel().getColumn(0).setMinWidth(0);
        table.getColumnModel().getColumn(0).setMaxWidth(0);

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) loadSelectedIntoForm();
        });

        JScrollPane tableScroll = new JScrollPane(table);
        tableScroll.setPreferredSize(new Dimension(500, 0));

        // Form panel
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(33, 97, 140)),
            "Medicine Form", 0, 0,
            new Font("Segoe UI", Font.BOLD, 13), new Color(33, 97, 140)));

        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(6, 8, 6, 8);
        g.fill = GridBagConstraints.HORIZONTAL;

        formTitle = new JLabel("➕ Add New Medicine");
        formTitle.setFont(new Font("Segoe UI", Font.BOLD, 14));
        formTitle.setForeground(new Color(33, 97, 140));
        g.gridx = 0; g.gridy = 0; g.gridwidth = 2;
        formPanel.add(formTitle, g);
        g.gridwidth = 1;

        nameField         = addFormRow(formPanel, g, "Name *",              1);
        manufacturerField = addFormRow(formPanel, g, "Manufacturer *",       2);
        priceField        = addFormRow(formPanel, g, "Price (Rs.) *",        3);
        quantityField     = addFormRow(formPanel, g, "Stock Quantity *",     4);
        expiryField       = addFormRow(formPanel, g, "Expiry (YYYY-MM-DD)", 5);
        descField         = addFormRow(formPanel, g, "Description",          6);

        String[] categories = {"Antibiotic", "Painkiller", "Antiviral", "Vitamin",
                               "Antacid", "Antihistamine", "Antifungal", "Other"};
        categoryBox = new JComboBox<>(categories);
        categoryBox.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        g.gridx = 0; g.gridy = 7;
        formPanel.add(new JLabel("Category *:"), g);
        g.gridx = 1;
        formPanel.add(categoryBox, g);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        btnRow.setBackground(Color.WHITE);
        JButton addBtn    = styledBtn("➕ Add",    new Color(39, 174, 96));
        JButton updateBtn = styledBtn("✏️ Update", new Color(33, 97, 140));
        JButton deleteBtn = styledBtn("🗑 Delete",  new Color(192, 57, 43));
        JButton clearBtn  = styledBtn("✖ Clear",   new Color(150, 150, 150));
        btnRow.add(addBtn); btnRow.add(updateBtn);
        btnRow.add(deleteBtn); btnRow.add(clearBtn);
        g.gridx = 0; g.gridy = 8; g.gridwidth = 2;
        formPanel.add(btnRow, g);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, tableScroll, formPanel);
        split.setDividerLocation(500);
        add(split, BorderLayout.CENTER);

        addBtn.addActionListener(e    -> handleAdd());
        updateBtn.addActionListener(e -> handleUpdate());
        deleteBtn.addActionListener(e -> handleDelete());
        clearBtn.addActionListener(e  -> clearForm());
    }

    private void handleAdd() {
        if (!validateForm()) return;
        Medicine m = buildFromForm();
        if (dao.addMedicine(m)) {
            JOptionPane.showMessageDialog(this, "Medicine added successfully!");
            loadTable(); clearForm();
        } else {
            JOptionPane.showMessageDialog(this, "Failed to add medicine.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleUpdate() {
        if (selectedId < 0) { JOptionPane.showMessageDialog(this, "Select a medicine to update."); return; }
        if (!validateForm()) return;
        Medicine m = buildFromForm();
        m.setId(selectedId);
        if (dao.updateMedicine(m)) {
            JOptionPane.showMessageDialog(this, "Updated successfully!");
            loadTable(); clearForm();
        } else {
            JOptionPane.showMessageDialog(this, "Failed to update.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleDelete() {
        if (selectedId < 0) { JOptionPane.showMessageDialog(this, "Select a medicine to delete."); return; }
        int confirm = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to delete this medicine?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            if (dao.deleteMedicine(selectedId)) {
                JOptionPane.showMessageDialog(this, "Deleted successfully!");
                loadTable(); clearForm();
            }
        }
    }

    private void loadTable() {
        model.setRowCount(0);
        for (Medicine m : dao.getAllMedicines()) {
            model.addRow(new Object[]{
                m.getId(), m.getName(), m.getCategory(), m.getManufacturer(),
                m.getPrice(), m.getQuantity(), m.getExpiryDate()
            });
        }
    }

    private void loadSelectedIntoForm() {
        int row = table.getSelectedRow();
        if (row < 0) return;
        selectedId = (int) model.getValueAt(row, 0);

        Medicine m = dao.getAllMedicines().stream()
                        .filter(x -> x.getId() == selectedId)
                        .findFirst().orElse(null);
        if (m == null) return;

        nameField.setText(m.getName());
        manufacturerField.setText(m.getManufacturer());
        priceField.setText(String.valueOf(m.getPrice()));
        quantityField.setText(String.valueOf(m.getQuantity()));
        expiryField.setText(m.getExpiryDate());
        descField.setText(m.getDescription());
        categoryBox.setSelectedItem(m.getCategory());
        formTitle.setText("✏️ Edit: " + m.getName());
    }

    private Medicine buildFromForm() {
        Medicine m = new Medicine();
        m.setName(nameField.getText().trim());
        m.setCategory((String) categoryBox.getSelectedItem());
        m.setManufacturer(manufacturerField.getText().trim());
        m.setPrice(Double.parseDouble(priceField.getText().trim()));
        m.setQuantity(Integer.parseInt(quantityField.getText().trim()));
        m.setExpiryDate(expiryField.getText().trim());
        m.setDescription(descField.getText().trim());
        return m;
    }

    private boolean validateForm() {
        if (nameField.getText().trim().isEmpty() ||
            priceField.getText().trim().isEmpty() ||
            quantityField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Fill all required (*) fields.", "Validation", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        try {
            Double.parseDouble(priceField.getText().trim());
            Integer.parseInt(quantityField.getText().trim());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Price and Quantity must be numbers.", "Validation", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        return true;
    }

    private void clearForm() {
        selectedId = -1;
        nameField.setText(""); manufacturerField.setText("");
        priceField.setText(""); quantityField.setText("");
        expiryField.setText(""); descField.setText("");
        categoryBox.setSelectedIndex(0);
        formTitle.setText("➕ Add New Medicine");
        table.clearSelection();
    }

    private JTextField addFormRow(JPanel p, GridBagConstraints g, String label, int row) {
        g.gridx = 0; g.gridy = row;
        p.add(new JLabel(label + ":"), g);
        JTextField field = new JTextField(16);
        field.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        g.gridx = 1;
        p.add(field, g);
        return field;
    }

    private JButton styledBtn(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setBackground(bg); btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }
}