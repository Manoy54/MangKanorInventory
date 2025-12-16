
import java.util.*;
import java.io.*;

public class InventoryManager {
    private static final String DATA_DIR = "data";
    private final List<Product> inventory;
    private final Scanner scanner;

    public InventoryManager() {
        this.inventory = new ArrayList<>();
        this.scanner = new Scanner(System.in);
        createDataDirectory();
        loadInventory();
    }

    private void createDataDirectory() {
        File dir = new File(DATA_DIR);
        if (!dir.exists()) {
            dir.mkdir();
        }
    }

    private void loadInventory() {
        File folder = new File(DATA_DIR);
        File[] listOfFiles = folder.listFiles();
        if (listOfFiles != null) {
            for (File file : listOfFiles) {
                if (file.isFile() && file.getName().endsWith(".txt")) {
                    readRxFromFile(file);
                }
            }
        }
    }

    private void readRxFromFile(File file) {
        try (Scanner fileScanner = new Scanner(file)) {
            while (fileScanner.hasNextLine()) {
                String line = fileScanner.nextLine();
                String[] parts = line.split(",");
                if (parts.length == 6) {
                    inventory.add(new Product(parts[0], parts[1], Double.parseDouble(parts[2]),
                            Integer.parseInt(parts[3]), parts[4], parts[5]));
                }
            }
        } catch (FileNotFoundException e) {
            System.err.println("Error reading file: " + file.getName());
        }
    }

    private void saveProductToFile(Product p) {
        String filename = String.format("%s/%s.txt", DATA_DIR, p.getCategory().replace(" ", "_"));
        try (FileWriter fw = new FileWriter(filename, true);
                BufferedWriter bw = new BufferedWriter(fw);
                PrintWriter out = new PrintWriter(bw)) {
            out.println(p.toString());
        } catch (IOException e) {
            System.err.println("Error saving product: " + e.getMessage());
        }
    }

    public List<Product> getInventory() {
        return new ArrayList<>(inventory);
    }

    public void addProduct(String name, double price, int quantity, String category, String type) {
        String productId = generateUniqueProductId();
        Product newProduct = new Product(productId, name, price, quantity, category, type);
        inventory.add(newProduct);
        saveProductToFile(newProduct);
    }

    public void addProduct() {
        System.out.println("\n--- ADD NEW PRODUCT ---");
        String productId = generateUniqueProductId();
        System.out.print("Enter Product Name: ");
        String name = scanner.nextLine();
        double price = getValidDoubleInput("Enter Product Price: $");
        int quantity = getValidIntInput("Enter Product Quantity: ");

        System.out.print("Enter Category (Red Meat, Poultry, Seafood, Game Meat): ");
        String category = scanner.nextLine();
        System.out.print("Enter Type (e.g. Beef, Chicken): ");
        String type = scanner.nextLine();

        Product newProduct = new Product(productId, name, price, quantity, category, type);
        inventory.add(newProduct);
        saveProductToFile(newProduct);

        System.out.println("Product added successfully!");
        System.out.println(newProduct);
    }

    public Product getProductById(String id) {
        return inventory.stream()
                .filter(p -> p.getProductId().equalsIgnoreCase(id))
                .findFirst()
                .orElse(null);
    }

    public List<Product> findProductsByName(String name) {
        return inventory.stream()
                .filter(p -> p.getName().toLowerCase().contains(name.toLowerCase()))
                .toList();
    }

    public List<Product> findProductsByPriceRange(double min, double max) {
        return inventory.stream()
                .filter(p -> p.getPrice() >= min && p.getPrice() <= max)
                .toList();
    }

    private String generateUniqueProductId() {
        return "P" + (inventory.size() + 1);
    }

    public void displayInventory() {
        if (inventory.isEmpty()) {
            System.out.println("Inventory is empty.");
            return;
        }
        System.out.println("\n--- CURRENT INVENTORY ---");
        inventory.forEach(System.out::println);
        System.out.println("\nTotal Products: " + inventory.size());
    }

    public void searchProducts() {
        System.out.println("Implementation kept similar to previous...");
    }

    public void startInventorySystem() {
        while (true) {
            System.out.println("\n--- INVENTORY MANAGEMENT SYSTEM ---");
            System.out.println("1. Add New Product");
            System.out.println("2. View Inventory");
            System.out.println("7. Exit");
            int choice = getValidIntInput("Enter choice: ");
            switch (choice) {
                case 1 -> addProduct();
                case 2 -> displayInventory();
                case 7 -> {
                    return;
                }
                default -> System.out.println("Invalid.");
            }
        }
    }

    private double getValidDoubleInput(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                return Double.parseDouble(scanner.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("Invalid input.");
            }
        }
    }

    private int getValidIntInput(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                return Integer.parseInt(scanner.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("Invalid input.");
            }
        }
    }
}