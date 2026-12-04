package timetable;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Frame;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;

/** Add and remove courses, venues and lecturers. */
public class ListsDialog extends JDialog {
    private final Timetable table;
    private final JList<String> courseList = new JList<String>();
    private final JList<String> venueList = new JList<String>();
    private final JList<String> lecturerList = new JList<String>();

    public ListsDialog(Frame owner, Timetable table) {
        super(owner, "Courses, venues and lecturers", true);
        this.table = table;
        courseList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        venueList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        lecturerList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JPanel body = new JPanel();
        body.setLayout(new BoxLayout(body, BoxLayout.X_AXIS));
        body.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        body.add(coursePanel());
        body.add(Box.createHorizontalStrut(8));
        body.add(namePanel("Venues", venueList, false));
        body.add(Box.createHorizontalStrut(8));
        body.add(namePanel("Lecturers", lecturerList, true));

        add(body);
        reload();
        setSize(760, 420);
        setLocationRelativeTo(owner);
    }

    private JPanel coursePanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 6));
        panel.add(new JLabel("Courses"), BorderLayout.NORTH);
        panel.add(new JScrollPane(courseList), BorderLayout.CENTER);

        final JTextField code = new JTextField();
        final JTextField title = new JTextField();
        JPanel fields = new JPanel();
        fields.setLayout(new BoxLayout(fields, BoxLayout.Y_AXIS));
        fields.add(labeled("Code", code));
        fields.add(labeled("Title", title));

        JButton add = new JButton("Add course");
        add.addActionListener(e -> {
            String courseCode = code.getText().trim();
            String courseTitle = title.getText().trim();
            if (courseCode.length() == 0 || courseTitle.length() == 0) {
                JOptionPane.showMessageDialog(this, "Enter both the code and the title.");
                return;
            }
            if (table.findCourse(courseCode) != null) {
                JOptionPane.showMessageDialog(this, "That course code is already in the list.");
                return;
            }
            table.addCourse(new Course(courseCode, courseTitle));
            code.setText("");
            title.setText("");
            reload();
        });
        JButton remove = new JButton("Remove course");
        remove.addActionListener(e -> {
            String selected = courseList.getSelectedValue();
            if (selected == null) {
                return;
            }
            String codeOnly = selected.substring(0, selected.indexOf(" - "));
            String error = table.removeCourse(codeOnly);
            if (error != null) {
                JOptionPane.showMessageDialog(this, error);
                return;
            }
            reload();
        });
        JPanel buttons = new JPanel();
        buttons.add(add);
        buttons.add(remove);
        JPanel south = new JPanel(new BorderLayout());
        south.add(fields, BorderLayout.CENTER);
        south.add(buttons, BorderLayout.SOUTH);
        panel.add(south, BorderLayout.SOUTH);
        panel.setPreferredSize(new Dimension(260, 360));
        return panel;
    }

    private JPanel namePanel(String heading, JList<String> list, boolean lecturer) {
        JPanel panel = new JPanel(new BorderLayout(0, 6));
        panel.add(new JLabel(heading), BorderLayout.NORTH);
        panel.add(new JScrollPane(list), BorderLayout.CENTER);

        final JTextField name = new JTextField();
        JButton add = new JButton("Add");
        add.addActionListener(e -> {
            String value = name.getText().trim();
            if (value.length() == 0) {
                JOptionPane.showMessageDialog(this, "Enter a name.");
                return;
            }
            if (lecturer) {
                table.addLecturer(value);
            } else {
                table.addVenue(value);
            }
            name.setText("");
            reload();
        });
        JButton remove = new JButton("Remove");
        remove.addActionListener(e -> {
            String selected = list.getSelectedValue();
            if (selected == null) {
                return;
            }
            String error = lecturer ? table.removeLecturer(selected) : table.removeVenue(selected);
            if (error != null) {
                JOptionPane.showMessageDialog(this, error);
                return;
            }
            reload();
        });
        JPanel buttons = new JPanel();
        buttons.add(add);
        buttons.add(remove);
        JPanel south = new JPanel(new BorderLayout());
        south.add(labeled("Name", name), BorderLayout.CENTER);
        south.add(buttons, BorderLayout.SOUTH);
        panel.add(south, BorderLayout.SOUTH);
        panel.setPreferredSize(new Dimension(220, 360));
        return panel;
    }

    private JPanel labeled(String caption, JTextField field) {
        JPanel row = new JPanel(new BorderLayout(6, 0));
        row.setBorder(BorderFactory.createEmptyBorder(2, 0, 2, 0));
        JLabel label = new JLabel(caption);
        label.setPreferredSize(new Dimension(48, 22));
        row.add(label, BorderLayout.WEST);
        row.add(field, BorderLayout.CENTER);
        return row;
    }

    private void reload() {
        java.util.List<Course> courses = table.getCourses();
        String[] courseNames = new String[courses.size()];
        for (int i = 0; i < courses.size(); i++) {
            courseNames[i] = courses.get(i).toString();
        }
        courseList.setListData(courseNames);
        venueList.setListData(table.getVenues().toArray(new String[0]));
        lecturerList.setListData(table.getLecturers().toArray(new String[0]));
    }
}
