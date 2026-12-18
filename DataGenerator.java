import java.io.*;
import java.util.Random;

public class DataGenerator {
    public static void generate(String fileName, int count) {
        String[] areas = {"Porur", "Velachery", "Tambaram", "Anna Nagar", "Adyar","saidapet",
                "Sholinganallur", "Guindy", "Mylapore", "Chromepet", "Perungudi"};
        PropertyType[] types = PropertyType.values();
        Random r = new Random();

        try (BufferedWriter bw = new BufferedWriter(new FileWriter(fileName))) {
            bw.write("id,location,price,area,type");
            bw.newLine();
            for (int i = 1; i <= count; i++) {
                String loc = areas[r.nextInt(areas.length)];
                long price = (500000L + r.nextInt(9500000)) / 10000 * 10000;
                int area = 400 + r.nextInt(3600);
                PropertyType type = types[r.nextInt(types.length)];
                bw.write(i + "," + loc + "," + price + "," + area + "," + type);
                bw.newLine();
            }
        } catch (IOException e) {
            System.out.println("File write error: " + e.getMessage());
        }
    }
}