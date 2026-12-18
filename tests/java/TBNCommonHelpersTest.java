import java.io.*; import java.nio.file.*; import java.util.*; import java.util.zip.*;
import org.apache.poi.ss.usermodel.*; import org.apache.poi.xssf.usermodel.XSSFWorkbook; import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import tbncommon.FileTypeDetector; import tbncommon.LocaleUtils; import tbncommon.actions.MaskUtils;
public class TBNCommonHelpersTest {
  static int fail=0;
  static void ok(String n, boolean c){ System.out.println((c?"PASS ":"FAIL ")+n); if(!c) fail++; }
  static FileTypeDetector.FileType d(byte[] b) throws Exception { return FileTypeDetector.detect(new ByteArrayInputStream(b)); }
  public static void main(String[] a) throws Exception {
    ByteArrayOutputStream x = new ByteArrayOutputStream(); try (Workbook w = new XSSFWorkbook()) { Sheet s=w.createSheet(); for(int i=0;i<5;i++) s.createRow(i).createCell(0).setCellValue(i); w.write(x);} byte[] xlsx=x.toByteArray();
    ByteArrayOutputStream y = new ByteArrayOutputStream(); try (Workbook w = new HSSFWorkbook()) { Sheet s=w.createSheet(); for(int i=0;i<3;i++) s.createRow(i).createCell(0).setCellValue(i); w.write(y);} byte[] xls=y.toByteArray();
    ByteArrayOutputStream z = new ByteArrayOutputStream(); try (XWPFDocument w = new XWPFDocument()) { w.createParagraph().createRun().setText("hi"); w.write(z);} byte[] docx=z.toByteArray();
    ByteArrayOutputStream zz = new ByteArrayOutputStream(); try (ZipOutputStream zo=new ZipOutputStream(zz)){ zo.putNextEntry(new ZipEntry("a.txt")); zo.write("x".getBytes()); zo.closeEntry(); } byte[] zip=zz.toByteArray();
    byte[] pdf="%PDF-1.7\n1 0 obj\n<<>>\nendobj\n%%EOF".getBytes();
    byte[] png=Files.readAllBytes(Path.of(a[0]));
    byte[] exe=new byte[]{'M','Z',(byte)0x90,0,3,0,0,0,4,0,0,0,(byte)0xff,(byte)0xff};
    byte[] html="<!DOCTYPE html><html><script>alert(1)</script></html>".getBytes();
    byte[] thai="สวัสดีครับ ทดสอบ\n".getBytes("UTF-8"); byte[] tis="สวัสดี".getBytes("x-windows-874");
    ok("xlsx", d(xlsx).matchesAny("XLSX")); ok("xlsx !docx", !d(xlsx).matchesAny("DOCX"));
    ok("xlsx legacy zip", d(xlsx).matchesAny("application/zip"));
    ok("xls", d(xls).matchesAny("XLS") && d(xls).matchesAny("application/vnd.ms-excel"));
    ok("docx", d(docx).matchesAny("PDF;DOCX")); ok("plain zip !docx", !d(zip).matchesAny("DOCX") && d(zip).matchesAny("ZIP"));
    ok("pdf", d(pdf).matchesAny("application/pdf;image/png")); ok("png", d(png).matchesAny("PNG"));
    ok("exe-as-pdf rejected", !d(exe).matchesAny("PDF;DOCX;XLSX;PNG;text/plain"));
    ok("html !text/plain", !d(html).matchesAny("text/plain"));
    ok("thai utf8 text", d(thai).matchesAny("text/plain")); ok("thai tis620 text", d(tis).matchesAny("TXT"));
    ok("empty fails closed", !d(new byte[0]).matchesAny("PDF;TXT"));
    ok("no substring match", !d(pdf).matchesAny("application/pdfx"));
    // POI 6 WorkbookFactory (CountLineFileExcel)
    try (Workbook w = WorkbookFactory.create(new ByteArrayInputStream(xlsx))) { ok("poi xlsx lastRow=4", w.getSheetAt(0).getLastRowNum()==4); }
    try (Workbook w = WorkbookFactory.create(new ByteArrayInputStream(xls))) { ok("poi xls lastRow=2", w.getSheetAt(0).getLastRowNum()==2); }
    ok("mask email", MaskUtils.maskEmailAddress("somchai@tbn.co.th",'*').equals("s*****i@tbn.co.th"));
    ok("mask email X", MaskUtils.maskEmailAddress("somchai@tbn.co.th",'X').equals("sXXXXXi@tbn.co.th"));
    ok("mask no @", MaskUtils.maskEmailAddress("ab",'*').equals("**"));
    ok("mask string", MaskUtils.maskString("0812345678",3,7,'*').equals("081****678"));
    Locale th = LocaleUtils.toLocale("th","TH"); ok("locale th_TH equals legacy", th.equals(new Locale("th","TH")));
    java.text.SimpleDateFormat f=new java.text.SimpleDateFormat("yyyy", th); f.setTimeZone(TimeZone.getTimeZone("UTC"));
    ok("buddhist year kept", f.format(new Date(0)).equals("2513"));
    ok("locale bad input lenient", LocaleUtils.toLocale("??", null) != null && LocaleUtils.toLocale(null,null).equals(Locale.ROOT));
    ok("locale en", LocaleUtils.toLocale(" en ","US").equals(Locale.US));
    java.security.MessageDigest md=java.security.MessageDigest.getInstance("MD5");
    try (InputStream is=new java.security.DigestInputStream(new ByteArrayInputStream("abc".getBytes()),md)) { is.transferTo(OutputStream.nullOutputStream()); }
    ok("md5 hex upper", HexFormat.of().withUpperCase().formatHex(md.digest()).equals("900150983CD24FB0D6963F7D28E17F72"));
    System.out.println(fail==0?"ALL PASS":"FAILURES: "+fail); System.exit(fail);
  }
}
