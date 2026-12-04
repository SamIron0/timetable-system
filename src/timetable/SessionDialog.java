package timetable;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Frame;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

/** Form used to add or change one class. Returns null if the user cancels. */
public class SessionDialog extends JDialog {
    private final Timetable table;
    private final JComboBox<String> dayBox = new JComboBox<String>(Timetable.DAYS);
    private final JComboBox<String> timeBox = new JComboBox<String>();
    private final JComboBox<String> periodBox = new JComboBox<String>(new String[] {"1", "2", "3", "4", "5"});
    private final JComboBox<String> venueBox = new JComboBox<String>();
    private final JComboBox<String> codeBox = new JComboBox<String>();
    private final JTextField titleField = new JTextField();
    private final JComboBox<String> groupBox = new JComboBox<String>(new String[] {
            "", "CS-Grp A", "CS-Grp B", "CS-Grp C", "CS-Grp D", "CS-Grp A & B", "CS-Grp C & D"
    });
    private final JComboBox<String> lecturerBox = new JComboBox<String>();
    private final JCheckBox unavailableBox = new JCheckBox("This slot is unavailable");
    private final Session editing;
    private Session result;

    public SessionDialog(Frame owner, Timetable table, Session existing, String day, String venue, String time) {
        super(owner, existing == null ? "Add class" : "Edit class", true);
        this.table = table;
        this.editing = existing;
        venueBox.setEditable(true);
        codeBox.setEditable(true);
        groupBox.setEditable(true);
        lecturerBox.setEditable(true);

        fillChoices();
        if (existing != null) {
            dayBox.setSelectedItem(existing.getDay());
            refillTimes();
            timeBox.setSelectedItem(existing.getStartTime());
            periodBox.setSelectedItem(String.valueOf(existing.getPeriods()));
            venueBox.setSelectedItem(existing.getVenue());
            codeBox.setSelectedItem(existing.getCourseCode());
            titleField.setText(existing.getCourseTitle());
            groupBox.setSelectedItem(existing.getGroup());
            lecturerBox.setSelectedItem(existing.getLecturer());
            unavailableBox.setSelected(existing.isUnavailable());
        } else {
            if (day != null) {
                dayBox.setSelectedItem(day);
            }
            refillTimes();
            if (time != null) {
                timeBox.setSelectedItem(time);
            }
            if (venue != null) {
                venueBox.setSelectedItem(venue);
            }
        }
        setClassFieldsEnabled(!unavailableBox.isSelected());

        dayBox.addActionListener(e -> refillTimes());
        codeBox.addActionListener(e -> {
            Course course = table.findCourse(textOf(codeBox));
            if (course != null) {
                titleField.setText(course.getTitle());
            }
        });
        unavailableBox.addActionListener(e -> setClassFieldsEnabled(!unavailableBox.isSelected()));

        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        form.add(row("Day", dayBox));
        form.add(row("Time", timeBox));
        form.add(row("Periods", periodBox));
        form.add(row("Venue", venueBox));
        form.add(row("Course code", codeBox));
        form.add(row("Course title", titleField));
        form.add(row("Group", groupBox));
        form.add(row("Lecturer", lecturerBox));
        form.add(unavailableBox);

        JButton save = new JButton("Save");
        save.addActionListener(e -> onSave());
        JButton cancel = new JButton("Cancel");
        cancel.addActionListener(e -> dispose());
        JPanel buttons = new JPanel();
        buttons.add(save);
        buttons.add(cancel);

        add(form, BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);
        pack();
        setLocationRelativeTo(owner);
    }

    public Session getResult() {
        return result;
    }

    private void fillChoices() {
        List<String> venues = table.getVenues();
        for (int i = 0; i < venues.size(); i++) {
            venueBox.addItem(venues.get(i));
        }
        List<Course> courses = table.getCourses();
        for (int i = 0; i < courses.size(); i++) {
            codeBox.addItem(courses.get(i).getCode());
        }
        lecturerBox.addItem("");
        List<String> lecturers = table.getLecturers();
        for (int i = 0; i < lecturers.size(); i++) {
            lecturerBox.addItem(lecturers.get(i));
        }
    }

    private void refillTimes() {
        Object previous = timeBox.getSelectedItem();
        timeBox.removeAllItems();
        String day = (String) dayBox.getSelectedItem();
        List<String> slots = table.getSlots(day);
        for (int i = 0; i < slots.size(); i++) {
            timeBox.addItem(slots.get(i));
        }
        if (previous != null) {
            timeBox.setSelectedItem(previous);
        }
    }

    private void setClassFieldsEnabled(boolean enabled) {
        codeBox.setEnabled(enabled);
        titleField.setEnabled(enabled);
        groupBox.setEnabled(enabled);
        lecturerBox.setEnabled(enabled);
    }

    private void onSave() {
        String venue = textOf(venueBox);
        if (venue.length() == 0) {
            JOptionPane.showMessageDialog(this, "Enter a venue.");
            return;
        }
        boolean unavailable = unavailableBox.isSelected();
        String code = unavailable ? "" : textOf(codeBox);
        String title = unavailable ? "" : titleField.getText().trim();
        String group = unavailable ? "" : textOf(groupBox);
        String lecturer = unavailable ? "" : textOf(lecturerBox);
        if (!unavailable && code.length() == 0) {
            JOptionPane.showMessageDialog(this, "Enter the course code.");
            return;
        }
        Object periodValue = periodBox.getSelectedItem();
        if (periodValue == null || timeBox.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(this, "Choose a time and the number of periods.");
            return;
        }
        int periods = Integer.parseInt(periodValue.toString());
        Session draft = new Session((String) dayBox.getSelectedItem(), venue,
                (String) timeBox.getSelectedItem(), periods, unavailable,
                code, title, group, lecturer);
        String problem = table.clashMessage(draft, editing);
        if (problem != null) {
            boolean invalid = problem.startsWith("That class runs")
                    || problem.startsWith("Choose")
                    || problem.startsWith("A class must");
            if (invalid) {
                JOptionPane.showMessageDialog(this, problem);
                return;
            }
            int answer = JOptionPane.showConfirmDialog(this,
                    problem + "\n\nSave it anyway?", "Clash", JOptionPane.YES_NO_OPTION);
            if (answer != JOptionPane.YES_OPTION) {
                return;
            }
        }
        result = draft;
        dispose();
    }

    private JPanel row(String caption, java.awt.Component field) {
        JPanel panel = new JPanel(new BorderLayout(8, 0));
        panel.setBorder(BorderFactory.createEmptyBorder(3, 0, 3, 0));
        JLabel label = new JLabel(caption);
        label.setPreferredSize(new Dimension(100, 24));
        panel.add(label, BorderLayout.WEST);
        panel.add(field, BorderLayout.CENTER);
        return panel;
    }

    private static String textOf(JComboBox<String> box) {
        Object value = box.isEditable() ? box.getEditor().getItem() : box.getSelectedItem();
        return value == null ? "" : value.toString().trim();
    }
}
