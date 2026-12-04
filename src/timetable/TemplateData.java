package timetable;

/**
 * The classes copied from the Babcock Computer Science physical timetable.
 * A session with more than one period fills neighbouring time columns,
 * the same way a wide cell does on that sheet.
 */
public final class TemplateData {
    private TemplateData() {
    }

    public static Timetable create() {
        Timetable table = new Timetable();

        table.addVenue("Unnamed venue");
        table.addVenue("BUCODEL Lab1");
        table.addVenue("BUCODEL Room 1");
        table.addVenue("BUCODEL Room 2");
        table.addVenue("New Horizon Rm3");
        table.addVenue("New Horizon Rm4");
        table.addVenue("GEDS");
        table.addVenue("New Horizon Rm1");
        table.addVenue("??");
        table.addVenue("BUCODEL Lab2");
        table.addVenue("CIT");
        table.addVenue("New Horizon Rm5");

        table.addCourse(new Course("BU-GST317", "Fundamentals of Christian Faith"));
        table.addCourse(new Course("ITGY307/BU-CSC307", "Linux System Admin"));
        table.addCourse(new Course("CSC309", "Artificial Intelligent"));
        table.addCourse(new Course("CSC301", "Data Structures"));
        table.addCourse(new Course("BIS/CHAPEL", "SEMINAR"));
        table.addCourse(new Course("BU-CSC-313", "OOP Techniques & Lang"));
        table.addCourse(new Course("BU-CSC333", "Database System Design"));
        table.addCourse(new Course("ICT305", "Data Comm System & Network"));
        table.addCourse(new Course("ICT 305/COSC335", "Data Comm System & Network"));
        table.addCourse(new Course("BU-CSCC333", "Database System"));

        table.addLecturer("Chintuwa, Sydney");
        table.addLecturer("IDEPEFO Felix");
        table.addLecturer("ONAMADE Adetoye");
        table.addLecturer("UDOSEN Alfred");
        table.addLecturer("Ayeni, Emmanuel");
        table.addLecturer("AKINWUNMI Damilare");
        table.addLecturer("NZENWATA Jerry");
        table.addLecturer("ADEWUYI Joseph");
        table.addLecturer("Famodimu Sefunmi");
        table.addLecturer("EZE Monday");
        table.addLecturer("OLADIPO Sunday");

        // Monday
        put(table, "Monday", "Unnamed venue", "10-10:50", 1,
                "BU-GST317", "Fund of Christian Faith", "CS - Grp C & D", "Chintuwa, Sydney");
        put(table, "Monday", "BUCODEL Lab1", "11-11:50", 2,
                "ITGY307/BU-CSC307", "Linux System Admin", "CS-GrpA & B", "IDEPEFO Felix");
        put(table, "Monday", "BUCODEL Lab1", "2-2:50", 2,
                "ITGY307/BU-CSC307", "Linux System Admin", "CS-GrpC & D", "IDEPEFO Felix");
        put(table, "Monday", "BUCODEL Room 1", "7-7:50", 2,
                "CSC309", "Artificial Intelligent", "CS-GrpC & D", "ONAMADE Adetoye");
        block(table, "Monday", "BUCODEL Room 1", "2-2:50", 2);
        put(table, "Monday", "BUCODEL Room 2", "7-7:50", 2,
                "CSC301", "Data Structures", "CS-GrpA & B", "UDOSEN Alfred");
        block(table, "Monday", "BUCODEL Room 2", "10-10:50", 5);
        put(table, "Monday", "New Horizon Rm3", "9-9:50", 1,
                "BIS/CHAPEL", "SEMINAR", "", "");
        block(table, "Monday", "New Horizon Rm3", "10-10:50", 5);
        put(table, "Monday", "New Horizon Rm4", "7-7:50", 2,
                "CSC309", "Artificial Intelligent", "CS-Grp D", "ONAMADE Adetoye");
        block(table, "Monday", "New Horizon Rm4", "10-10:50", 1);
        put(table, "Monday", "New Horizon Rm4", "11-11:50", 2,
                "CSC309", "Artificial Intelligent", "CS-Grp C", "ONAMADE Adetoye");
        block(table, "Monday", "New Horizon Rm4", "2-2:50", 2);

        // Tuesday
        put(table, "Tuesday", "GEDS", "11-11:50", 2,
                "BU-GST317", "Fundamentals of Christian Faith", "CS - Grp A & B", "Ayeni, Emmanuel");
        put(table, "Tuesday", "GEDS", "2-2:50", 2,
                "BU-GST317", "Fundamentals of Christian Faith", "CS - Grp C & D", "Chintuwa, Sydney");
        put(table, "Tuesday", "BUCODEL Room 1", "9-9:50", 2,
                "BU-CSC-313", "OOP Techniques & Lang", "CS-GrpA & B", "AKINWUNMI Damilare");
        put(table, "Tuesday", "BUCODEL Room 1", "4-4:50", 2,
                "BU-CSC-313", "OOP Techniques & Lang", "CS-GrpC & D", "AKINWUNMI Damilare");
        block(table, "Tuesday", "New Horizon Rm1", "10-10:50", 2);
        put(table, "Tuesday", "New Horizon Rm1", "2-2:50", 2,
                "CSC309", "Artificial Intelligence", "CS-Grp B", "NZENWATA Jerry");
        block(table, "Tuesday", "??", "11-11:50", 2);
        put(table, "Tuesday", "??", "2-2:50", 2,
                "BU-CSC333", "Database System Design", "CS-GrpA", "IDEPEFO Felix");
        block(table, "Tuesday", "??", "4-4:50", 1);

        // Wednesday
        put(table, "Wednesday", "GEDS", "10-10:50", 1,
                "BU-GST317", "Fund of Christian Faith", "CS - Grp A & B", "Ayeni, Emmanuel");
        put(table, "Wednesday", "BUCODEL Lab2", "9-9:50", 2,
                "BU-CSC333", "Database System Design", "CS-Grp C & D", "AKINWUNMI Damilare");
        put(table, "Wednesday", "BUCODEL Lab2", "11-11:50", 2,
                "ICT305", "Data Comm System & Network", "CS-GrpA & B", "ADEWUYI Joseph");

        // Thursday
        block(table, "Thursday", "BUCODEL Lab1", "11-11:50", 2);
        put(table, "Thursday", "BUCODEL Lab1", "2-2:50", 2,
                "ICT 305/COSC335", "Data Comm System & Network", "CS-Grp C&D", "Famodimu Sefunmi");
        put(table, "Thursday", "CIT", "8-8:50", 1,
                "BU-CSC-313", "OOP Techniques", "CS-Grp A", "EZE Monday");
        put(table, "Thursday", "CIT", "9-9:50", 1,
                "BU-CSC-313", "OOP Techniques", "CS-Grp B", "EZE Monday");
        put(table, "Thursday", "CIT", "11-11:50", 2,
                "CSC301", "Data Structures", "CS-GrpC & D", "UDOSEN Alfred");
        block(table, "Thursday", "CIT", "2-2:50", 2);
        put(table, "Thursday", "New Horizon Rm1", "11-11:50", 1,
                "BU-CSCC333", "Database System", "CS-GrpB", "OLADIPO Sunday");
        put(table, "Thursday", "New Horizon Rm5", "11-11:50", 2,
                "CSC309", "Artificial Intelligent", "CS-Grp A", "OLADIPO Sunday");
        put(table, "Thursday", "New Horizon Rm5", "2-2:50", 2,
                "CSC309", "Artificial Intelligent", "CS-Grp B", "NZENWATA Jerry");

        // Friday is empty on the template.
        return table;
    }

    private static void put(Timetable table, String day, String venue, String time, int periods,
                            String code, String title, String group, String lecturer) {
        table.addSession(new Session(day, venue, time, periods, false, code, title, group, lecturer));
    }

    private static void block(Timetable table, String day, String venue, String time, int periods) {
        table.addSession(new Session(day, venue, time, periods, true, "", "", "", ""));
    }
}
