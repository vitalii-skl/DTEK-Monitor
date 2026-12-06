package dev.vitalii.dtekmonitor.core.util;

import java.text.Collator;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class BuildingNumberComparator implements Comparator<String> {

    private static final Pattern TOKEN_PATTERN = Pattern.compile("\\d+|\\D+");

    private static final Locale UKRAINIAN_LOCALE = Locale.of("uk", "UA");

    private static final ThreadLocal<Collator> UKRAINIAN_COLLATOR = ThreadLocal.withInitial(() -> {
        final Collator collator = Collator.getInstance(UKRAINIAN_LOCALE);
        collator.setStrength(Collator.SECONDARY);       // case-insensitive
        return collator;
    });

    public static final BuildingNumberComparator INSTANCE = new BuildingNumberComparator();


    private BuildingNumberComparator() {
    }

    @Override
    public int compare(String lhs, String rhs) {
        if (Objects.equals(lhs, rhs)) {
            return 0;
        }
        if (lhs == null) {
            return 1;
        }
        if (rhs == null) {
            return -1;
        }

        final List<String> lhsTokens = tokenize(lhs.trim());
        final List<String> rhsTokens = tokenize(rhs.trim());

        int minLength = Math.min(lhsTokens.size(), rhsTokens.size());

        for (int i = 0; i < minLength; i++) {
            final int result = compareTokens(lhsTokens.get(i), rhsTokens.get(i));

            if (result != 0) {
                return result;
            }
        }

        return Integer.compare(lhsTokens.size(), rhsTokens.size());
    }

    private static List<String> tokenize(String value) {
        final List<String> tokens = new ArrayList<>();

        final Matcher matcher = TOKEN_PATTERN.matcher(value);

        while (matcher.find()) {
            tokens.add(matcher.group());
        }

        return tokens;
    }

    private static int compareTokens(String lhs, String rhs) {
        final boolean lhsIsNumeric = Character.isDigit(lhs.charAt(0));
        final boolean rhsIsNumeric = Character.isDigit(rhs.charAt(0));

        if (lhsIsNumeric && rhsIsNumeric) {
            return compareNumericTokens(lhs, rhs);
        }
        return UKRAINIAN_COLLATOR.get().compare(lhs, rhs);
    }

    private static int compareNumericTokens(String lhs, String rhs) {
        final String normLhs = stripLeadingZeros(lhs);
        final String normRhs = stripLeadingZeros(rhs);

        final int lengthDiff = Integer.compare(normLhs.length(), normRhs.length());

        if (lengthDiff != 0) {
            return lengthDiff;
        }

        final int valueDiff = normLhs.compareTo(normRhs);

        if (valueDiff != 0) {
            return valueDiff;
        }

        return Integer.compare(lhs.length(), rhs.length());
    }

    private static String stripLeadingZeros(String digits) {
        int index = 0;

        while ((index < digits.length() - 1) && (digits.charAt(index) == '0')) {
            index++;
        }

        return digits.substring(index);
    }
}
