# Babcock CS Timetable

A simple Java program for the Computer Science course, venue, and lecturer timetable. It opens with the classes from the Babcock physical timetable.

## Run

You need Java installed. From this folder:

```bash
./run.sh
```

## Use

Pick a day at the top. Each row is a venue and each column is a period.

- **Add class**, **Edit class**, and **Remove** change the grid.
- **Courses / venues / lecturers** edits those lists.
- **Save** writes `timetable.txt`. The next time you run the program, it loads that file.
- **Export Excel** and **Export PDF** save the timetable.

A class can cover more than one period. Set Periods to 2 to fill two columns. Unavailable means that room cannot take a class at that time.

If a venue, lecturer, or student group is already booked, the program warns you before saving.
