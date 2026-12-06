package oes.util;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;

/**
 * Reads the first sheet of an Excel .xlsx file, or a .csv file, into rows of text cells.
 *
 * An .xlsx file is a ZIP archive of XML files, so no extra library is needed:
 *   xl/workbook.xml           lists the sheets (we take the first)
 *   xl/_rels/workbook.xml.rels says which file holds that sheet
 *   xl/sharedStrings.xml      holds the text; cells refer to it by number
 *   xl/worksheets/sheetN.xml  holds the rows and cells
 * Uploads are untrusted, so the XML parser refuses DOCTYPEs (no XXE) and sizes are capped.
 */
public final class SheetReader {

    /** One spreadsheet row: its row number as Excel shows it, and its cells from column A. */
    public static final class Row {
        private final int number;
        private final List<String> cells;

        Row(int number, List<String> cells) {
            this.number = number;
            this.cells = cells;
        }

        public int getNumber() { return number; }

        /** The cell in this column (0 = A), trimmed; "" when it is empty. */
        public String cell(int column) {
            return column < cells.size() && cells.get(column) != null ? cells.get(column).trim() : "";
        }

        public boolean isBlank() {
            for (String c : cells) {
                if (c != null && !c.trim().isEmpty()) {
                    return false;
                }
            }
            return true;
        }
    }

    private static final long MAX_ENTRY_BYTES = 20L * 1024 * 1024;
    private static final long MAX_TOTAL_BYTES = 60L * 1024 * 1024;
    private static final int MAX_ENTRIES = 2000;
    private static final String NS_MAIN = "http://schemas.openxmlformats.org/spreadsheetml/2006/main";
    private static final String NS_REL = "http://schemas.openxmlformats.org/officeDocument/2006/relationships";

    private SheetReader() { }

    /** Reads an .xlsx or .csv file, chosen by its name. Throws IOException with a readable message. */
    public static List<Row> read(byte[] data, String fileName) throws IOException {
        String name = fileName == null ? "" : fileName.toLowerCase();
        if (name.endsWith(".csv")) {
            return readCsv(data);
        }
        if (name.endsWith(".xls")) {
            throw new IOException("Old .xls files are not supported. In Excel choose File > Save As > Excel Workbook (.xlsx).");
        }
        if (!name.endsWith(".xlsx")) {
            throw new IOException("Upload an Excel .xlsx file (or a .csv file).");
        }
        return readXlsx(data);
    }

    // ------------------------------------------------------------------ xlsx
    private static List<Row> readXlsx(byte[] data) throws IOException {
        Map<String, byte[]> files = unzip(data);
        byte[] workbook = files.get("xl/workbook.xml");
        if (workbook == null) {
            throw new IOException("That file is not a valid Excel workbook.");
        }
        String sheetPath = firstSheetPath(parse(workbook), files.get("xl/_rels/workbook.xml.rels"));
        byte[] sheet = files.get(sheetPath);
        if (sheet == null) {
            throw new IOException("The first sheet of the workbook could not be found.");
        }
        List<String> shared = sharedStrings(files.get("xl/sharedStrings.xml"));
        return rows(parse(sheet), shared);
    }

    private static Map<String, byte[]> unzip(byte[] data) throws IOException {
        Map<String, byte[]> files = new HashMap<String, byte[]>();
        long total = 0;
        int entries = 0;
        try (ZipInputStream zip = new ZipInputStream(new ByteArrayInputStream(data))) {
            ZipEntry entry;
            while ((entry = zip.getNextEntry()) != null) {
                if (++entries > MAX_ENTRIES) {
                    throw new IOException("That file has too many parts to be a normal Excel workbook.");
                }
                String name = entry.getName();
                if (entry.isDirectory() || !name.startsWith("xl/") || !name.endsWith(".xml") && !name.endsWith(".rels")) {
                    continue;
                }
                ByteArrayOutputStream out = new ByteArrayOutputStream();
                byte[] buffer = new byte[8192];
                int n;
                long size = 0;
                while ((n = zip.read(buffer)) > 0) {
                    size += n;
                    total += n;
                    if (size > MAX_ENTRY_BYTES || total > MAX_TOTAL_BYTES) {   // stops "zip bombs"
                        throw new IOException("That workbook is too large to import.");
                    }
                    out.write(buffer, 0, n);
                }
                files.put(name, out.toByteArray());
            }
        } catch (IllegalArgumentException e) {
            throw new IOException("That file is not a valid Excel workbook.");
        }
        if (files.isEmpty()) {
            throw new IOException("That file is not a valid Excel workbook.");
        }
        return files;
    }

    private static String firstSheetPath(Document workbook, byte[] rels) throws IOException {
        NodeList sheets = workbook.getElementsByTagNameNS(NS_MAIN, "sheet");
        if (sheets.getLength() == 0) {
            throw new IOException("The workbook has no sheets.");
        }
        String relId = ((Element) sheets.item(0)).getAttributeNS(NS_REL, "id");
        if (rels != null) {
            NodeList list = parse(rels).getElementsByTagNameNS("*", "Relationship");
            for (int i = 0; i < list.getLength(); i++) {
                Element r = (Element) list.item(i);
                if (r.getAttribute("Id").equals(relId)) {
                    String target = r.getAttribute("Target");
                    return target.startsWith("/") ? target.substring(1) : "xl/" + target;
                }
            }
        }
        return "xl/worksheets/sheet1.xml";
    }

    private static List<String> sharedStrings(byte[] xml) throws IOException {
        List<String> strings = new ArrayList<String>();
        if (xml == null) {
            return strings;
        }
        NodeList items = parse(xml).getElementsByTagNameNS(NS_MAIN, "si");
        for (int i = 0; i < items.getLength(); i++) {
            strings.add(text((Element) items.item(i)));
        }
        return strings;
    }

    private static List<Row> rows(Document sheet, List<String> shared) {
        List<Row> rows = new ArrayList<Row>();
        NodeList rowNodes = sheet.getElementsByTagNameNS(NS_MAIN, "row");
        for (int i = 0; i < rowNodes.getLength(); i++) {
            Element rowEl = (Element) rowNodes.item(i);
            int number = parseInt(rowEl.getAttribute("r"), i + 1);
            List<String> cells = new ArrayList<String>();
            NodeList cellNodes = rowEl.getElementsByTagNameNS(NS_MAIN, "c");
            for (int j = 0; j < cellNodes.getLength(); j++) {
                Element c = (Element) cellNodes.item(j);
                int column = columnIndex(c.getAttribute("r"), cells.size());
                if (column > 50) {
                    continue;   // far beyond the columns we use
                }
                while (cells.size() <= column) {
                    cells.add("");
                }
                cells.set(column, cellValue(c, shared));
            }
            rows.add(new Row(number, cells));
        }
        return rows;
    }

    private static String cellValue(Element c, List<String> shared) {
        String type = c.getAttribute("t");
        if (type.equals("inlineStr")) {
            NodeList is = c.getElementsByTagNameNS(NS_MAIN, "is");
            return is.getLength() == 0 ? "" : text((Element) is.item(0));
        }
        NodeList v = c.getElementsByTagNameNS(NS_MAIN, "v");
        String raw = v.getLength() == 0 ? "" : v.item(0).getTextContent();
        switch (type) {
            case "s":
                int index = parseInt(raw, -1);
                return index >= 0 && index < shared.size() ? shared.get(index) : "";
            case "b":
                return raw.equals("1") ? "TRUE" : "FALSE";
            case "str":
            case "e":
                return raw;
            default:
                return number(raw);
        }
    }

    /** Whole numbers come back as "2", not "2.0". */
    private static String number(String raw) {
        try {
            double d = Double.parseDouble(raw);
            if (d == Math.rint(d) && Math.abs(d) < 1e15) {
                return String.valueOf((long) d);
            }
            return raw;
        } catch (NumberFormatException e) {
            return raw;
        }
    }

    /** The text of a string item: all of its <t> parts joined (rich text has several). */
    private static String text(Element si) {
        StringBuilder b = new StringBuilder();
        NodeList ts = si.getElementsByTagNameNS(NS_MAIN, "t");
        for (int i = 0; i < ts.getLength(); i++) {
            Node parent = ts.item(i).getParentNode();
            if (parent != null && "rPh".equals(parent.getLocalName())) {
                continue;   // phonetic guide text, not part of the cell
            }
            b.append(ts.item(i).getTextContent());
        }
        return b.toString();
    }

    /** "C7" -> 2. Falls back to the next column when a cell has no reference. */
    private static int columnIndex(String ref, int fallback) {
        int col = 0;
        int i = 0;
        while (i < ref.length() && Character.isLetter(ref.charAt(i))) {
            col = col * 26 + (Character.toUpperCase(ref.charAt(i)) - 'A' + 1);
            i++;
        }
        return i == 0 ? fallback : col - 1;
    }

    private static int parseInt(String s, int fallback) {
        try {
            return Integer.parseInt(s.trim());
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    private static Document parse(byte[] xml) throws IOException {
        try {
            DocumentBuilderFactory f = DocumentBuilderFactory.newInstance();
            f.setNamespaceAware(true);
            f.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);   // blocks XXE attacks
            f.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
            f.setXIncludeAware(false);
            f.setExpandEntityReferences(false);
            DocumentBuilder builder = f.newDocumentBuilder();
            builder.setErrorHandler(null);
            return builder.parse(new ByteArrayInputStream(xml));
        } catch (ParserConfigurationException | SAXException e) {
            throw new IOException("That file is not a valid Excel workbook.");
        }
    }

    // ------------------------------------------------------------------- csv
    /** Comma-separated values, with "quoted, fields" and "" for a quote inside a field. */
    private static List<Row> readCsv(byte[] data) throws IOException {
        String text = new String(data, StandardCharsets.UTF_8);
        if (text.startsWith("﻿")) {
            text = text.substring(1);   // Excel's "CSV UTF-8" adds a byte-order mark
        }
        List<Row> rows = new ArrayList<Row>();
        List<String> cells = new ArrayList<String>();
        StringBuilder cell = new StringBuilder();
        boolean quoted = false;
        int rowNumber = 1;
        for (int i = 0; i < text.length(); i++) {
            char ch = text.charAt(i);
            if (quoted) {
                if (ch == '"' && i + 1 < text.length() && text.charAt(i + 1) == '"') {
                    cell.append('"');
                    i++;
                } else if (ch == '"') {
                    quoted = false;
                } else {
                    cell.append(ch);
                }
            } else if (ch == '"' && cell.length() == 0) {
                quoted = true;
            } else if (ch == ',') {
                cells.add(cell.toString());
                cell.setLength(0);
            } else if (ch == '\n' || ch == '\r') {
                if (ch == '\r' && i + 1 < text.length() && text.charAt(i + 1) == '\n') {
                    i++;
                }
                cells.add(cell.toString());
                cell.setLength(0);
                rows.add(new Row(rowNumber++, cells));
                cells = new ArrayList<String>();
            } else {
                cell.append(ch);
            }
        }
        if (cell.length() > 0 || !cells.isEmpty()) {
            cells.add(cell.toString());
            rows.add(new Row(rowNumber, cells));
        }
        return rows;
    }

    /** Reads a whole stream, refusing anything larger than maxBytes. */
    public static byte[] readAll(InputStream in, long maxBytes) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buffer = new byte[8192];
        int n;
        long total = 0;
        while ((n = in.read(buffer)) > 0) {
            total += n;
            if (total > maxBytes) {
                throw new IOException("That file is too large.");
            }
            out.write(buffer, 0, n);
        }
        return out.toByteArray();
    }
}
