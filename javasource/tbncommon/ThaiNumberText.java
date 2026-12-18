package tbncommon;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.RoundingMode;

/**
 * Reads numbers as Thai words.
 *
 * <ul>
 * <li>{@link #toText(BigDecimal)}: 1250000 -> หนึ่งล้านสองแสนห้าหมื่น, 12.5 -> สิบสองจุดห้า, -5 -> ลบห้า</li>
 * <li>{@link #toBahtText(BigDecimal)}: 21.25 -> ยี่สิบเอ็ดบาทยี่สิบห้าสตางค์, 100 -> หนึ่งร้อยบาทถ้วน</li>
 * </ul>
 *
 * Any number of digits is supported: groups of six digits are joined with ล้าน (1e12 -> หนึ่งล้านล้าน).
 * A units digit 1 is read เอ็ด when any higher digit is present (11, 101, 1000001), otherwise หนึ่ง.
 */
public final class ThaiNumberText {

	private static final String[] DIGITS = { "ศูนย์", "หนึ่ง", "สอง", "สาม", "สี่", "ห้า", "หก", "เจ็ด", "แปด", "เก้า" };
	private static final String[] POSITIONS = { "", "สิบ", "ร้อย", "พัน", "หมื่น", "แสน" };
	private static final BigInteger MILLION = BigInteger.valueOf(1_000_000);

	private ThaiNumberText() {
	}

	/** Thai words for a number; the fraction is read digit by digit after จุด, trailing zeros dropped. */
	public static String toText(BigDecimal value) {
		if (value == null)
			return "";
		StringBuilder sb = new StringBuilder();
		if (value.signum() < 0)
			sb.append("ลบ");
		BigDecimal abs = value.abs().stripTrailingZeros();
		BigInteger whole = abs.toBigInteger();
		sb.append(whole.signum() == 0 ? DIGITS[0] : integerText(whole));
		BigDecimal fraction = abs.subtract(new BigDecimal(whole));
		if (fraction.signum() != 0) {
			sb.append("จุด");
			String digits = fraction.toPlainString();
			for (char c : digits.substring(digits.indexOf('.') + 1).toCharArray())
				sb.append(DIGITS[c - '0']);
		}
		return sb.toString();
	}

	/** Thai baht text as on a cheque or receipt (like Excel BAHTTEXT); rounded half-up to satang. */
	public static String toBahtText(BigDecimal value) {
		if (value == null)
			return "";
		BigDecimal rounded = value.setScale(2, RoundingMode.HALF_UP);
		StringBuilder sb = new StringBuilder();
		if (rounded.signum() < 0)
			sb.append("ลบ");
		rounded = rounded.abs();
		BigInteger baht = rounded.toBigInteger();
		int satang = rounded.subtract(new BigDecimal(baht)).movePointRight(2).intValueExact();
		if (baht.signum() > 0 || satang == 0)
			sb.append(baht.signum() == 0 ? DIGITS[0] : integerText(baht)).append("บาท");
		if (satang == 0)
			sb.append("ถ้วน");
		else
			sb.append(integerText(BigInteger.valueOf(satang))).append("สตางค์");
		return sb.toString();
	}

	/** Words for a positive whole number. */
	static String integerText(BigInteger n) {
		if (n.compareTo(MILLION) < 0)
			return groupText(n.intValue(), false);
		BigInteger[] qr = n.divideAndRemainder(MILLION);
		return integerText(qr[0]) + "ล้าน" + groupText(qr[1].intValue(), true);
	}

	/** Words for 0..999999; {@code hasHigher} says a higher group precedes it (for เอ็ด). */
	private static String groupText(int n, boolean hasHigher) {
		StringBuilder sb = new StringBuilder();
		String s = Integer.toString(n);
		int len = s.length();
		for (int i = 0; i < len; i++) {
			int d = s.charAt(i) - '0';
			int pos = len - 1 - i;
			if (d == 0)
				continue;
			if (pos == 0 && d == 1 && (hasHigher || len > 1))
				sb.append("เอ็ด");
			else if (pos == 1 && d == 1)
				sb.append("สิบ");
			else if (pos == 1 && d == 2)
				sb.append("ยี่สิบ");
			else
				sb.append(DIGITS[d]).append(POSITIONS[pos]);
		}
		return sb.toString();
	}
}
