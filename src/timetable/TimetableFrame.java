package timetable;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Insets;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.ListSelectionModel;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;

/** The timetable window. Choose a day, then read or change the grid. */
public class TimetableFrame extends JFrame {
    private final Timetable table;
    private final JComboBox<String> dayBox = new JComboBox<String>(Timetable.DAYS);
    private final JTable grid = new JTable();
    private final JLabel status = new JLabel(" ");
    private Session[][] cells = new Session[0][0];

    public TimetableFrame(Timetable table) {
        super("Babcock University - CS Timetable");
        this.table = table;
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel top = new JPanel();
        top.add(new JLabel("Day"));
        top.add(dayBox);
        top.add(button("Add class", e -> addClass()));
        top.add(button("Edit class", e -> editClass()));
        top.add(button("Remove", e -> removeClass()));
        top.add(button("Courses / venues / lecturers", e -> editLists()));
        top.add(button("Save", e -> save()));
        top.add(button("Export Excel", e -> exportExcel()));
        top.add(button("Export PDF", e -> exportPdf()));

        grid.setDefaultRenderer(Object.class, new CellText());
        grid.setRowHeight(76);
        grid.setCellSelectionEnabled(true);
        grid.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        grid.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.add(status, BorderLayout.CENTER);

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(grid), BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);

        dayBox.addActionListener(e -> showDay());
        showDay();
        setSize(1100, 640);
        setLocationRelativeTo(null);
    }

    private JButton button(String caption, java.awt.event.ActionListener action) {
        JButton button = new JButton(caption);
        button.addActionListener(action);
        return button;
    }

    private void showDay() {
        String day = selectedDay();
        List<String> slots = table.getSlots(day);
        List<String> venues = table.venuesOn(day);
        String[] columns = new String[1 + slots.size()];
        columns[0] = "VENUE";
        for (int i = 0; i < slots.size(); i++) {
            columns[i + 1] = slots.get(i);
        }

        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        cells = new Session[venues.size()][slots.size()];
        for (int v = 0; v < venues.size(); v++) {
            String venue = venues.get(v);
            Object[] row = new Object[columns.length];
            row[0] = venue;
            for (int s = 0; s < slots.size(); s++) {
                Session session = table.sessionAt(day, venue, s);
                cells[v][s] = session;
                if (session == null) {
                    row[s + 1] = "";
                } else if (session.isUnavailable() || table.indexOfSlot(day, session.getStartTime()) == s) {
                    row[s + 1] = session.details();
                } else {
                    row[s + 1] = "continues";
                }
            }
            model.addRow(row);
        }
        grid.setModel(model);
        if (grid.getColumnCount() > 0) {
            grid.getColumnModel().getColumn(0).setPreferredWidth(150);
        }
        if (venues.isEmpty()) {
            status.setText(day + " has no classes. Use Add class to put one on the timetable.");
        } else {
            status.setText("Select a cell. A class that covers two periods shows \"continues\" in the next column.");
        }
    }

    private void addClass() {
        String venue = null;
        String time = null;
        int row = grid.getSelectedRow();
        int column = grid.getSelectedColumn();
        if (row >= 0 && column == 0) {
            venue = String.valueOf(grid.getValueAt(row, 0));
        }
        if (row >= 0 && column > 0) {
            venue = String.valueOf(grid.getValueAt(row, 0));
            time = grid.getColumnName(column);
        }
        Session created = ask(null, selectedDay(), venue, time);
        if (created == null) {
            return;
        }
        table.addSession(created);
        dayBox.setSelectedItem(created.getDay());
        showDay();
    }

    private void editClass() {
        Session session = selectedSession();
        if (session == null) {
            JOptionPane.showMessageDialog(this, "Select a class cell first.");
            return;
        }
        Session created = ask(session, session.getDay(), session.getVenue(), session.getStartTime());
        if (created == null) {
            return;
        }
        table.removeSession(session);
        table.addSession(created);
        dayBox.setSelectedItem(created.getDay());
        showDay();
    }

    private void removeClass() {
        Session session = selectedSession();
        if (session == null) {
            JOptionPane.showMessageDialog(this, "Select a class cell first.");
            return;
        }
        String name = session.isUnavailable() ? "this unavailable slot" : session.getCourseCode();
        int answer = JOptionPane.showConfirmDialog(this, "Remove " + name + "?", "Remove",
                JOptionPane.YES_NO_OPTION);
        if (answer != JOptionPane.YES_OPTION) {
            return;
        }
        table.removeSession(session);
        showDay();
    }

    private Session ask(Session existing, String day, String venue, String time) {
        SessionDialog dialog = new SessionDialog(this, table, existing, day, venue, time);
        dialog.setVisible(true);
        return dialog.getResult();
    }

    private Session selectedSession() {
        int row = grid.getSelectedRow();
        int column = grid.getSelectedColumn();
        if (row < 0 || column < 1 || row >= cells.length) {
            return null;
        }
        return cells[row][column - 1];
    }

    private void editLists() {
        ListsDialog dialog = new ListsDialog(this, table);
        dialog.setVisible(true);
        showDay();
    }

    private void save() {
        Path path = Paths.get("timetable.txt");
        try {
            TimetableFile.save(table, path);
            status.setText("Saved " + path.toAbsolutePath());
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Could not save.\n" + ex.getMessage());
        }
    }

    private void exportExcel() {
        Path path = chooseFile("Excel workbook", "xlsx", "cs-timetable.xlsx");
        if (path == null) {
            return;
        }
        try {
            ExcelExporter.write(table, path);
            status.setText("Excel file saved: " + path.toAbsolutePath());
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Could not write the Excel file.\n" + ex.getMessage());
        }
    }

    private void exportPdf() {
        Path path = chooseFile("PDF", "pdf", "cs-timetable.pdf");
        if (path == null) {
            return;
        }
        try {
            PdfExporter.write(table, path);
            status.setText("PDF file saved: " + path.toAbsolutePath());
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Could not write the PDF.\n" + ex.getMessage());
        }
    }

    private Path chooseFile(String description, String extension, String suggested) {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new java.io.File(suggested));
        chooser.setFileFilter(new FileNameExtensionFilter(description, extension));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return null;
        }
        Path path = chooser.getSelectedFile().toPath();
        String name = path.getFileName().toString();
        if (!name.toLowerCase().endsWith("." + extension)) {
            path = path.resolveSibling(name + "." + extension);
        }
        return path;
    }

    private String selectedDay() {
        return (String) dayBox.getSelectedItem();
    }

    /** Shows several lines inside one table cell. */
    private static class CellText extends JTextArea implements TableCellRenderer {
        CellText() {
            setLineWrap(true);
            setWrapStyleWord(true);
            setOpaque(true);
            setMargin(new Insets(4, 4, 4, 4));
        }

        public Component getTableCellRendererComponent(JTable table, Object value, boolean selected,
                                                        boolean focus, int row, int column) {
            setText(value == null ? "" : value.toString());
            setFont(table.getFont());
            if (selected) {
                setBackground(table.getSelectionBackground());
                setForeground(table.getSelectionForeground());
            } else {
                setBackground(table.getBackground());
                setForeground(table.getForeground());
            }
            setSize(table.getColumnModel().getColumn(column).getWidth(), getPreferredSize().height);
            return this;
        }
    }
}
