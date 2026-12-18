import java.io.*;
import java.util.*;

public class CsvLoader {
    public static List<Listing> load(String fileName) {
        List<Listing> list = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(fileName))) {
            br.readLine(); // header skip
            String line;
            while ((line = br.readLine()) != null) {
                try {
                    String[] p = line.split(",");
                    list.add(new Listing(
                            Integer.parseInt(p[0]),
                            p[1],
                            Long.parseLong(p[2]),
                            Integer.parseInt(p[3]),
                            PropertyType.valueOf(p[4])));
                } catch (Exception e) {
                    // thappaana line-a skip pannum
                }
            }
        } catch (IOException e) {
            System.out.println("File read error: " + e.getMessage());
        }
        return list;
    }
}