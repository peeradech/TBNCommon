package tbncommon;

import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Set;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

import org.apache.poi.poifs.filesystem.DirectoryNode;
import org.apache.poi.poifs.filesystem.POIFSFileSystem;

/**
 * Content-based (magic byte) file type detection used by IsMatchFileType and IsMatchMimeType.
 *
 * Detection never trusts the file name. When the content is not recognised the result is
 * {@link FileType#UNKNOWN}, which matches nothing, so validations fail closed.
 */
public final class FileTypeDetector
{
    /** Bytes inspected for signatures and text heuristics. */
    private static final int HEADER_SIZE = 8192;
    /** Upper bound on ZIP entries inspected when classifying OOXML packages. */
    private static final int MAX_ZIP_ENTRIES = 2000;
    /** Upper bound on decompressed bytes read while classifying a ZIP (zip bomb protection). */
    private static final long MAX_ZIP_INFLATED_BYTES = 100L * 1024 * 1024;

    private FileTypeDetector()
    {
    }

    public static final class FileType
    {
        public static final FileType UNKNOWN = new FileType("UNKNOWN", Collections.<String>emptySet(), Collections.<String>emptySet());

        private final String name;
        private final Set<String> extensions;
        private final Set<String> mimeTypes;

        FileType(String name, Set<String> extensions, Set<String> mimeTypes)
        {
            this.name = name;
            this.extensions = extensions;
            this.mimeTypes = mimeTypes;
        }

        public String getName()
        {
            return name;
        }

        public Set<String> getExtensions()
        {
            return extensions;
        }

        public Set<String> getMimeTypes()
        {
            return mimeTypes;
        }

        /** The primary MIME type, or an empty string when unknown. */
        public String getPrimaryMimeType()
        {
            return mimeTypes.isEmpty() ? "" : mimeTypes.iterator().next();
        }

        public boolean isUnknown()
        {
            return this == UNKNOWN;
        }

        /**
         * True when any token of the allow list (separated by ';', ',' or whitespace) equals one of this
         * type's extensions or MIME types, case-insensitively. A leading '.' on extensions is ignored.
         */
        public boolean matchesAny(String allowList)
        {
            if (isUnknown() || allowList == null)
                return false;
            for (String raw : allowList.split("[;,\\s]+")) {
                String token = raw.trim().toLowerCase(Locale.ROOT);
                if (token.startsWith("."))
                    token = token.substring(1);
                if (token.isEmpty())
                    continue;
                if (extensions.contains(token) || mimeTypes.contains(token))
                    return true;
            }
            return false;
        }

        @Override
        public String toString()
        {
            return name + " " + mimeTypes;
        }
    }

    private static FileType type(String name, String extensions, String... mimeTypes)
    {
        Set<String> ext = new LinkedHashSet<>();
        for (String e : extensions.split(";"))
            ext.add(e.toLowerCase(Locale.ROOT));
        Set<String> mime = new LinkedHashSet<>();
        for (String m : mimeTypes)
            mime.add(m.toLowerCase(Locale.ROOT));
        return new FileType(name, Collections.unmodifiableSet(ext), Collections.unmodifiableSet(mime));
    }

    public static final FileType PDF = type("PDF", "pdf;ai", "application/pdf");
    public static final FileType PNG = type("PNG", "png", "image/png");
    public static final FileType JPEG = type("JPEG", "jpg;jpeg;jpe", "image/jpeg");
    public static final FileType GIF = type("GIF", "gif", "image/gif");
    public static final FileType BMP = type("BMP", "bmp", "image/bmp");
    public static final FileType TIFF = type("TIFF", "tif;tiff", "image/tiff");
    public static final FileType WEBP = type("WEBP", "webp", "image/webp");
    public static final FileType HEIC = type("HEIC", "heic;heif", "image/heic", "image/heif");
    public static final FileType MP4 = type("MP4", "mp4;m4v", "video/mp4");
    public static final FileType MOV = type("MOV", "mov", "video/quicktime");
    public static final FileType M4A = type("M4A", "m4a", "audio/mp4");
    public static final FileType DOCX = type("DOCX", "docx;docm;dotx",
            "application/vnd.openxmlformats-officedocument.wordprocessingml.document", "application/zip");
    public static final FileType XLSX = type("XLSX", "xlsx;xlsm;xltx",
            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", "application/zip");
    public static final FileType PPTX = type("PPTX", "pptx;pptm;potx",
            "application/vnd.openxmlformats-officedocument.presentationml.presentation", "application/zip");
    public static final FileType ZIP = type("ZIP", "zip", "application/zip", "application/x-zip-compressed");
    public static final FileType DOC = type("DOC", "doc;dot", "application/msword");
    public static final FileType XLS = type("XLS", "xls;xlt", "application/vnd.ms-excel", "application/msword");
    public static final FileType PPT = type("PPT", "ppt;pot;pps", "application/vnd.ms-powerpoint", "application/msword");
    public static final FileType MSG = type("MSG", "msg", "application/vnd.ms-outlook");
    public static final FileType VSD = type("VSD", "vsd", "application/vnd.visio");
    public static final FileType OLE2 = type("OLE2", "msi", "application/x-ole-storage");
    public static final FileType RTF = type("RTF", "rtf", "application/rtf", "text/rtf");
    public static final FileType SVG = type("SVG", "svg", "image/svg+xml");
    public static final FileType HTML = type("HTML", "html;htm", "text/html");
    public static final FileType XML = type("XML", "xml", "application/xml", "text/xml");
    public static final FileType TEXT = type("TXT", "txt;csv;log", "text/plain", "text/csv");

    /**
     * Detects the type of the given content. The stream is fully consumed only for ZIP/OLE2 containers;
     * the caller remains responsible for closing it.
     */
    public static FileType detect(InputStream input) throws IOException
    {
        if (input == null)
            return FileType.UNKNOWN;

        BufferedInputStream in = new BufferedInputStream(input, HEADER_SIZE);
        in.mark(HEADER_SIZE);
        byte[] header = in.readNBytes(HEADER_SIZE);
        in.reset();

        if (header.length == 0)
            return FileType.UNKNOWN;

        if (startsWith(header, 0, 0x25, 0x50, 0x44, 0x46, 0x2D)) // %PDF-
            return PDF;
        if (startsWith(header, 0, 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A))
            return PNG;
        if (startsWith(header, 0, 0xFF, 0xD8, 0xFF))
            return JPEG;
        if (startsWith(header, 0, 'G', 'I', 'F', '8', '7', 'a') || startsWith(header, 0, 'G', 'I', 'F', '8', '9', 'a'))
            return GIF;
        if (startsWith(header, 0, 'B', 'M') && header.length >= 14)
            return BMP;
        if (startsWith(header, 0, 0x49, 0x49, 0x2A, 0x00) || startsWith(header, 0, 0x4D, 0x4D, 0x00, 0x2A))
            return TIFF;
        if (startsWith(header, 0, 'R', 'I', 'F', 'F') && startsWith(header, 8, 'W', 'E', 'B', 'P'))
            return WEBP;
        if (startsWith(header, 4, 'f', 't', 'y', 'p'))
            return detectIsoMedia(header);
        if (startsWith(header, 0, 0x50, 0x4B, 0x03, 0x04))
            return detectZip(in);
        if (startsWith(header, 0, 0xD0, 0xCF, 0x11, 0xE0, 0xA1, 0xB1, 0x1A, 0xE1))
            return detectOle2(in);

        return detectText(header);
    }

    private static FileType detectIsoMedia(byte[] header)
    {
        if (header.length < 12)
            return FileType.UNKNOWN;
        String brand = new String(header, 8, 4, StandardCharsets.US_ASCII);
        switch (brand) {
            case "qt  ":
                return MOV;
            case "M4A ":
            case "M4B ":
                return M4A;
            case "heic":
            case "heix":
            case "hevc":
            case "heif":
            case "mif1":
            case "msf1":
                return HEIC;
            default:
                return MP4;
        }
    }

    private static FileType detectZip(InputStream in) throws IOException
    {
        boolean contentTypes = false, word = false, xl = false, ppt = false;
        try (ZipInputStream zip = new ZipInputStream(new NonClosingInputStream(in))) {
            ZipEntry entry;
            int count = 0;
            long inflated = 0;
            while ((entry = zip.getNextEntry()) != null && count++ < MAX_ZIP_ENTRIES) {
                String name = entry.getName();
                if ("[Content_Types].xml".equals(name))
                    contentTypes = true;
                else if (name.startsWith("word/"))
                    word = true;
                else if (name.startsWith("xl/"))
                    xl = true;
                else if (name.startsWith("ppt/"))
                    ppt = true;
                if (contentTypes && (word || xl || ppt))
                    break;
                // Drain the entry ourselves so the total decompressed size can be capped.
                byte[] buf = new byte[8192];
                int n;
                while ((n = zip.read(buf)) > 0) {
                    inflated += n;
                    if (inflated > MAX_ZIP_INFLATED_BYTES)
                        break;
                }
                if (inflated > MAX_ZIP_INFLATED_BYTES)
                    break;
            }
        } catch (IOException | IllegalArgumentException e) {
            // Corrupt archive: treat as unknown rather than as a valid ZIP.
            return FileType.UNKNOWN;
        }
        if (contentTypes) {
            if (word)
                return DOCX;
            if (xl)
                return XLSX;
            if (ppt)
                return PPTX;
        }
        return ZIP;
    }

    private static FileType detectOle2(InputStream in)
    {
        try (POIFSFileSystem fs = new POIFSFileSystem(new NonClosingInputStream(in))) {
            DirectoryNode root = fs.getRoot();
            if (root.hasEntry("WordDocument"))
                return DOC;
            if (root.hasEntry("Workbook") || root.hasEntry("WORKBOOK") || root.hasEntry("Book"))
                return XLS;
            if (root.hasEntry("PowerPoint Document"))
                return PPT;
            if (root.hasEntry("VisioDocument"))
                return VSD;
            if (root.hasEntry("__properties_version1.0") || root.hasEntry("__nameid_version1.0"))
                return MSG;
            return OLE2;
        } catch (Exception e) {
            return FileType.UNKNOWN;
        }
    }

    private static FileType detectText(byte[] header)
    {
        if (startsWith(header, 0, '{', '\\', 'r', 't', 'f'))
            return RTF;

        String text;
        if (startsWith(header, 0, 0xFF, 0xFE) || startsWith(header, 0, 0xFE, 0xFF)) {
            // UTF-16 with BOM
            int len = (header.length - 2) & ~1;
            text = new String(header, 2, len, startsWith(header, 0, 0xFF, 0xFE) ? StandardCharsets.UTF_16LE : StandardCharsets.UTF_16BE);
        } else {
            int offset = startsWith(header, 0, 0xEF, 0xBB, 0xBF) ? 3 : 0; // UTF-8 BOM
            for (int i = offset; i < header.length; i++) {
                if (header[i] == 0)
                    return FileType.UNKNOWN; // binary
            }
            text = decodeUtf8(header, offset);
            if (text == null) {
                // Not UTF-8: accept single-byte legacy encodings such as Windows-874 / TIS-620 (Thai)
                // as long as the content contains no control characters.
                text = new String(header, offset, header.length - offset, StandardCharsets.ISO_8859_1);
                for (int i = 0; i < text.length(); i++) {
                    char c = text.charAt(i);
                    if (c >= 0x80 && c < 0xA0 && c != 0x80 && c != 0x85 && c != 0x91 && c != 0x92 && c != 0x93
                            && c != 0x94 && c != 0x95 && c != 0x96 && c != 0x97)
                        return FileType.UNKNOWN; // C1 control bytes: not windows-874 / latin text
                }
            }
        }

        int control = 0;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c == 0)
                return FileType.UNKNOWN;
            if (c < 0x20 && c != '\n' && c != '\r' && c != '\t' && c != '\f')
                control++;
        }
        if (control > text.length() / 100 + 1)
            return FileType.UNKNOWN;

        String lead = text.replace("\uFEFF", "").stripLeading().toLowerCase(Locale.ROOT);
        if (lead.startsWith("<")) {
            if (lead.contains("<svg"))
                return SVG;
            if (lead.startsWith("<!doctype html") || lead.contains("<html") || lead.contains("<script")
                    || lead.contains("<body") || lead.contains("<iframe"))
                return HTML;
            return XML;
        }
        return TEXT;
    }

    /** Strict UTF-8 decode; tolerates a multi-byte character cut off at the end. Returns null if not UTF-8. */
    private static String decodeUtf8(byte[] data, int offset)
    {
        for (int trim = 0; trim <= 3 && data.length - offset - trim > 0; trim++) {
            try {
                return StandardCharsets.UTF_8.newDecoder()
                        .onMalformedInput(CodingErrorAction.REPORT)
                        .onUnmappableCharacter(CodingErrorAction.REPORT)
                        .decode(ByteBuffer.wrap(data, offset, data.length - offset - trim))
                        .toString();
            } catch (CharacterCodingException e) {
                // try again without the last byte(s)
            }
        }
        return null;
    }

    private static boolean startsWith(byte[] data, int offset, int... signature)
    {
        if (data.length < offset + signature.length)
            return false;
        for (int i = 0; i < signature.length; i++) {
            if ((data[offset + i] & 0xFF) != signature[i])
                return false;
        }
        return true;
    }

    /** Wrapper that lets ZIP/POIFS readers consume a stream without closing the caller's stream. */
    private static final class NonClosingInputStream extends java.io.FilterInputStream
    {
        NonClosingInputStream(InputStream in)
        {
            super(in);
        }

        @Override
        public void close()
        {
            // intentionally left open; the caller owns the stream
        }
    }

    /** Lists the type names, for log messages. */
    public static String describe(FileType type)
    {
        return type == null ? "null" : type.getName() + " " + Arrays.toString(type.getMimeTypes().toArray());
    }
}
