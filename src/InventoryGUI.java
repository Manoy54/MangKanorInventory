
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class InventoryGUI extends JFrame {

    private final InventoryManager inventoryManager;
    private JTable table;
    private DefaultTableModel tableModel;

    private static final Color COLOR_PRIMARY = Color.decode("#ba181b");
    private static final Color COLOR_TEXT_ON_PRIMARY = Color.WHITE;
    private static final Color COLOR_BACKGROUND = Color.WHITE;

    public InventoryGUI(InventoryManager manager) {
        this.inventoryManager = manager;
        initializeUI();
    }

    private void initializeUI() {
        setTitle("Meat Inventory System");
        setSize(1000, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        getContentPane().setBackground(COLOR_BACKGROUND);

        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(COLOR_PRIMARY);
        JLabel titleLabel = new JLabel("Meat Inventory Management");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(COLOR_TEXT_ON_PRIMARY);
        headerPanel.add(titleLabel);
        add(headerPanel, BorderLayout.NORTH);

        String[] columnNames = { "ID", "Name", "Category", "Type", "Price", "Qty" };
        tableModel = new DefaultTableModel(columnNames, 0);
        table = new JTable(tableModel);
        table.setFillsViewportHeight(true);
        table.setBackground(Color.WHITE);
        table.setGridColor(Color.LIGHT_GRAY);
        table.setRowHeight(25);
        table.getTableHeader().setBackground(COLOR_PRIMARY);
        table.getTableHeader().setForeground(COLOR_TEXT_ON_PRIMARY);
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 14));

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.getViewport().setBackground(COLOR_BACKGROUND);
        add(scrollPane, BorderLayout.CENTER);

        JPanel controlPanel = new JPanel();
        controlPanel.setBackground(COLOR_BACKGROUND);
        controlPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 20, 10));

        JButton addButton = createStyledButton("Add Meat Product");
        JButton searchButton = createStyledButton("Search");
        JButton reloadButton = createStyledButton("Reload");

        controlPanel.add(addButton);
        controlPanel.add(searchButton);
        controlPanel.add(reloadButton);

        add(controlPanel, BorderLayout.SOUTH);

        addButton.addActionListener(e -> showAddProductDialog());
        searchButton.addActionListener(e -> showSearchDialog());
        reloadButton.addActionListener(e -> refreshTable(inventoryManager.getInventory()));

        refreshTable(inventoryManager.getInventory());
        setVisible(true);
    }

    private JButton createStyledButton(String text) {
        JButton button = new JButton(text);
        button.setBackground(COLOR_PRIMARY);
        button.setForeground(COLOR_TEXT_ON_PRIMARY);
        button.setFocusPainted(false);
        button.setFont(new Font("Arial", Font.BOLD, 14));
        return button;
    }

    private void refreshTable(List<Product> products) {
        tableModel.setRowCount(0);
        for (Product p : products) {
            tableModel.addRow(new Object[] {
                    p.getProductId(),
                    p.getName(),
                    p.getCategory(),
                    p.getType(),
                    String.format("$%.2f", p.getPrice()),
                    p.getQuantity()
            });
        }
    }

    private void showAddProductDialog() {
        JDialog dialog = new JDialog(this, "Add New Meat Product", true);
        dialog.setSize(400, 350);
        dialog.setLayout(new GridLayout(6, 2, 10, 10));
        dialog.getContentPane().setBackground(COLOR_BACKGROUND);

        JTextField nameField = new JTextField();

        String[] categories = { "Red Meat", "Poultry", "Seafood", "Game Meat" };
        JComboBox<String> categoryBox = new JComboBox<>(categories);

        JComboBox<String> typeBox = new JComboBox<>(new String[] { "Beef", "Pork", "Chicken", "Fish" });
        typeBox.setEditable(true);

        JTextField priceField = new JTextField();
        JTextField qtyField = new JTextField();

        dialog.add(new JLabel("Product Name:", SwingConstants.CENTER));
        dialog.add(nameField);

        dialog.add(new JLabel("Category:", SwingConstants.CENTER));
        dialog.add(categoryBox);

        dialog.add(new JLabel("Type (e.g. Beef):", SwingConstants.CENTER));
        dialog.add(typeBox);

        dialog.add(new JLabel("Price:", SwingConstants.CENTER));
        dialog.add(priceField);
        dialog.add(new JLabel("Quantity:", SwingConstants.CENTER));
        dialog.add(qtyField);

        JButton saveButton = new JButton("Save");
        saveButton.setBackground(COLOR_PRIMARY);
        saveButton.setForeground(COLOR_TEXT_ON_PRIMARY);

        JButton cancelButton = new JButton("Cancel");

        saveButton.addActionListener(e -> {
            try {
                String name = nameField.getText().trim();
                String category = (String) categoryBox.getSelectedItem();
                String type = (String) typeBox.getSelectedItem();

                if (name.isEmpty() || type == null || type.trim().isEmpty())
                    throw new IllegalArgumentException("All fields must be filled.");

                double price = Double.parseDouble(priceField.getText());
                int qty = Integer.parseInt(qtyField.getText());

                inventoryManager.addProduct(name, price, qty, category, type);
                refreshTable(inventoryManager.getInventory());
                dialog.dispose();
                JOptionPane.showMessageDialog(this, "Product added successfully!");
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, "Invalid Number Format", "Error", JOptionPane.ERROR_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        cancelButton.addActionListener(e -> dialog.dispose());

        dialog.add(saveButton);
        dialog.add(cancelButton);
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private void showSearchDialog() {
        String input = JOptionPane.showInputDialog(this, "Enter Product Name to Search:");
        if (input != null && !input.trim().isEmpty()) {
            List<Product> results = inventoryManager.findProductsByName(input.trim());
            refreshTable(results);
            if (results.isEmpty()) {
                JOptionPane.showMessageDialog(this, "No products found.");
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            InventoryManager manager = new InventoryManager();
            new InventoryGUI(manager);
        });
    }
}
