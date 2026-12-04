package timetable;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The weekly timetable. Each day has its own time columns, matching the
 * Babcock physical timetable. Rows are venues. A cell holds one session.
 */
public class Timetable {
    public static final String[] DAYS = {
        "Monday", "Tuesday", "Wednesday", "Thursday", "Friday"
    };

    private final Map<String, List<String>> slots = new LinkedHashMap<String, List<String>>();
    private final List<Session> sessions = new ArrayList<Session>();
    private final List<String> venues = new ArrayList<String>();
    private final List<Course> courses = new ArrayList<Course>();
    private final List<String> lecturers = new ArrayList<String>();

    public Timetable() {
        addSlots("Monday", "7-7:50", "8-8:50", "9-9:50", "10-10:50",
                "11-11:50", "12-12:50", "2-2:50", "3-3:50");
        addSlots("Tuesday", "9-9:50", "10-10:50", "11-11:50", "12-12:50",
                "2-2:50", "3-3:50", "4-4:50", "5-5:50");
        addSlots("Wednesday", "9-9:50", "10-10:50", "11-11:50", "12-12:50");
        addSlots("Thursday", "8-8:50", "9-9:50", "10-10:50", "11-11:50",
                "12-12:50", "2-2:50", "3-3:50");
        addSlots("Friday", "8-8:50", "9-9:50", "10-10:50", "11-11:50",
                "12-12:50", "2-2:50");
    }

    private void addSlots(String day, String... times) {
        List<String> list = new ArrayList<String>();
        for (int i = 0; i < times.length; i++) {
            list.add(times[i]);
        }
        slots.put(day, list);
    }

    public List<String> getSlots(String day) {
        return slots.get(day);
    }

    public int indexOfSlot(String day, String time) {
        List<String> list = slots.get(day);
        if (list == null) {
            return -1;
        }
        return list.indexOf(time);
    }

    public List<Session> getSessions() {
        return new ArrayList<Session>(sessions);
    }

    public List<String> getVenues() {
        return new ArrayList<String>(venues);
    }

    public List<Course> getCourses() {
        return new ArrayList<Course>(courses);
    }

    public List<String> getLecturers() {
        return new ArrayList<String>(lecturers);
    }

    public void addVenue(String name) {
        String clean = name == null ? "" : name.trim();
        if (clean.length() > 0 && !venues.contains(clean)) {
            venues.add(clean);
        }
    }

    public void addLecturer(String name) {
        String clean = name == null ? "" : name.trim();
        if (clean.length() > 0 && !containsIgnoreCase(lecturers, clean)) {
            lecturers.add(clean);
        }
    }

    public void addCourse(Course course) {
        if (course == null || course.getCode().trim().length() == 0) {
            return;
        }
        if (findCourse(course.getCode()) == null) {
            courses.add(course);
        }
    }

    public Course findCourse(String code) {
        for (int i = 0; i < courses.size(); i++) {
            if (courses.get(i).getCode().equalsIgnoreCase(code.trim())) {
                return courses.get(i);
            }
        }
        return null;
    }

    /** Venues that have at least one entry on this day, in timetable order. */
    public List<String> venuesOn(String day) {
        List<String> list = new ArrayList<String>();
        for (int i = 0; i < sessions.size(); i++) {
            Session session = sessions.get(i);
            if (session.getDay().equals(day) && !list.contains(session.getVenue())) {
                list.add(session.getVenue());
            }
        }
        return list;
    }

    public Session sessionAt(String day, String venue, int slotIndex) {
        for (int i = 0; i < sessions.size(); i++) {
            Session session = sessions.get(i);
            if (!session.getDay().equals(day) || !session.getVenue().equals(venue)) {
                continue;
            }
            int start = indexOfSlot(day, session.getStartTime());
            if (slotIndex >= start && slotIndex < start + session.getPeriods()) {
                return session;
            }
        }
        return null;
    }

    public void addSession(Session session) {
        sessions.add(session);
        addVenue(session.getVenue());
        if (!session.isUnavailable()) {
            addCourse(new Course(session.getCourseCode(), session.getCourseTitle()));
            addLecturer(session.getLecturer());
        }
    }

    public void removeSession(Session session) {
        for (int i = 0; i < sessions.size(); i++) {
            if (sessions.get(i) == session) {
                sessions.remove(i);
                return;
            }
        }
    }

    public String removeVenue(String name) {
        if (usedVenue(name)) {
            return "That venue is on the timetable. Remove those classes first.";
        }
        venues.remove(name);
        return null;
    }

    public String removeLecturer(String name) {
        if (usedLecturer(name)) {
            return "That lecturer is on the timetable. Remove those classes first.";
        }
        lecturers.remove(name);
        return null;
    }

    public String removeCourse(String code) {
        if (usedCourse(code)) {
            return "That course is on the timetable. Remove those classes first.";
        }
        for (int i = 0; i < courses.size(); i++) {
            if (courses.get(i).getCode().equalsIgnoreCase(code)) {
                courses.remove(i);
                return null;
            }
        }
        return null;
    }

    /**
     * Returns a message when the session clashes with one already stored.
     * Pass the session being edited as ignore, so it is not compared with itself.
     * Returns null when there is no clash.
     */
    public String clashMessage(Session candidate, Session ignore) {
        int start = indexOfSlot(candidate.getDay(), candidate.getStartTime());
        List<String> daySlots = slots.get(candidate.getDay());
        if (daySlots == null || start < 0) {
            return "Choose a time that belongs to that day.";
        }
        if (candidate.getPeriods() < 1) {
            return "A class must cover at least one period.";
        }
        if (start + candidate.getPeriods() > daySlots.size()) {
            return "That class runs past the last period of the day.";
        }

        List<String> groups = groupLetters(candidate.getGroup());
        for (int i = 0; i < sessions.size(); i++) {
            Session other = sessions.get(i);
            if (other == ignore || !other.getDay().equals(candidate.getDay())) {
                continue;
            }
            int otherStart = indexOfSlot(other.getDay(), other.getStartTime());
            int otherEnd = otherStart + other.getPeriods();
            if (start >= otherEnd || start + candidate.getPeriods() <= otherStart) {
                continue;
            }
            if (other.getVenue().equals(candidate.getVenue())) {
                if (other.isUnavailable()) {
                    return candidate.getVenue() + " is marked unavailable at " + other.getStartTime() + ".";
                }
                return candidate.getVenue() + " already has " + other.getCourseCode()
                        + " at " + other.getStartTime() + ".";
            }
            if (candidate.isUnavailable() || other.isUnavailable()) {
                continue;
            }
            if (candidate.getLecturer().length() > 0
                    && candidate.getLecturer().equalsIgnoreCase(other.getLecturer())) {
                return candidate.getLecturer() + " is already teaching " + other.getCourseCode()
                        + " at " + other.getStartTime() + ".";
            }
            List<String> otherGroups = groupLetters(other.getGroup());
            for (int g = 0; g < groups.size(); g++) {
                if (otherGroups.contains(groups.get(g))) {
                    return "Group " + groups.get(g) + " already has " + other.getCourseCode()
                            + " at " + other.getStartTime() + ".";
                }
            }
        }
        return null;
    }

    /** Letters A–D written after "Grp" in a group label such as "CS-Grp A & B". */
    public static List<String> groupLetters(String group) {
        List<String> letters = new ArrayList<String>();
        if (group == null) {
            return letters;
        }
        String upper = group.toUpperCase();
        int mark = upper.indexOf("GRP");
        if (mark < 0) {
            return letters;
        }
        String rest = upper.substring(mark + 3);
        for (int i = 0; i < rest.length(); i++) {
            char c = rest.charAt(i);
            if (c >= 'A' && c <= 'D') {
                String letter = String.valueOf(c);
                if (!letters.contains(letter)) {
                    letters.add(letter);
                }
            }
        }
        return letters;
    }

    private boolean usedVenue(String name) {
        for (int i = 0; i < sessions.size(); i++) {
            if (sessions.get(i).getVenue().equals(name)) {
                return true;
            }
        }
        return false;
    }

    private boolean usedLecturer(String name) {
        for (int i = 0; i < sessions.size(); i++) {
            if (sessions.get(i).getLecturer().equalsIgnoreCase(name)) {
                return true;
            }
        }
        return false;
    }

    private boolean usedCourse(String code) {
        for (int i = 0; i < sessions.size(); i++) {
            if (sessions.get(i).getCourseCode().equalsIgnoreCase(code)) {
                return true;
            }
        }
        return false;
    }

    private boolean containsIgnoreCase(List<String> list, String value) {
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).equalsIgnoreCase(value)) {
                return true;
            }
        }
        return false;
    }
}
