import java.time.LocalDate;

public class ChefKoltseg {
    private final int id;
    private final String chefname;
    private final LocalDate datum;
    private final String kategoria;
    private final double osszeg;
    private final String megjegyzes;

    public ChefKoltseg(int id, String chefname, LocalDate datum, String kategoria, double osszeg, String megjegyzes) {
        this.id = id;
        this.chefname = chefname;
        this.datum = datum;
        this.kategoria = kategoria;
        this.osszeg = osszeg;
        this.megjegyzes = megjegyzes;
    }

    public int id() {
        return id;
    }

    public String chefname() {
        return chefname;
    }

    public LocalDate datum() {
        return datum;
    }

    public String kategoria() {
        return kategoria;
    }

    public double osszeg() {
        return osszeg;
    }

    public String megjegyzes() {
        return megjegyzes;
    }

    public String toCsvRow() {
        String note = megjegyzes == null ? "" : megjegyzes;
        return id + ";" +
                escape(chefname) + ";" +
                datum + ";" +
                escape(kategoria) + ";" +
                osszeg + ";" +
                escape(note);
    }

    private static String escape(String s) {
        if (s == null) return "";
        
        return s.replace("\r", " ").replace("\n", " ").replace(';', ',');
    }
}

