package tbncommon.actions;

public class MaskUtils
{
    /**
     * Replaces the characters from start (inclusive) to end (exclusive) with maskChar.
     * start is clamped to 0 and end to the text length.
     */
    public static String maskString(String strText, int start, int end, char maskChar)
            throws Exception
    {
        if (strText == null || strText.isEmpty())
            return "";

        if (start < 0)
            start = 0;

        if (end > strText.length())
            end = strText.length();

        if (start > end)
            throw new Exception("Start index cannot be greater than end index");

        if (start == end)
            return strText;

        StringBuilder sb = new StringBuilder(strText);
        for (int i = start; i < end; i++)
            sb.setCharAt(i, maskChar);
        return sb.toString();
    }

    /**
     * Masks the local part of an e-mail address with maskChar, keeping the first and last character
     * when the local part has 4 or more characters. The domain is kept. A value without '@' is masked
     * with the same rule as a whole, so the input is never returned unmasked.
     */
    public static String maskEmailAddress(String strEmail, char maskChar) throws Exception
    {
        if (strEmail == null || strEmail.isEmpty())
            return "";

        int at = strEmail.lastIndexOf('@');
        String local = at < 0 ? strEmail : strEmail.substring(0, at);
        String domain = at < 0 ? "" : strEmail.substring(at);

        String maskedLocal = local.length() < 4
                ? maskString(local, 0, local.length(), maskChar)
                : maskString(local, 1, local.length() - 1, maskChar);

        return maskedLocal + domain;
    }
}
