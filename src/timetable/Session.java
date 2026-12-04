package timetable;

/**
 * One booking on the timetable.
 * A session sits in a venue, starts at a time, and may cover more than one period.
 * Unavailable sessions are empty slots that cannot take a class.
 */
public class Session {
    private final String day;
    private final String venue;
    private final String startTime;
    private final int periods;
    private final boolean unavailable;
    private final String courseCode;
    private final String courseTitle;
    private final String group;
    private final String lecturer;

    public Session(String day, String venue, String startTime, int periods,
                   boolean unavailable, String courseCode, String courseTitle,
                   String group, String lecturer) {
        this.day = day;
        this.venue = venue;
        this.startTime = startTime;
        this.periods = periods;
        this.unavailable = unavailable;
        this.courseCode = courseCode == null ? "" : courseCode;
        this.courseTitle = courseTitle == null ? "" : courseTitle;
        this.group = group == null ? "" : group;
        this.lecturer = lecturer == null ? "" : lecturer;
    }

    public String getDay() {
        return day;
    }

    public String getVenue() {
        return venue;
    }

    public String getStartTime() {
        return startTime;
    }

    public int getPeriods() {
        return periods;
    }

    public boolean isUnavailable() {
        return unavailable;
    }

    public String getCourseCode() {
        return courseCode;
    }

    public String getCourseTitle() {
        return courseTitle;
    }

    public String getGroup() {
        return group;
    }

    public String getLecturer() {
        return lecturer;
    }

    /** Text placed in a timetable cell, one fact per line. */
    public String details() {
        if (unavailable) {
            return "Unavailable";
        }
        StringBuilder text = new StringBuilder();
        text.append(courseCode);
        if (courseTitle.length() > 0) {
            text.append('\n').append(courseTitle);
        }
        if (group.length() > 0) {
            text.append('\n').append(group);
        }
        if (lecturer.length() > 0) {
            text.append('\n').append(lecturer);
        }
        return text.toString();
    }
}
