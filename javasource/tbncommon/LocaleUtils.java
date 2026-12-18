package tbncommon;

import java.util.IllformedLocaleException;
import java.util.Locale;

/**
 * Builds a {@link Locale} from a language and a country code without the
 * {@code Locale(String, String)} constructor, which is deprecated from Java 19.
 * ({@code Locale.of} would do, but Mendix 10.24 still supports Java 17.)
 */
public final class LocaleUtils {

	private LocaleUtils() {
	}

	/**
	 * @param language ISO 639 language code, e.g. {@code th}; null or empty for none
	 * @param country  ISO 3166 country code, e.g. {@code TH}; null or empty for none
	 * @return the locale; {@code th} + {@code TH} keeps Java's Buddhist calendar for formatting, as before
	 */
	public static Locale toLocale(String language, String country) {
		String lang = language == null ? "" : language.trim();
		String region = country == null ? "" : country.trim();
		try {
			return new Locale.Builder().setLanguage(lang).setRegion(region).build();
		} catch (IllformedLocaleException e) {
			// Same leniency as the old constructor: fall back to a best-effort language tag.
			return Locale.forLanguageTag(region.isEmpty() ? lang : lang + "-" + region);
		}
	}
}
