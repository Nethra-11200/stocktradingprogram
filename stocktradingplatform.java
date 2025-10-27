import java.util.*;
import java.io.*;

// Class representing a Stock
class Stock {
    private String symbol;
    private String name;
    private double price;

    public Stock(String symbol, String name, double price) {
        this.symbol = symbol;
        this.name = name;
        this.price = price;
    }

    public String getSymbol() {
        return symbol;
    }

    public String getName() {
        return name;
    }

    public double getPrice() {
        return price;
    }

    public void updatePrice(double newPrice) {
        this.price = newPrice;
    }

    @Override
    public String toString() {
        return String.format("%-6s %-15s %.2f", symbol, name, price);
    }
}

// Class representing the Market
class Market {
    private Map<String, Stock> stocks = new HashMap<>();
    private Random random = new Random();

    public Market() {
        stocks.put("AAPL", new Stock("AAPL", "Apple Inc.", 180.50));
        stocks.put("GOOG", new Stock("GOOG", "Alphabet Inc.", 2750.00));
        stocks.put("TSLA", new Stock("TSLA", "Tesla Inc.", 260.75));
        stocks.put("AMZN", new Stock("AMZN", "Amazon Inc.", 140.30));
    }

    public void displayMarketData() {
        System.out.println("\n--- Market Data ---");
        System.out.printf("%-6s %-15s %s\n", "SYM", "NAME", "PRICE");
        for (Stock stock : stocks.values()) {
            System.out.println(stock);
        }
        System.out.println("-------------------");
    }

    public Stock getStock(String symbol) {
        return stocks.get(symbol.toUpperCase());
    }

    // Simulate price changes
    public void updatePrices() {
        for (Stock stock : stocks.values()) {
            double change = (random.nextDouble() - 0.5) * 10; // -5 to +5 change
            stock.updatePrice(Math.max(1, stock.getPrice() + change));
        }
    }
}

// Class representing a User Portfolio
class Portfolio {
    private double balance;
    private Map<String, Integer> holdings = new HashMap<>();

    public Portfolio(double initialBalance) {
        this.balance = initialBalance;
    }

    public void buyStock(Stock stock, int quantity) {
        double totalCost = stock.getPrice() * quantity;
        if (totalCost > balance) {
            System.out.println("❌ Not enough balance to complete this purchase.");
            return;
        }
        balance -= totalCost;
        holdings.put(stock.getSymbol(), holdings.getOrDefault(stock.getSymbol(), 0) + quantity);
        System.out.println("✅ Bought " + quantity + " shares of " + stock.getSymbol());
    }

    public void sellStock(Stock stock, int quantity) {
        int owned = holdings.getOrDefault(stock.getSymbol(), 0);
        if (owned < quantity) {
            System.out.println("❌ You don't have enough shares to sell.");
            return;
        }
        holdings.put(stock.getSymbol(), owned - quantity);
        if (holdings.get(stock.getSymbol()) == 0) {
            holdings.remove(stock.getSymbol());
        }
        double totalRevenue = stock.getPrice() * quantity;
        balance += totalRevenue;
        System.out.println("✅ Sold " + quantity + " shares of " + stock.getSymbol());
    }

    public void viewPortfolio(Market market) {
        System.out.println("\n--- Portfolio Summary ---");
        System.out.printf("%-6s %-8s %-10s\n", "SYM", "QTY", "VALUE($)");
        double totalValue = 0;
        for (String symbol : holdings.keySet()) {
            Stock stock = market.getStock(symbol);
            int qty = holdings.get(symbol);
            double value = qty * stock.getPrice();
            totalValue += value;
            System.out.printf("%-6s %-8d %-10.2f\n", symbol, qty, value);
        }
        System.out.println("--------------------------");
        System.out.printf("Balance: $%.2f\n", balance);
        System.out.printf("Total Portfolio Value: $%.2f\n", (balance + totalValue));
    }

    public double getBalance() {
        return balance;
    }

    // Save portfolio to file
    public void saveToFile(String filename) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(filename))) {
            writer.println(balance);
            for (String symbol : holdings.keySet()) {
                writer.println(symbol + "," + holdings.get(symbol));
            }
            System.out.println("💾 Portfolio saved to " + filename);
        } catch (IOException e) {
            System.out.println("Error saving portfolio: " + e.getMessage());
        }
    }

    // Load portfolio from file
    public void loadFromFile(String filename) {
        try (BufferedReader reader = new BufferedReader(new FileReader(filename))) {
            balance = Double.parseDouble(reader.readLine());
            holdings.clear();
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                holdings.put(parts[0], Integer.parseInt(parts[1]));
            }
            System.out.println("📂 Portfolio loaded from " + filename);
        } catch (IOException e) {
            System.out.println("Error loading portfolio: " + e.getMessage());
        }
    }
}

// Main Trading Platform
public class StockTradingPlatform {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        Market market = new Market();
        Portfolio portfolio = new Portfolio(10000.00); // starting balance

        while (true) {
            System.out.println("\n====== STOCK TRADING PLATFORM ======");
            System.out.println("1. View Market Data");
            System.out.println("2. Buy Stock");
            System.out.println("3. Sell Stock");
            System.out.println("4. View Portfolio");
            System.out.println("5. Update Market Prices");
            System.out.println("6. Save Portfolio");
            System.out.println("7. Load Portfolio");
            System.out.println("0. Exit");
            System.out.print("Enter your choice: ");
            int choice = sc.nextInt();

            switch (choice) {
                case 1 -> market.displayMarketData();
                case 2 -> {
                    System.out.print("Enter stock symbol: ");
                    String symbol = sc.next();
                    Stock stock = market.getStock(symbol);
                    if (stock == null) {
                        System.out.println("❌ Invalid stock symbol.");
                        break;
                    }
                    System.out.print("Enter quantity to buy: ");
                    int qty = sc.nextInt();
                    portfolio.buyStock(stock, qty);
                }
                case 3 -> {
                    System.out.print("Enter stock symbol: ");
                    String symbol = sc.next();
                    Stock stock = market.getStock(symbol);
                    if (stock == null) {
                        System.out.println("❌ Invalid stock symbol.");
                        break;
                    }
                    System.out.print("Enter quantity to sell: ");
                    int qty = sc.nextInt();
                    portfolio.sellStock(stock, qty);
                }
                case 4 -> portfolio.viewPortfolio(market);
                case 5 -> {
                    market.updatePrices();
                    System.out.println("📈 Market prices updated.");
                }
                case 6 -> {
                    System.out.print("Enter filename to save: ");
                    String file = sc.next();
                    portfolio.saveToFile(file);
                }
                case 7 -> {
                    System.out.print("Enter filename to load: ");
                    String file = sc.next();
                    portfolio.loadFromFile(file);
                }
                case 0 -> {
                    System.out.println("👋 Exiting platform. Goodbye!");
                    System.exit(0);
                }
                default -> System.out.println("Invalid choice! Try again.");
            }
        }
    }
}
