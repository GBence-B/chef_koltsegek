import java.io.*;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class ChefKoltsegRepository {
    private final File csvFile;

    
    private static final String[] ALLOWED = new String[]{
            "Travel", "Ingredients", "Accommodation", "Equipment", "Other"
    };

    public ChefKoltsegRepository(File csvFile) {
        this.csvFile = csvFile;
    }

    public List<ChefKoltseg> loadAll() {
        List<ChefKoltseg> list = new ArrayList<>();
        if (!csvFile.exists()) {
            return list;
        }

        
        List<java.nio.charset.Charset> candidates = new ArrayList<>();
        candidates.add(StandardCharsets.UTF_8);
        candidates.add(java.nio.charset.Charset.forName("windows-1250"));


        Exception lastEx = null;
        for (java.nio.charset.Charset cs : candidates) {
            try (BufferedReader br = new BufferedReader(new InputStreamReader(new FileInputStream(csvFile), cs))) {
                list.clear();

                String line;
                boolean first = true;
                while ((line = br.readLine()) != null) {
                    if (first) {
                        first = false;
                        continue; 
                    }
                    if (line.trim().isEmpty()) continue;

                    String[] parts = line.split(";", -1);
                    if (parts.length < 6) {
                        
                        continue;
                    }

                    int id = Integer.parseInt(parts[0].trim());
                    String chefname = parts[1].trim();
                    LocalDate datum = LocalDate.parse(parts[2].trim());
                    String kategoria = parts[3].trim();
                    double osszeg = Double.parseDouble(parts[4].trim().replace(',', '.'));
                    String megjegyzes = parts[5].trim();

                    list.add(new ChefKoltseg(id, chefname, datum, kategoria, osszeg, megjegyzes));
                }

                
                if (!list.isEmpty()) {
                    list.sort(Comparator.comparingInt(ChefKoltseg::id));
                    return list;
                }

            } catch (Exception ex) {
                lastEx = ex;
                
            }
        }

        
        if (lastEx != null) {
            
        }
        list.sort(Comparator.comparingInt(ChefKoltseg::id));
        return list;
    }


    public ChefKoltseg addNew(String chefname, LocalDate datum, String kategoria, double osszeg, String megjegyzes) throws IOException {
        if (!isAllowedCategory(kategoria)) {
            throw new IllegalArgumentException("Ismeretlen kategoria: " + kategoria);
        }

        List<ChefKoltseg> list = loadAll();
        int nextId = list.stream().mapToInt(ChefKoltseg::id).max().orElse(0) + 1;

        ChefKoltseg created = new ChefKoltseg(nextId, chefname, datum, kategoria, osszeg, megjegyzes);
        list.add(created);
        list.sort(Comparator.comparingInt(ChefKoltseg::id));

        writeAll(list);
        return created;
    }

    private void writeAll(List<ChefKoltseg> list) throws IOException {
        
        try (BufferedWriter bw = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(csvFile, false), StandardCharsets.UTF_8))) {
            bw.write("id;chefname;datum;kategoria;osszeg;megjegyzes");
            bw.newLine();
            for (ChefKoltseg item : list) {
                bw.write(item.toCsvRow());
                bw.newLine();
            }
        }
    }

    private boolean isAllowedCategory(String kategoria) {
        for (String s : ALLOWED) {
            if (s.equalsIgnoreCase(kategoria)) {
                return true;
            }
        }
        return false;
    }
}

