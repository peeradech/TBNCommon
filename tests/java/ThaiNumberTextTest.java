import java.math.BigDecimal;
import tbncommon.ThaiNumberText;
/** Run: javac -d out javasource/tbncommon/ThaiNumberText.java tests/java/ThaiNumberTextTest.java && java -cp out ThaiNumberTextTest */
public class ThaiNumberTextTest {
  static int fail = 0, n = 0;
  static void t(String in, String want) { eq("text " + in, ThaiNumberText.toText(new BigDecimal(in)), want); }
  static void b(String in, String want) { eq("baht " + in, ThaiNumberText.toBahtText(new BigDecimal(in)), want); }
  static void eq(String name, String got, String want) { n++; boolean ok = want.equals(got); if (!ok) fail++; System.out.println((ok ? "PASS " : "FAIL ") + name + (ok ? "" : "  got=" + got + " want=" + want)); }
  public static void main(String[] a) {
    // same results as the 1.x microflow wherever it was correct
    t("1","หนึ่ง"); t("5","ห้า"); t("10","สิบ"); t("11","สิบเอ็ด"); t("12","สิบสอง"); t("20","ยี่สิบ"); t("21","ยี่สิบเอ็ด");
    t("25","ยี่สิบห้า"); t("100","หนึ่งร้อย"); t("101","หนึ่งร้อยเอ็ด"); t("110","หนึ่งร้อยสิบ"); t("111","หนึ่งร้อยสิบเอ็ด");
    t("1000","หนึ่งพัน"); t("1001","หนึ่งพันเอ็ด"); t("10000","หนึ่งหมื่น"); t("100000","หนึ่งแสน"); t("1000000","หนึ่งล้าน");
    t("1000001","หนึ่งล้านเอ็ด"); t("10000000","สิบล้าน"); t("11000000","สิบเอ็ดล้าน"); t("21000000","ยี่สิบเอ็ดล้าน");
    t("101000000","หนึ่งร้อยเอ็ดล้าน"); t("1000000000000","หนึ่งล้านล้าน"); t("007","เจ็ด"); t("1250","หนึ่งพันสองร้อยห้าสิบ");
    t("1250000","หนึ่งล้านสองแสนห้าหมื่น");
    // cases the microflow got wrong
    t("0","ศูนย์"); t("12345678901234","สิบสองล้านสามแสนสี่หมื่นห้าพันหกร้อยเจ็ดสิบแปดล้านเก้าแสนหนึ่งพันสองร้อยสามสิบสี่");
    t("2500","สองพันห้าร้อย"); t("12.50","สิบสองจุดห้า"); t("-5","ลบห้า"); t("0.05","ศูนย์จุดศูนย์ห้า");
    t("1000000000000000000","หนึ่งล้านล้านล้าน"); t("1E+2","หนึ่งร้อย"); t("3.14159","สามจุดหนึ่งสี่หนึ่งห้าเก้า");
    t("1000021","หนึ่งล้านยี่สิบเอ็ด"); t("2000010","สองล้านสิบ"); t("1100000","หนึ่งล้านหนึ่งแสน");
    eq("text null", ThaiNumberText.toText(null), "");
    // baht text (Excel BAHTTEXT style)
    b("0","ศูนย์บาทถ้วน"); b("1","หนึ่งบาทถ้วน"); b("100","หนึ่งร้อยบาทถ้วน"); b("21.25","ยี่สิบเอ็ดบาทยี่สิบห้าสตางค์");
    b("1250000","หนึ่งล้านสองแสนห้าหมื่นบาทถ้วน"); b("0.50","ห้าสิบสตางค์"); b("0.01","หนึ่งสตางค์"); b("1.01","หนึ่งบาทหนึ่งสตางค์");
    b("11.11","สิบเอ็ดบาทสิบเอ็ดสตางค์"); b("1.005","หนึ่งบาทหนึ่งสตางค์"); b("1.004","หนึ่งบาทถ้วน"); b("99.995","หนึ่งร้อยบาทถ้วน");
    b("-1500.75","ลบหนึ่งพันห้าร้อยบาทเจ็ดสิบห้าสตางค์"); b("1000001","หนึ่งล้านเอ็ดบาทถ้วน");
    eq("baht null", ThaiNumberText.toBahtText(null), "");
    System.out.println(n + " tests, " + fail + " failed"); System.exit(fail == 0 ? 0 : 1);
  }
}
