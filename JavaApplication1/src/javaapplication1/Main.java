/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package javaapplication1;

/**
 *
 * @author Thành Vinh
 */
import java.io.*;
import java.util.*;

// ==========================================
// 1. CORE ENTITY / MODEL CLASS
// ==========================================
class Product {
    private String id;
    private String name;
    private String brand;
    private double price;
    private double rating;

    public Product(String id, String name, String brand, double price, double rating) {
        this.id = id;
        this.name = name;
        this.brand = brand;
        this.price = price;
        this.rating = rating;
    }

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getBrand() { return brand; }
    public void setBrand(String brand) { this.brand = brand; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public double getRating() { return rating; }
    public void setRating(double rating) { this.rating = rating; }

    @Override
    public String toString() {
        return String.format("ID: %-6s | Name: %-20s | Brand: %-12s | Price: $%-8.2f | Rating: %.1f/5.0", 
                id, name, brand, price, rating);
    }
}

// ==========================================
// TRIE DATA STRUCTURE (For Keyword Search Engine)
// ==========================================
class TrieNode {
    Map<Character, TrieNode> children = new HashMap<>();
    ArrayList<Product> products = new ArrayList<>();
}

class ProductTrie {
    private final TrieNode root = new TrieNode();

    public void insert(String name, Product product) {
        TrieNode current = root;
        String lowerName = name.toLowerCase();
        for (char ch : lowerName.toCharArray()) {
            current.children.putIfAbsent(ch, new TrieNode());
            current = current.children.get(ch);
            if (!current.products.contains(product)) {
                current.products.add(product);
            }
        }
    }

    public ArrayList<Product> search(String prefix) {
        TrieNode current = root;
        String lowerPrefix = prefix.toLowerCase();
        for (char ch : lowerPrefix.toCharArray()) {
            current = current.children.get(ch);
            if (current == null) {
                return new ArrayList<>();
            }
        }
        return current.products;
    }
}

// ==========================================
// 2. CENTRAL DATA REPOSITORY
// ==========================================
class ProductCatalog {
    private ArrayList<Product> productList;
    private TreeMap<Double, List<Product>> priceTreeMap;
    private HashMap<String, List<Product>> brandIndex;
    private ProductTrie keywordTrie;

    public ProductCatalog() {
        this.productList = new ArrayList<>();
        this.priceTreeMap = new TreeMap<>();
        this.brandIndex = new HashMap<>();
        this.keywordTrie = new ProductTrie();
    }

    public ArrayList<Product> getProductList() {
        return productList;
    }

    public TreeMap<Double, List<Product>> getPriceTreeMap() {
        return priceTreeMap;
    }

    public HashMap<String, List<Product>> getBrandIndex() {
        return brandIndex;
    }

    public void addProduct(Product p) {
        productList.add(p);
        
        // Index by Price (TreeMap Range Filter optimization)
        priceTreeMap.computeIfAbsent(p.getPrice(), k -> new ArrayList<>()).add(p);
        
        // Index by Brand (HashMap Exact Match optimization)
        brandIndex.computeIfAbsent(p.getBrand().toLowerCase(), k -> new ArrayList<>()).add(p);
        
        // Index by Name via Trie (Keyword Search engine optimization)
        keywordTrie.insert(p.getName(), p);
    }

    public boolean deleteProduct(String id) {
        Product target = null;
        for (Product p : productList) {
            if (p.getId().equalsIgnoreCase(id)) {
                target = p;
                break;
            }
        }

        if (target != null) {
            productList.remove(target);
            rebuildIndices();
            return true;
        }
        return false;
    }

    public boolean updateProduct(String id, Product p) {
        for (int i = 0; i < productList.size(); i++) {
            if (productList.get(i).getId().equalsIgnoreCase(id)) {
                productList.set(i, p);
                rebuildIndices();
                return true;
            }
        }
        return false;
    }

    public void displayProducts() {
        if (productList.isEmpty()) {
            System.out.println("The product catalog is currently empty.");
            return;
        }
        for (Product p : productList) {
            System.out.println(p);
        }
    }

    public ArrayList<Product> searchByName(String name) {
        return keywordTrie.search(name);
    }

    private void rebuildIndices() {
        priceTreeMap.clear();
        brandIndex.clear();
        keywordTrie = new ProductTrie();
        
        for (Product p : productList) {
            priceTreeMap.computeIfAbsent(p.getPrice(), k -> new ArrayList<>()).add(p);
            brandIndex.computeIfAbsent(p.getBrand().toLowerCase(), k -> new ArrayList<>()).add(p);
            keywordTrie.insert(p.getName(), p);
        }
    }
}

// ==========================================
// 3. SEARCH AND FILTER ALGORITHMS
// ==========================================
class ProductFilter {
    @SuppressWarnings("unused")
    private ProductCatalog catalog; // kept as specified in requirements reference representation

    public ProductFilter(ProductCatalog catalog) {
        this.catalog = catalog;
    }

    public ArrayList<Product> filterByPrice(ProductCatalog catalog, double min, double max) {
        ArrayList<Product> results = new ArrayList<>();
        // Leverages O(log N + K) subMap complexity of TreeMap 
        SortedMap<Double, List<Product>> subMap = catalog.getPriceTreeMap().subMap(min, true, max, true);
        for (List<Product> list : subMap.values()) {
            results.addAll(list);
        }
        return results;
    }

    public ArrayList<Product> filterByRating(ProductCatalog catalog, double minRating) {
        ArrayList<Product> results = new ArrayList<>();
        for (Product p : catalog.getProductList()) {
            if (p.getRating() >= minRating) {
                results.add(p);
            }
        }
        return results;
    }

    public ArrayList<Product> combinedFilter(ProductCatalog catalog, String brand, double minPrice, double maxPrice) {
        ArrayList<Product> results = new ArrayList<>();
        // O(1) average lookup using brand index hash map, completely bypassing full repository scans
        List<Product> brandMatches = catalog.getBrandIndex().get(brand.toLowerCase());
        
        if (brandMatches != null) {
            for (Product p : brandMatches) {
                if (p.getPrice() >= minPrice && p.getPrice() <= maxPrice) {
                    results.add(p);
                }
            }
        }
        return results;
    }
}

// ==========================================
// 4. SORTING UTILITY (QuickSort Variants)
// ==========================================
class ProductSorter {
    private int sortingCriteria; // 1 = Price, 2 = Rating, 3 = Name

    public void sortByPrice(ArrayList<Product> list) {
        this.sortingCriteria = 1;
        quickSort(list, 0, list.size() - 1);
    }

    public void sortByRating(ArrayList<Product> list) {
        this.sortingCriteria = 2;
        quickSort(list, 0, list.size() - 1);
    }

    public void sortByName(ArrayList<Product> list) {
        this.sortingCriteria = 3;
        quickSort(list, 0, list.size() - 1);
    }

    private void quickSort(ArrayList<Product> list, int low, int high) {
        if (low < high) {
            int pivotIndex = partition(list, low, high);
            quickSort(list, low, pivotIndex - 1);
            quickSort(list, pivotIndex + 1, high);
        }
    }

    private int partition(ArrayList<Product> list, int low, int high) {
        Product pivot = list.get(high);
        int i = low - 1;
        for (int j = low; j < high; j++) {
            if (compareProducts(list.get(j), pivot) <= 0) {
                i++;
                Collections.swap(list, i, j);
            }
        }
        Collections.swap(list, i + 1, high);
        return i + 1;
    }

    private int compareProducts(Product p1, Product p2) {
        switch (sortingCriteria) {
            case 1:
                return Double.compare(p1.getPrice(), p2.getPrice());
            case 2:
                // Descending order sort often preferred for ratings, standardizing to natural ascending here
                return Double.compare(p1.getRating(), p2.getRating());
            case 3:
                return p1.getName().compareToIgnoreCase(p2.getName());
            default:
                return 0;
        }
    }
}

// ==========================================
// 5. DATA PERSISTENCE MANAGEMENT (File I/O)
// ==========================================
class ProductStorage {
    @SuppressWarnings("unused")
    private ProductCatalog catalog;

    public ProductStorage(ProductCatalog catalog) {
        this.catalog = catalog;
    }

    public boolean saveToFile(String filename, ProductCatalog catalog) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(filename))) {
            for (Product p : catalog.getProductList()) {
                writer.println(p.getId() + "," + p.getName() + "," + p.getBrand() + "," + p.getPrice() + "," + p.getRating());
            }
            return true;
        } catch (IOException e) {
            System.out.println("Error saving file data: " + e.getMessage());
            return false;
        }
    }

    public boolean loadFromFile(String filename, ProductCatalog catalog) {
        try (BufferedReader reader = new BufferedReader(new FileReader(filename))) {
            catalog.getProductList().clear();
            String line;
            while ((line = reader.readLine()) != null) {
                String[] tokens = line.split(",");
                if (tokens.length == 5) {
                    String id = tokens[0].trim();
                    String name = tokens[1].trim();
                    String brand = tokens[2].trim();
                    double price = Double.parseDouble(tokens[3].trim());
                    double rating = Double.parseDouble(tokens[4].trim());
                    catalog.addProduct(new Product(id, name, brand, price, rating));
                }
            }
            return true;
        } catch (IOException | NumberFormatException e) {
            System.out.println("Error loading file data: " + e.getMessage());
            return false;
        }
    }
}

// ==========================================
// 6. ANALYTICAL STATISTICS UTILITY
// ==========================================
class ProductStatistics {
    @SuppressWarnings("unused")
    private ProductCatalog catalog;

    public ProductStatistics(ProductCatalog catalog) {
        this.catalog = catalog;
    }

    public void getStatistics(ProductCatalog catalog) {
        ArrayList<Product> list = catalog.getProductList();
        if (list.isEmpty()) {
            System.out.println("No metrics available. Catalog data context is blank.");
            return;
        }

        int totalProducts = list.size();
        double sumPrice = 0;
        double sumRating = 0;
        double minPrice = Double.MAX_VALUE;
        double maxPrice = Double.MIN_VALUE;

        for (Product p : list) {
            sumPrice += p.getPrice();
            sumRating += p.getRating();
            if (p.getPrice() < minPrice) minPrice = p.getPrice();
            if (p.getPrice() > maxPrice) maxPrice = p.getPrice();
        }

        System.out.println("\n--- CATALOG ANALYTICAL REPORT ---");
        System.out.println("Total Inventory Items : " + totalProducts);
        System.out.printf("Average Product Price : $%.2f\n", (sumPrice / totalProducts));
        System.out.printf("Minimum Item Price    : $%.2f\n", minPrice);
        System.out.printf("Maximum Item Price    : $%.2f\n", maxPrice);
        System.out.printf("Average Market Rating : %.2f / 5.0\n", (sumRating / totalProducts));
        System.out.println("---------------------------------");
    }
}

// ==========================================
// 7. CONSOLE USER INTERFACE CONTROL
// ==========================================
class MenuUI {
    private Scanner scanner;
    private ProductCatalog catalog;
    private ProductFilter filter;
    private ProductSorter sorter;
    private ProductStorage storage;
    private ProductStatistics statistics;

    public MenuUI() {
        this.scanner = new Scanner(System.in);
        this.catalog = new ProductCatalog();
        this.filter = new ProductFilter(catalog);
        this.sorter = new ProductSorter();
        this.storage = new ProductStorage(catalog);
        this.statistics = new ProductStatistics(catalog);
    }

    public void showMenu() {
        System.out.println("\n=================================");
        System.out.println("      PRODUCT CATALOG MANAGER    ");
        System.out.println("=================================");
        System.out.println("1. Add Product");
        System.out.println("2. Delete Product");
        System.out.println("3. Update Product");
        System.out.println("4. Display Products");
        System.out.println("5. Search By Name");
        System.out.println("6. Filter By Price");
        System.out.println("7. Filter By Rating");
        System.out.println("8. Combined Filter");
        System.out.println("9. Sort By Price");
        System.out.println("10. Sort By Rating");
        System.out.println("11. Sort By Name");
        System.out.println("12. Statistics");
        System.out.println("13. Save File");
        System.out.println("14. Load File");
        System.out.println("15. Exit Program");
        System.out.println("=================================");
        System.out.print("Select operational request variant [1-15]: ");
    }

    public void handleUserInput() {
        boolean exit = false;
        while (!exit) {
            showMenu();
            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1":
                    addProductInput();
                    break;
                case "2":
                    deleteProductInput();
                    break;
                case "3":
                    updateProductInput();
                    break;
                case "4":
                    System.out.println("\n--- CURRENT PRODUCT CATALOG ---");
                    catalog.displayProducts();
                    break;
                case "5":
                    searchByNameInput();
                    break;
                case "6":
                    filterByPriceInput();
                    break;
                case "7":
                    filterByRatingInput();
                    break;
                case "8":
                    combinedFilterInput();
                    break;
                case "9":
                    sorter.sortByPrice(catalog.getProductList());
                    System.out.println("Catalog sorted by Price ascending.");
                    catalog.displayProducts();
                    break;
                case "10":
                    sorter.sortByRating(catalog.getProductList());
                    System.out.println("Catalog sorted by Rating ascending.");
                    catalog.displayProducts();
                    break;
                case "11":
                    sorter.sortByName(catalog.getProductList());
                    System.out.println("Catalog sorted alphabetically by Name.");
                    catalog.displayProducts();
                    break;
                case "12":
                    statistics.getStatistics(catalog);
                    break;
                case "13":
                    saveFileInput();
                    break;
                case "14":
                    loadFileInput();
                    break;
                case "15":
                    exit = true;
                    System.out.println("Exiting application execution safely.");
                    break;
                default:
                    System.out.println("Invalid execution selection. Provide numerical key variant matching index items.");
            }
        }
    }

    private void addProductInput() {
        System.out.print("Enter Product ID: ");
        String id = scanner.nextLine().trim();
        System.out.print("Enter Product Name: ");
        String name = scanner.nextLine().trim();
        System.out.print("Enter Brand Reference: ");
        String brand = scanner.nextLine().trim();
        System.out.print("Enter Unit Price value: ");
        double price = Double.parseDouble(scanner.nextLine().trim());
        System.out.print("Enter Scoring Rating value: ");
        double rating = Double.parseDouble(scanner.nextLine().trim());

        catalog.addProduct(new Product(id, name, brand, price, rating));
        System.out.println("Product registration tracking successfully updated.");
    }

    private void deleteProductInput() {
        System.out.print("Enter target Product ID to remove: ");
        String id = scanner.nextLine().trim();
        if (catalog.deleteProduct(id)) {
            System.out.println("Product entity deleted successfully.");
        } else {
            System.out.println("Execution target product ID instance profile could not be localized.");
        }
    }

    private void updateProductInput() {
        System.out.print("Enter current targeted Product ID to alter: ");
        String id = scanner.nextLine().trim();
        System.out.print("Enter updated Product Name: ");
        String name = scanner.nextLine().trim();
        System.out.print("Enter updated Brand Reference: ");
        String brand = scanner.nextLine().trim();
        System.out.print("Enter updated Unit Price: ");
        double price = Double.parseDouble(scanner.nextLine().trim());
        System.out.print("Enter updated Scoring Rating: ");
        double rating = Double.parseDouble(scanner.nextLine().trim());

        if (catalog.updateProduct(id, new Product(id, name, brand, price, rating))) {
            System.out.println("Product attributes updated successfully.");
        } else {
            System.out.println("Specified record mapping match profile targeting update context failed.");
        }
    }

    private void searchByNameInput() {
        System.out.print("Enter search keyword query prefix matching name string: ");
        String query = scanner.nextLine().trim();
        ArrayList<Product> results = catalog.searchByName(query);
        printCustomList(results, "Search Query Node Matches");
    }

    private void filterByPriceInput() {
        System.out.print("Enter Minimum Price limit parameter: ");
        double min = Double.parseDouble(scanner.nextLine().trim());
        System.out.print("Enter Maximum Price limit parameter: ");
        double max = Double.parseDouble(scanner.nextLine().trim());
        ArrayList<Product> results = filter.filterByPrice(catalog, min, max);
        printCustomList(results, "Price Range Filtering Profile Output Data");
    }

    private void filterByRatingInput() {
        System.out.print("Enter Floor Target Rating bound constraints value: ");
        double rating = Double.parseDouble(scanner.nextLine().trim());
        ArrayList<Product> results = filter.filterByRating(catalog, rating);
        printCustomList(results, "Rating Filter Boundary Optimization Metrics");
    }

    private void combinedFilterInput() {
        System.out.print("Enter target Exact Brand matching criterion: ");
        String brand = scanner.nextLine().trim();
        System.out.print("Enter Minimum Price parameters: ");
        double minPrice = Double.parseDouble(scanner.nextLine().trim());
        System.out.print("Enter Maximum Price parameters: ");
        double maxPrice = Double.parseDouble(scanner.nextLine().trim());
        
        ArrayList<Product> results = filter.combinedFilter(catalog, brand, minPrice, maxPrice);
        printCustomList(results, "Combined Filter Context Results");
    }

    private void saveFileInput() {
        System.out.print("Enter execution serialization target destination file profile (ex: data.txt): ");
        String filename = scanner.nextLine().trim();
        if (storage.saveToFile(filename, catalog)) {
            System.out.println("File output stream serialized context parsed tracking changes correctly safely.");
        } else {
            System.out.println("Operational write persistence handling fault error block validation failure.");
        }
    }

    private void loadFileInput() {
        System.out.print("Enter parsing source file structure destination parameter (ex: data.txt): ");
        String filename = scanner.nextLine().trim();
        if (storage.loadFromFile(filename, catalog)) {
            System.out.println("External inventory tracking persistent matrix parsed onto memory models successfully.");
        } else {
            System.out.println("Target file path parsing read block errors exception verified.");
        }
    }

    private void printCustomList(ArrayList<Product> list, String executionLabel) {
        System.out.println("\n--- " + executionLabel.toUpperCase() + " ---");
        if (list.isEmpty()) {
            System.out.println("No matching products found for the specified criteria.");
            return;
        }
        for (Product p : list) {
            System.out.println(p);
        }
    }
}

// ==========================================
// 8. ENTRY PROGRAM STRAPPER
// ==========================================
public class Main {
    public static void main(String[] args) {
        MenuUI appControlEngine = new MenuUI();
        appControlEngine.handleUserInput();
    }
}
    
        
