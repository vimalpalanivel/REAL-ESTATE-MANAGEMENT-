import java.io.*;
import java.nio.file.*;
import java.util.*;

public class ListingService {
    private Map<Integer, Listing> idMap = new LinkedHashMap<>();
    private Map<String, List<Listing>> locationMap = new HashMap<>();
    private TreeMap<Long, List<Listing>> priceMap = new TreeMap<>();
    private LocationTrie trie = new LocationTrie();
    private int nextId = 1;
    private int activeCount = 0;

    // ---------- Create ----------
    public void addListing(Listing l) {
        idMap.put(l.getId(), l);
        locationMap.computeIfAbsent(l.getLocation().toLowerCase(), k -> new ArrayList<>()).add(l);
        priceMap.computeIfAbsent(l.getPrice(), k -> new ArrayList<>()).add(l);
        trie.insert(l.getLocation());
        if (l.getId() >= nextId) nextId = l.getId() + 1;
        activeCount++;
    }

    public void loadAll(List<Listing> list) {
        for (Listing l : list) addListing(l);
    }

    public int size() { return activeCount; }

    public Listing createListing(String loc, long price, int area, PropertyType type, String fileName) {
        Listing l = new Listing(nextId, loc, price, area, type);
        addListing(l);
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(fileName, true))) {
            bw.write(l.getId() + "," + loc + "," + price + "," + area + "," + type);
            bw.newLine();
        } catch (IOException e) {
            System.out.println("File save error: " + e.getMessage());
        }
        return l;
    }

    // ---------- Read ----------
    public Listing getListing(int id) {
        Listing l = idMap.get(id);                    // HashMap O(1)
        if (l == null || !l.isActive()) throw new ListingNotFoundException(id);
        return l;
    }

    public List<Listing> searchByLocation(String loc) {
        List<Listing> result = new ArrayList<>();
        for (Listing l : locationMap.getOrDefault(loc.toLowerCase(), new ArrayList<>())) {
            if (l.isActive()) result.add(l);
        }
        return result;
    }

    public List<Listing> searchByBudget(long min, long max) {
        List<Listing> result = new ArrayList<>();
        for (List<Listing> group : priceMap.subMap(min, true, max, true).values()) {
            for (Listing l : group) {
                if (l.isActive()) result.add(l);
            }
        }
        return result;
    }

    public List<Listing> search(String loc, long min, long max) {
        List<Listing> result = new ArrayList<>();
        for (Listing l : searchByLocation(loc)) {
            if (l.getPrice() >= min && l.getPrice() <= max) result.add(l);
        }
        return result;
    }

    // Brute force: benchmark compare panna mattum
    public List<Listing> bruteForceSearch(String loc, long min, long max) {
        List<Listing> result = new ArrayList<>();
        for (Listing l : idMap.values()) {
            if (l.isActive() && l.getLocation().equalsIgnoreCase(loc)
                    && l.getPrice() >= min && l.getPrice() <= max) {
                result.add(l);
            }
        }
        return result;
    }

    private double pricePerSqft(Listing l) {
        return (double) l.getPrice() / l.getArea();
    }

    // PriorityQueue (max-heap, size n): cheapest per sqft n listings
    public List<Listing> topDeals(String loc, int n) {
        List<Listing> source;
        if (loc.isEmpty()) {
            source = new ArrayList<>();
            for (Listing l : idMap.values()) if (l.isActive()) source.add(l);
        } else {
            source = searchByLocation(loc);
        }
        PriorityQueue<Listing> heap = new PriorityQueue<>(
                (a, b) -> Double.compare(pricePerSqft(b), pricePerSqft(a)));
        for (Listing l : source) {
            heap.offer(l);
            if (heap.size() > n) heap.poll();
        }
        List<Listing> result = new ArrayList<>(heap);
        result.sort(Comparator.comparingDouble(this::pricePerSqft));
        return result;
    }

    public List<String> autocomplete(String prefix) {
        return trie.autocomplete(prefix);
    }

    // ---------- Update ----------
    public void updateListing(int id, long newPrice, int newArea, PropertyType newType, String fileName) {
        Listing l = getListing(id);
        if (newPrice != l.getPrice()) {
            // TreeMap la old price bucket-la irundhu eduthu, new price bucket-la podurom
            List<Listing> oldBucket = priceMap.get(l.getPrice());
            if (oldBucket != null) {
                oldBucket.remove(l);
                if (oldBucket.isEmpty()) priceMap.remove(l.getPrice());
            }
            l.setPrice(newPrice);
            priceMap.computeIfAbsent(newPrice, k -> new ArrayList<>()).add(l);
        }
        l.setArea(newArea);
        l.setType(newType);
        saveAll(fileName);
    }

    // ---------- Delete (lazy deletion) ----------
    public void deleteListing(int id, String fileName) {
        Listing l = getListing(id);
        l.setActive(false);   // index-la irundhu remove pannala, search skip pannum
        activeCount--;
        saveAll(fileName);    // CSV-la irundhu permanent-ah poidum
    }

    // CSV-a full-ah thirumba ezhudhum (active listings mattum)
    private void saveAll(String fileName) {
        Path tmp = Paths.get(fileName + ".tmp");
        try (BufferedWriter bw = Files.newBufferedWriter(tmp)) {
            bw.write("id,location,price,area,type");
            bw.newLine();
            for (Listing l : idMap.values()) {
                if (!l.isActive()) continue;
                bw.write(l.getId() + "," + l.getLocation() + "," + l.getPrice()
                        + "," + l.getArea() + "," + l.getType());
                bw.newLine();
            }
        } catch (IOException e) {
            System.out.println("File save error: " + e.getMessage());
            return;
        }
        try {
            Files.move(tmp, Paths.get(fileName), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            System.out.println("File replace error: " + e.getMessage());
        }
    }
}