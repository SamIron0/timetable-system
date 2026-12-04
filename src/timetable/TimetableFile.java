package timetable;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/** Saves the timetable as a plain text file and reads it back. */
public final class TimetableFile {
    private TimetableFile() {
    }

    public static void save(Timetable table, Path path) throws IOException {
        BufferedWriter writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8);
        try {
            writer.write("# Babcock CS timetable");
            writer.newLine();
            List<String> venues = table.getVenues();
            for (int i = 0; i < venues.size(); i++) {
                writer.write("VENUE " + venues.get(i));
                writer.newLine();
            }
            List<Course> courses = table.getCourses();
            for (int i = 0; i < courses.size(); i++) {
                Course course = courses.get(i);
                writer.write("COURSE " + course.getCode() + "|" + course.getTitle());
                writer.newLine();
            }
            List<String> lecturers = table.getLecturers();
            for (int i = 0; i < lecturers.size(); i++) {
                writer.write("LECTURER " + lecturers.get(i));
                writer.newLine();
            }
            List<Session> sessions = table.getSessions();
            for (int i = 0; i < sessions.size(); i++) {
                Session session = sessions.get(i);
                writer.write("SESSION " + session.getDay()
                        + "|" + session.getVenue()
                        + "|" + session.getStartTime()
                        + "|" + session.getPeriods()
                        + "|" + (session.isUnavailable() ? "Y" : "N")
                        + "|" + session.getCourseCode()
                        + "|" + session.getCourseTitle()
                        + "|" + session.getGroup()
                        + "|" + session.getLecturer());
                writer.newLine();
            }
        } finally {
            writer.close();
        }
    }

    public static Timetable load(Path path) throws IOException {
        Timetable table = new Timetable();
        BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8);
        try {
            String line;
            int lineNo = 0;
            while ((line = reader.readLine()) != null) {
                lineNo++;
                if (line.trim().length() == 0 || line.startsWith("#")) {
                    continue;
                }
                if (line.startsWith("VENUE ")) {
                    table.addVenue(line.substring(6).trim());
                } else if (line.startsWith("LECTURER ")) {
                    table.addLecturer(line.substring(9).trim());
                } else if (line.startsWith("COURSE ")) {
                    String rest = line.substring(7);
                    int bar = rest.indexOf('|');
                    if (bar < 0) {
                        throw new IOException("Bad course on line " + lineNo);
                    }
                    table.addCourse(new Course(rest.substring(0, bar).trim(), rest.substring(bar + 1).trim()));
                } else if (line.startsWith("SESSION ")) {
                    String[] parts = line.substring(8).split("\\|", -1);
                    if (parts.length < 9) {
                        throw new IOException("Bad class on line " + lineNo);
                    }
                    String day = parts[0];
                    String time = parts[2];
                    int periods;
                    try {
                        periods = Integer.parseInt(parts[3]);
                    } catch (NumberFormatException ex) {
                        throw new IOException("Bad period count on line " + lineNo);
                    }
                    int start = table.indexOfSlot(day, time);
                    if (start < 0 || start + periods > table.getSlots(day).size()) {
                        throw new IOException("Time does not fit the day on line " + lineNo);
                    }
                    boolean unavailable = parts[4].equals("Y");
                    table.addSession(new Session(day, parts[1], time, periods, unavailable,
                            parts[5], parts[6], parts[7], parts[8]));
                } else {
                    throw new IOException("Unknown line " + lineNo);
                }
            }
        } finally {
            reader.close();
        }
        return table;
    }
}
