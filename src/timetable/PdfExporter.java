package timetable;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Writes the timetable as a plain PDF, one page for each day. */
public final class PdfExporter {
    private PdfExporter() {
    }

    public static void write(Timetable table, Path path) throws IOException {
        List<String> streams = new ArrayList<String>();
        List<float[]> boxes = new ArrayList<float[]>();
        for (int i = 0; i < Timetable.DAYS.length; i++) {
            Page page = drawDay(table, Timetable.DAYS[i]);
            streams.add(page.ops.toString());
            boxes.add(new float[] {page.width, page.height});
        }
        Files.write(path, document(streams, boxes));
    }

    private static Page drawDay(Timetable table, String day) {
        List<String> slots = table.getSlots(day);
        List<String> venues = table.venuesOn(day);
        float margin = 36;
        float venueWidth = 130;
        float slotWidth = 92;
        float width = margin * 2 + venueWidth + slots.size() * slotWidth;
        float font = 8;
        float line = font + 2;

        float[] rowHeights = new float[venues.size()];
        float tableHeight = 22;
        for (int v = 0; v < venues.size(); v++) {
            rowHeights[v] = rowHeight(table, day, venues.get(v), slots, slotWidth, font, line);
            tableHeight += rowHeights[v];
        }
        if (venues.isEmpty()) {
            tableHeight += 28;
        }
        float height = margin + 52 + tableHeight + margin;

        Page page = new Page(width, height);
        page.lineWidth(0.6f);
        float y = height - margin;
        page.text("F2", margin, y - 14, 14, "Babcock University - Computer Science");
        y -= 28;
        page.text("F2", margin, y - 12, 12, day);
        y -= 22;

        float tableTop = y;
        float x0 = margin;
        drawHeader(page, x0, tableTop, venueWidth, slotWidth, slots, font);
        float cursor = tableTop - 22;

        if (venues.isEmpty()) {
            page.rect(x0, cursor - 28, venueWidth + slots.size() * slotWidth, 28);
            page.text("F1", x0 + 6, cursor - 18, 10, "Nothing scheduled");
            return page;
        }

        for (int v = 0; v < venues.size(); v++) {
            float rowHeight = rowHeights[v];
            float rowBottom = cursor - rowHeight;
            String venue = venues.get(v);
            page.rect(x0, rowBottom, venueWidth, rowHeight);
            page.wrapped("F1", x0 + 4, cursor - 4 - font, venueWidth - 8, font, line, venue);

            int slot = 0;
            while (slot < slots.size()) {
                Session session = table.sessionAt(day, venue, slot);
                int span = 1;
                String text = "";
                if (session != null) {
                    int start = table.indexOfSlot(day, session.getStartTime());
                    span = session.getPeriods();
                    if (start != slot) {
                        slot++;
                        continue;
                    }
                    text = session.details();
                }
                float cellWidth = slotWidth * span;
                float cellX = x0 + venueWidth + slot * slotWidth;
                page.rect(cellX, rowBottom, cellWidth, rowHeight);
                if (text.length() > 0) {
                    page.wrapped("F1", cellX + 3, cursor - 3 - font, cellWidth - 6, font, line, text);
                }
                slot += span;
            }
            cursor = rowBottom;
        }
        return page;
    }

    private static void drawHeader(Page page, float x, float top, float venueWidth,
                                   float slotWidth, List<String> slots, float font) {
        float height = 22;
        float bottom = top - height;
        page.rect(x, bottom, venueWidth, height);
        page.text("F2", x + 4, bottom + 7, font, "VENUE");
        for (int i = 0; i < slots.size(); i++) {
            float cellX = x + venueWidth + i * slotWidth;
            page.rect(cellX, bottom, slotWidth, height);
            page.text("F2", cellX + 4, bottom + 7, font, slots.get(i));
        }
    }

    private static float rowHeight(Timetable table, String day, String venue, List<String> slots,
                                   float slotWidth, float font, float line) {
        int most = wrap(venue, 16).size();
        for (int s = 0; s < slots.size(); s++) {
            Session session = table.sessionAt(day, venue, s);
            if (session == null) {
                continue;
            }
            if (table.indexOfSlot(day, session.getStartTime()) != s) {
                continue;
            }
            float cellWidth = slotWidth * session.getPeriods() - 6;
            int maxChars = Math.max(8, (int) (cellWidth / (font * 0.52f)));
            int count = wrap(session.details(), maxChars).size();
            if (count > most) {
                most = count;
            }
        }
        return Math.max(28, 8 + most * line);
    }

    static List<String> wrap(String text, int maxChars) {
        List<String> lines = new ArrayList<String>();
        String[] paragraphs = text.split("\n", -1);
        for (int p = 0; p < paragraphs.length; p++) {
            String paragraph = paragraphs[p];
            if (paragraph.length() == 0) {
                lines.add("");
                continue;
            }
            String[] words = paragraph.split(" ");
            StringBuilder line = new StringBuilder();
            for (int w = 0; w < words.length; w++) {
                String word = words[w];
                while (word.length() > maxChars) {
                    if (line.length() > 0) {
                        lines.add(line.toString());
                        line.setLength(0);
                    }
                    lines.add(word.substring(0, maxChars));
                    word = word.substring(maxChars);
                }
                String trial = line.length() == 0 ? word : line + " " + word;
                if (trial.length() <= maxChars) {
                    line.setLength(0);
                    line.append(trial);
                } else {
                    lines.add(line.toString());
                    line.setLength(0);
                    line.append(word);
                }
            }
            if (line.length() > 0) {
                lines.add(line.toString());
            }
        }
        if (lines.isEmpty()) {
            lines.add("");
        }
        return lines;
    }

    private static byte[] document(List<String> streams, List<float[]> boxes) {
        int pageCount = streams.size();
        // objects: 1 catalog, 2 pages, 3 font, 4 bold font, then page + content pairs
        int objectCount = 4 + pageCount * 2;
        StringBuilder[] objects = new StringBuilder[objectCount + 1];

        StringBuilder kids = new StringBuilder();
        for (int i = 0; i < pageCount; i++) {
            int pageId = 5 + i * 2;
            int contentId = pageId + 1;
            if (i > 0) {
                kids.append(" ");
            }
            kids.append(pageId).append(" 0 R");
            float[] box = boxes.get(i);
            objects[pageId] = new StringBuilder();
            objects[pageId].append("<< /Type /Page /Parent 2 0 R /MediaBox [0 0 ")
                    .append(num(box[0])).append(" ").append(num(box[1]))
                    .append("] /Contents ").append(contentId)
                    .append(" 0 R /Resources << /Font << /F1 3 0 R /F2 4 0 R >> >> >>");
            objects[contentId] = new StringBuilder();
            String stream = streams.get(i);
            objects[contentId].append("<< /Length ").append(stream.length()).append(" >>\nstream\n")
                    .append(stream).append("endstream");
        }

        objects[1] = new StringBuilder("<< /Type /Catalog /Pages 2 0 R >>");
        objects[2] = new StringBuilder("<< /Type /Pages /Count " + pageCount + " /Kids [" + kids + "] >>");
        objects[3] = new StringBuilder("<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica >>");
        objects[4] = new StringBuilder("<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica-Bold >>");

        StringBuilder pdf = new StringBuilder();
        pdf.append("%PDF-1.4\n");
        int[] offsets = new int[objectCount + 1];
        for (int id = 1; id <= objectCount; id++) {
            offsets[id] = pdf.length();
            pdf.append(id).append(" 0 obj\n").append(objects[id]).append("\nendobj\n");
        }
        int xref = pdf.length();
        pdf.append("xref\n0 ").append(objectCount + 1).append("\n");
        pdf.append("0000000000 65535 f \n");
        for (int id = 1; id <= objectCount; id++) {
            pdf.append(String.format(Locale.US, "%010d 00000 n \n", offsets[id]));
        }
        pdf.append("trailer << /Size ").append(objectCount + 1).append(" /Root 1 0 R >>\n");
        pdf.append("startxref\n").append(xref).append("\n%%EOF\n");
        return pdf.toString().getBytes(StandardCharsets.US_ASCII);
    }

    private static String num(float value) {
        return String.format(Locale.US, "%.2f", value);
    }

    private static final class Page {
        final float width;
        final float height;
        final StringBuilder ops = new StringBuilder();

        Page(float width, float height) {
            this.width = width;
            this.height = height;
        }

        void lineWidth(float width) {
            ops.append(num(width)).append(" w\n");
        }

        void rect(float x, float y, float w, float h) {
            ops.append(num(x)).append(" ").append(num(y)).append(" ")
                    .append(num(w)).append(" ").append(num(h)).append(" re S\n");
        }

        void text(String font, float x, float y, float size, String value) {
            ops.append("BT /").append(font).append(" ").append(num(size)).append(" Tf ")
                    .append(num(x)).append(" ").append(num(y)).append(" Td (")
                    .append(escape(value)).append(") Tj ET\n");
        }

        void wrapped(String font, float x, float baseline, float width, float size, float line, String value) {
            int maxChars = Math.max(8, (int) (width / (size * 0.52f)));
            List<String> lines = wrap(value, maxChars);
            for (int i = 0; i < lines.size(); i++) {
                text(font, x, baseline - i * line, size, lines.get(i));
            }
        }
    }

    private static String escape(String value) {
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            if (c == '\\' || c == '(' || c == ')') {
                out.append('\\').append(c);
            } else if (c >= 32 && c <= 126) {
                out.append(c);
            } else {
                out.append('?');
            }
        }
        return out.toString();
    }
}
