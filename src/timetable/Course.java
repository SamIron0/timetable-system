package timetable;

/** A course code and its title. */
public class Course {
    private final String code;
    private final String title;

    public Course(String code, String title) {
        this.code = code;
        this.title = title;
    }

    public String getCode() {
        return code;
    }

    public String getTitle() {
        return title;
    }

    public String toString() {
        return code + " - " + title;
    }
}
