package in.laundryshop.common.utils;

import java.util.regex.Pattern;

public class PhoneValidator {
    private static final Pattern INDIAN_PHONE_PATTERN = Pattern.compile("^(?:\\+91|91)?[6-9]\\d{9}$");

    public static boolean isValid(String phone) {
        if (phone == null) return false;
        String cleanPhone = phone.replaceAll("[\\s\\-\\(\\)]", "");
        return INDIAN_PHONE_PATTERN.matcher(cleanPhone).matches();
    }

    public static String normalize(String phone) {
        if (phone == null) return null;
        String digits = phone.replaceAll("[^0-9]", "");
        if (digits.length() == 10) {
            return "+91" + digits;
        } else if (digits.length() == 12 && digits.startsWith("91")) {
            return "+" + digits;
        }
        return phone.trim();
    }
}
