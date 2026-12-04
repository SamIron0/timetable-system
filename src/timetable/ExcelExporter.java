package timetable;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/** Writes the timetable as an Excel workbook, one sheet for each day. */
public final class ExcelExporter {
    private ExcelExporter() {
    }

    public static void write(Timetable table, Path path) throws IOException {
        Map<String, String> files = new LinkedHashMap<String, String>();
        files.put("[Content_Types].xml", contentTypes());
        files.put("_rels/.rels", rootRels());
        files.put("xl/workbook.xml", workbook());
        files.put("xl/_rels/workbook.xml.rels", workbookRels());
        files.put("xl/styles.xml", styles());
        for (int i = 0; i < Timetable.DAYS.length; i++) {
            files.put("xl/worksheets/sheet" + (i + 1) + ".xml", sheet(table, Timetable.DAYS[i]));
        }

        ZipOutputStream zip = new ZipOutputStream(Files.newOutputStream(path));
        try {
            for (Map.Entry<String, String> entry : files.entrySet()) {
                zip.putNextEntry(new ZipEntry(entry.getKey()));
                zip.write(entry.getValue().getBytes(StandardCharsets.UTF_8));
                zip.closeEntry();
            }
        } finally {
            zip.close();
        }
    }

    private static String sheet(Timetable table, String day) {
        List<String> slots = table.getSlots(day);
        int columns = 1 + slots.size();
        List<String> merges = new ArrayList<String>();
        StringBuilder rows = new StringBuilder();
        int row = 1;

        rows.append(textRow(row, 22, columns, "Babcock University - Computer Science", 1));
        merges.add("A" + row + ":" + columnName(columns) + row);
        row++;

        rows.append(textRow(row, 20, columns, day, 2));
        merges.add("A" + row + ":" + columnName(columns) + row);
        row++;

        String[] headers = new String[columns];
        headers[0] = "VENUE";
        for (int i = 0; i < slots.size(); i++) {
            headers[i + 1] = slots.get(i);
        }
        rows.append(cellsRow(row, 20, headers, 2));
        row++;

        List<String> venues = table.venuesOn(day);
        if (venues.isEmpty()) {
            String[] empty = new String[columns];
            empty[0] = "Nothing scheduled";
            for (int c = 1; c < columns; c++) {
                empty[c] = "";
            }
            rows.append(cellsRow(row, 24, empty, 3));
            merges.add("A" + row + ":" + columnName(columns) + row);
            row++;
        }

        for (int v = 0; v < venues.size(); v++) {
            String venue = venues.get(v);
            String[] values = new String[columns];
            boolean[] skip = new boolean[columns];
            values[0] = venue;
            for (int s = 0; s < slots.size(); s++) {
                Session session = table.sessionAt(day, venue, s);
                if (session == null) {
                    values[s + 1] = "";
                    continue;
                }
                int start = table.indexOfSlot(day, session.getStartTime());
                if (start != s) {
                    skip[s + 1] = true;
                    values[s + 1] = "";
                    continue;
                }
                values[s + 1] = session.details();
                if (session.getPeriods() > 1) {
                    int last = s + session.getPeriods();
                    merges.add(columnName(s + 2) + row + ":" + columnName(last + 1) + row);
                }
            }
            rows.append(dataRow(row, values, skip));
            row++;
        }

        StringBuilder sheet = new StringBuilder();
        sheet.append("<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>");
        sheet.append("<worksheet xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\">");
        sheet.append("<sheetPr><pageSetUpPr fitToPage=\"1\"/></sheetPr>");
        sheet.append("<cols>");
        sheet.append("<col min=\"1\" max=\"1\" width=\"24\" customWidth=\"1\"/>");
        sheet.append("<col min=\"2\" max=\"").append(columns).append("\" width=\"28\" customWidth=\"1\"/>");
        sheet.append("</cols>");
        sheet.append("<sheetData>");
        sheet.append(rows);
        sheet.append("</sheetData>");
        if (!merges.isEmpty()) {
            sheet.append("<mergeCells count=\"").append(merges.size()).append("\">");
            for (int i = 0; i < merges.size(); i++) {
                sheet.append("<mergeCell ref=\"").append(merges.get(i)).append("\"/>");
            }
            sheet.append("</mergeCells>");
        }
        sheet.append("<pageSetup orientation=\"landscape\" paperSize=\"9\" fitToWidth=\"1\" fitToHeight=\"1\"/>");
        sheet.append("</worksheet>");
        return sheet.toString();
    }

    private static String textRow(int row, int height, int columns, String text, int style) {
        String[] values = new String[columns];
        values[0] = text;
        for (int i = 1; i < columns; i++) {
            values[i] = "";
        }
        return cellsRow(row, height, values, style);
    }

    private static String cellsRow(int row, int height, String[] values, int style) {
        StringBuilder xml = new StringBuilder();
        xml.append("<row r=\"").append(row).append("\" ht=\"").append(height).append("\" customHeight=\"1\">");
        for (int i = 0; i < values.length; i++) {
            xml.append(cell(columnName(i + 1), row, values[i], style));
        }
        xml.append("</row>");
        return xml.toString();
    }

    private static String dataRow(int row, String[] values, boolean[] skip) {
        StringBuilder xml = new StringBuilder();
        xml.append("<row r=\"").append(row).append("\" ht=\"72\" customHeight=\"1\">");
        for (int i = 0; i < values.length; i++) {
            if (skip[i]) {
                continue;
            }
            xml.append(cell(columnName(i + 1), row, values[i], 3));
        }
        xml.append("</row>");
        return xml.toString();
    }

    private static String cell(String column, int row, String text, int style) {
        return "<c r=\"" + column + row + "\" t=\"inlineStr\" s=\"" + style + "\"><is><t xml:space=\"preserve\">"
                + xml(text) + "</t></is></c>";
    }

    private static String xml(String text) {
        if (text == null) {
            return "";
        }
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c == '&') {
                out.append("&amp;");
            } else if (c == '<') {
                out.append("&lt;");
            } else if (c == '>') {
                out.append("&gt;");
            } else if (c == '\n') {
                out.append("&#10;");
            } else {
                out.append(c);
            }
        }
        return out.toString();
    }

    private static String columnName(int number) {
        StringBuilder name = new StringBuilder();
        int value = number;
        while (value > 0) {
            value--;
            name.insert(0, (char) ('A' + (value % 26)));
            value = value / 26;
        }
        return name.toString();
    }

    private static String contentTypes() {
        StringBuilder xml = new StringBuilder();
        xml.append("<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>");
        xml.append("<Types xmlns=\"http://schemas.openxmlformats.org/package/2006/content-types\">");
        xml.append("<Default Extension=\"rels\" ContentType=\"application/vnd.openxmlformats-package.relationships+xml\"/>");
        xml.append("<Default Extension=\"xml\" ContentType=\"application/xml\"/>");
        xml.append("<Override PartName=\"/xl/workbook.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.main+xml\"/>");
        xml.append("<Override PartName=\"/xl/styles.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.styles+xml\"/>");
        for (int i = 1; i <= Timetable.DAYS.length; i++) {
            xml.append("<Override PartName=\"/xl/worksheets/sheet").append(i);
            xml.append(".xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml\"/>");
        }
        xml.append("</Types>");
        return xml.toString();
    }

    private static String rootRels() {
        return "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>"
                + "<Relationships xmlns=\"http://schemas.openxmlformats.org/package/2006/relationships\">"
                + "<Relationship Id=\"rId1\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument\" Target=\"xl/workbook.xml\"/>"
                + "</Relationships>";
    }

    private static String workbook() {
        StringBuilder xml = new StringBuilder();
        xml.append("<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>");
        xml.append("<workbook xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\" ");
        xml.append("xmlns:r=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships\">");
        xml.append("<sheets>");
        for (int i = 0; i < Timetable.DAYS.length; i++) {
            xml.append("<sheet name=\"").append(Timetable.DAYS[i]).append("\" sheetId=\"").append(i + 1);
            xml.append("\" r:id=\"rId").append(i + 1).append("\"/>");
        }
        xml.append("</sheets></workbook>");
        return xml.toString();
    }

    private static String workbookRels() {
        StringBuilder xml = new StringBuilder();
        xml.append("<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>");
        xml.append("<Relationships xmlns=\"http://schemas.openxmlformats.org/package/2006/relationships\">");
        for (int i = 1; i <= Timetable.DAYS.length; i++) {
            xml.append("<Relationship Id=\"rId").append(i);
            xml.append("\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet\" Target=\"worksheets/sheet");
            xml.append(i).append(".xml\"/>");
        }
        xml.append("<Relationship Id=\"rId").append(Timetable.DAYS.length + 1);
        xml.append("\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/styles\" Target=\"styles.xml\"/>");
        xml.append("</Relationships>");
        return xml.toString();
    }

    private static String styles() {
        return "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>"
                + "<styleSheet xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\">"
                + "<fonts count=\"3\">"
                + "<font><sz val=\"11\"/><name val=\"Calibri\"/></font>"
                + "<font><b/><sz val=\"14\"/><name val=\"Calibri\"/></font>"
                + "<font><b/><sz val=\"11\"/><name val=\"Calibri\"/></font>"
                + "</fonts>"
                + "<fills count=\"2\">"
                + "<fill><patternFill patternType=\"none\"/></fill>"
                + "<fill><patternFill patternType=\"gray125\"/></fill>"
                + "</fills>"
                + "<borders count=\"2\">"
                + "<border><left/><right/><top/><bottom/><diagonal/></border>"
                + "<border>"
                + "<left style=\"thin\"/><right style=\"thin\"/><top style=\"thin\"/><bottom style=\"thin\"/><diagonal/>"
                + "</border>"
                + "</borders>"
                + "<cellStyleXfs count=\"1\"><xf numFmtId=\"0\" fontId=\"0\" fillId=\"0\" borderId=\"0\"/></cellStyleXfs>"
                + "<cellXfs count=\"4\">"
                + "<xf numFmtId=\"0\" fontId=\"0\" fillId=\"0\" borderId=\"0\" xfId=\"0\"/>"
                + "<xf numFmtId=\"0\" fontId=\"1\" fillId=\"0\" borderId=\"0\" xfId=\"0\" applyFont=\"1\" applyAlignment=\"1\">"
                + "<alignment vertical=\"center\"/></xf>"
                + "<xf numFmtId=\"0\" fontId=\"2\" fillId=\"0\" borderId=\"1\" xfId=\"0\" applyFont=\"1\" applyBorder=\"1\" applyAlignment=\"1\">"
                + "<alignment horizontal=\"center\" vertical=\"center\" wrapText=\"1\"/></xf>"
                + "<xf numFmtId=\"0\" fontId=\"0\" fillId=\"0\" borderId=\"1\" xfId=\"0\" applyBorder=\"1\" applyAlignment=\"1\">"
                + "<alignment vertical=\"top\" wrapText=\"1\"/></xf>"
                + "</cellXfs>"
                + "</styleSheet>";
    }
}
