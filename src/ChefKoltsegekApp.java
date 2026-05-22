import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.time.LocalDate;
import java.util.List;


public class ChefKoltsegekApp extends JFrame {

    private static final String[] KATEGORIAX = new String[]{
            "Travel", "Ingredients", "Accommodation", "Equipment", "Other"
    };

    private final DefaultTableModel tableModel;
    private final JTable table;

    
    private final JTextField chefNameField = new JTextField(20);
    private final JTextField dateField = new JTextField(10); // yyyy-MM-dd
    private final JComboBox<String> categoryCombo = new JComboBox<>(KATEGORIAX);
    private final JTextField amountField = new JTextField(10);
    private final JTextField noteField = new JTextField(20);

    private final JButton addButton = new JButton("Hozzáadás");

    private final ChefKoltsegRepository repository;

    public ChefKoltsegekApp() {
        super("Séf költségnyilvántartó");

        
        File csvFile = new File("chef_koltsegek_2025.csv");
        repository = new ChefKoltsegRepository(csvFile);

        
        tableModel = new DefaultTableModel(
                new Object[]{"id", "chefname", "datum", "kategoria", "osszeg", "megjegyzes"},
                0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }

            @Override
            public Class<?> getColumnClass(int columnIndex) {
                if (columnIndex == 0) return Integer.class;
                if (columnIndex == 5) return String.class;
                return String.class;
            }

        };

        table = new JTable(tableModel);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);

        
        List<ChefKoltseg> list = repository.loadAll();
        for (ChefKoltseg item : list) {
            appendRow(item);
        }

        
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setSize(980, 600);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        root.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4, 4, 4, 4);
        c.fill = GridBagConstraints.HORIZONTAL;

        int row = 0;

        addLabelAndField(form, c, row++, "Séf neve (chefname):", chefNameField);
        addLabelAndField(form, c, row++, "Dátum (datum, yyyy-MM-dd):", dateField);

        c.gridx = 0;
        c.gridy = row;
        c.weightx = 0;
        form.add(new JLabel("Költség típusa (kategoria):"), c);

        c.gridx = 1;
        c.gridy = row;
        c.weightx = 1;
        form.add(categoryCombo, c);
        row++;

        addLabelAndField(form, c, row++, "Összeg (osszeg, EUR):", amountField);
        addLabelAndField(form, c, row++, "Megjegyzés (megjegyzes, opcionális):", noteField);

        c.gridx = 0;
        c.gridy = row;
        c.gridwidth = 2;
        c.weightx = 1;
        c.anchor = GridBagConstraints.CENTER;
        form.add(addButton, c);

        addButton.addActionListener(e -> onAdd());

        root.add(form, BorderLayout.SOUTH);

        setContentPane(root);
    }

    private void addLabelAndField(JPanel form, GridBagConstraints c, int row, String label, JComponent field) {
        c.gridx = 0;
        c.gridy = row;
        c.weightx = 0;
        form.add(new JLabel(label), c);

        c.gridx = 1;
        c.gridy = row;
        c.weightx = 1;
        form.add(field, c);
    }

    private void appendRow(ChefKoltseg item) {
        tableModel.addRow(new Object[]{
                item.id(),
                item.chefname(),
                item.datum(),
                item.kategoria(),
                item.osszeg(),
                item.megjegyzes()
        });
    }

    private void onAdd() {
        String chefName = chefNameField.getText().trim();
        String dateStr = dateField.getText().trim();
        String category = (String) categoryCombo.getSelectedItem();
        String amountStr = amountField.getText().trim();
        String note = noteField.getText().trim();

        if (chefName.isEmpty()) {
            showError("A Séf neve mező kötelező.");
            return;
        }

        LocalDate date;
        try {
            date = LocalDate.parse(dateStr);
        } catch (Exception ex) {
            showError("A dátum formátuma legyen: yyyy-MM-dd.");
            return;
        }

        double amount;
        try {
            amount = Double.parseDouble(amountStr.replace(',', '.'));
        } catch (Exception ex) {
            showError("Az összeg legyen szám (pl. 123 vagy 123.45). ");
            return;
        }

        
        if (note.isEmpty()) {
            note = "";
        }

        try {
            ChefKoltseg created = repository.addNew(chefName, date, category, amount, note);
            appendRow(created);

            
            amountField.setText("");
            noteField.setText("");
            
        } catch (Exception ex) {
            showError("Mentési hiba: " + ex.getMessage());
        }
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Hiba", JOptionPane.ERROR_MESSAGE);
    }
}

