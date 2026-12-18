import java.io.File;
import java.util.*;

public class Main {
    static final String FILE = "listings.csv";

    public static void main(String[] args) {
        if (!new File(FILE).exists()) {
            System.out.println("Generating 1,00,000 listings...");
            DataGenerator.generate(FILE, 100000);
        }

        long start = System.currentTimeMillis();
        ListingService service = new ListingService();
        service.loadAll(CsvLoader.load(FILE));
        System.out.println("Loaded " + service.size() + " listings in "
                + (System.currentTimeMillis() - start) + " ms");

        Scanner sc = new Scanner(System.in);
        while (true) {
            System.out.println("\n=== Smart Real Estate ===");
            System.out.println("1. Search by location + budget");
            System.out.println("2. Search by budget only");
            System.out.println("3. Autocomplete location");
            System.out.println("4. Top 10 best deals (cheapest per sqft)");
            System.out.println("5. Add listing (Owner/Agent)");
            System.out.println("6. Update listing");
            System.out.println("7. Delete listing");
            System.out.println("8. Benchmark (brute force vs indexed)");
            System.out.println("9. Exit");
            System.out.print("Choice: ");
            String choice = sc.nextLine().trim();

            try {
                switch (choice) {
                    case "1": {
                        System.out.print("Location: ");
                        String loc = sc.nextLine().trim();
                        long min = readLakhs(sc, "Min budget (lakhs): ");
                        long max = readLakhs(sc, "Max budget (lakhs): ");
                        long t = System.nanoTime();
                        List<Listing> res = service.search(loc, min, max);
                        printResults(res, (System.nanoTime() - t) / 1_000_000.0);
                        break;
                    }
                    case "2": {
                        long min = readLakhs(sc, "Min budget (lakhs): ");
                        long max = readLakhs(sc, "Max budget (lakhs): ");
                        long t = System.nanoTime();
                        List<Listing> res = service.searchByBudget(min, max);
                        printResults(res, (System.nanoTime() - t) / 1_000_000.0);
                        break;
                    }
                    case "3": {
                        System.out.print("Type first letters: ");
                        List<String> s = service.autocomplete(sc.nextLine().trim());
                        System.out.println(s.isEmpty() ? "No suggestions" : "Suggestions: " + s);
                        break;
                    }
                    case "4": {
                        System.out.print("Location (empty = all areas): ");
                        String loc = sc.nextLine().trim();
                        long t = System.nanoTime();
                        List<Listing> res = service.topDeals(loc, 10);
                        double ms = (System.nanoTime() - t) / 1_000_000.0;
                        for (Listing l : res) {
                            System.out.printf("%s  (Rs.%.0f per sqft)%n", l,
                                    (double) l.getPrice() / l.getArea());
                        }
                        System.out.println("Time: " + ms + " ms");
                        break;
                    }
                    case "5": {
                        System.out.print("Location (eg: Porur): ");
                        String loc = sc.nextLine().trim();
                        if (loc.isEmpty()) throw new IllegalArgumentException("Please Enter the Location");
                        long price = readLakhs(sc, "Price (lakhs): ");
                        System.out.print("Area (sqft): ");
                        int area = Integer.parseInt(sc.nextLine().trim());
                        if (price <= 0 || area <= 0) throw new IllegalArgumentException("Price and area 0-ku mela irukkanum");
                        System.out.print("Type (PLOT/FLAT/HOUSE/VILLA): ");
                        PropertyType type = PropertyType.valueOf(sc.nextLine().trim().toUpperCase());
                        Listing l = service.createListing(loc, price, area, type, FILE);
                        System.out.println("Added: " + l);
                        break;
                    }
                    case "6": {
                        System.out.print("Listing id to update: ");
                        int id = Integer.parseInt(sc.nextLine().trim());
                        Listing cur = service.getListing(id);
                        System.out.println("Current: " + cur);

                        System.out.print("New price in lakhs (Enter to keep): ");
                        String p = sc.nextLine().trim();
                        long price = p.isEmpty() ? cur.getPrice() : Long.parseLong(p) * 100000;

                        System.out.print("New area in sqft (Enter to keep): ");
                        String a = sc.nextLine().trim();
                        int area = a.isEmpty() ? cur.getArea() : Integer.parseInt(a);

                        System.out.print("New type PLOT/FLAT/HOUSE/VILLA (Enter to keep): ");
                        String t = sc.nextLine().trim();
                        PropertyType type = t.isEmpty() ? cur.getType() : PropertyType.valueOf(t.toUpperCase());

                        if (price <= 0 || area <= 0) throw new IllegalArgumentException("Price and area should be greater than zero(0)");
                        service.updateListing(id, price, area, type, FILE);
                        System.out.println("Updated: " + service.getListing(id));
                        break;
                    }
                    case "7": {
                        System.out.print("Listing id to delete: ");
                        int id = Integer.parseInt(sc.nextLine().trim());
                        Listing cur = service.getListing(id);
                        System.out.println("Listing: " + cur);
                        System.out.print("Are you sure to delete? (y/n): ");
                        if (sc.nextLine().trim().equalsIgnoreCase("y")) {
                            service.deleteListing(id, FILE);
                            System.out.println("Deleted " + service.size() + " listings are there");
                        } else {
                            System.out.println("Cancelled.");
                        }
                        break;
                    }
                    case "8": {
                        benchmark(service, sc);
                        break;
                    }
                    case "9":
                        System.out.println("Bye!");
                        return;
                    default:
                        System.out.println("Invalid choice");
                }
            } catch (NumberFormatException e) {
                System.out.println("Enter the Amount");
            } catch (ListingNotFoundException e) {
                System.out.println(e.getMessage());
            } catch (IllegalArgumentException e) {
                System.out.println("Invalid input: " + e.getMessage());
            }
        }
    }

    private static long readLakhs(Scanner sc, String msg) {
        System.out.print(msg);
        return Long.parseLong(sc.nextLine().trim()) * 100000;
    }

    private static void benchmark(ListingService service, Scanner sc) {
        System.out.print("Location for benchmark (eg: Porur): ");
        String loc = sc.nextLine().trim();
        int runs = 1000;

        // warm-up
        for (int i = 0; i < 50; i++) {
            service.bruteForceSearch(loc, 2000000, 5000000);
            service.search(loc, 2000000, 5000000);
        }

        long t1 = System.nanoTime();
        for (int i = 0; i < runs; i++) service.bruteForceSearch(loc, 2000000, 5000000);
        double brute = (System.nanoTime() - t1) / 1_000_000.0;

        long t2 = System.nanoTime();
        for (int i = 0; i < runs; i++) service.search(loc, 2000000, 5000000);
        double indexed = (System.nanoTime() - t2) / 1_000_000.0;

        System.out.println(runs + " searches:");
        System.out.printf("Brute force : %.1f ms%n", brute);
        System.out.printf("Indexed     : %.1f ms%n", indexed);
        System.out.printf("Speedup     : %.1fx%n", brute / indexed);
    }

    private static void printResults(List<Listing> res, double ms) {
        System.out.println("Found " + res.size() + " results in " + ms + " ms");
        int limit = Math.min(10, res.size());
        for (int i = 0; i < limit; i++) System.out.println(res.get(i));
        if (res.size() > 10) System.out.println("... and " + (res.size() - 10) + " more");
    }
}