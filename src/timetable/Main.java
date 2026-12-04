package timetable;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

/**
 * Babcock University timetable for courses, venues and lecturers.
 *
 * Compile and open the window with ./run.sh
 * Check the export without opening a window with: ./run.sh --check
 */
public class Main {
    public static void main(String[] args) {
        if (args.length > 0 && "--check".equals(args[0])) {
            check();
            return;
        }
        Timetable table = openSavedOrTemplate();
        SwingUtilities.invokeLater(() -> new TimetableFrame(table).setVisible(true));
    }

    private static Timetable openSavedOrTemplate() {
        Path file = Paths.get("timetable.txt");
        if (Files.exists(file)) {
            try {
                return TimetableFile.load(file);
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(null,
                        "Could not read timetable.txt. The template will be used.\n" + ex.getMessage());
            }
        }
        return TemplateData.create();
    }

    private static void check() {
        Timetable table = TemplateData.create();
        if (table.venuesOn("Monday").size() != 6) {
            throw new IllegalStateException("Monday should list 6 venues");
        }
        if (table.venuesOn("Friday").size() != 0) {
            throw new IllegalStateException("Friday should be empty");
        }
        Session busy = new Session("Monday", "BUCODEL Lab1", "11-11:50", 1, false,
                "CSC999", "Test", "CS-Grp A", "Someone New");
        if (table.clashMessage(busy, null) == null) {
            throw new IllegalStateException("Expected a clash in BUCODEL Lab1");
        }
        Session free = new Session("Monday", "BUCODEL Lab1", "9-9:50", 1, false,
                "CSC999", "Test", "CS-Grp A", "Someone New");
        if (table.clashMessage(free, null) != null) {
            throw new IllegalStateException("9-9:50 in BUCODEL Lab1 should be free");
        }

        Path folder = Paths.get("out");
        try {
            Files.createDirectories(folder);
            Path excel = folder.resolve("cs-timetable.xlsx");
            Path pdf = folder.resolve("cs-timetable.pdf");
            ExcelExporter.write(table, excel);
            PdfExporter.write(table, pdf);
            Path saved = folder.resolve("timetable.txt");
            TimetableFile.save(table, saved);
            Timetable loaded = TimetableFile.load(saved);
            if (loaded.getSessions().size() != table.getSessions().size()) {
                throw new IllegalStateException("Saved file did not load the same classes");
            }
            System.out.println("Classes: " + table.getSessions().size());
            System.out.println("Excel: " + excel.toAbsolutePath());
            System.out.println("PDF: " + pdf.toAbsolutePath());
        } catch (IOException ex) {
            throw new IllegalStateException(ex);
        }
    }
}
