package Utils;

public class NumberToWords {
    private static final String[] UNITS = {
            "", "un", "deux", "trois", "quatre", "cinq", "six", "sept", "huit", "neuf", "dix",
            "onze", "douze", "treize", "quatorze", "quinze", "seize", "dix-sept", "dix-huit", "dix-neuf"
    };

    private static final String[] TENS = {
            "", "dix", "vingt", "trente", "quarante", "cinquante",
            "soixante", "soixante-dix", "quatre-vingt", "quatre-vingt-dix"
    };

    public static String convert(int number) {
        if (number == 0) return "zéro";
        return convertRecursive(number).trim();
    }

    private static String convertRecursive(int number) {
        if (number < 20) return UNITS[number];
        if (number < 100) {
            int ten = number / 10;
            int unit = number % 10;
            String separator = (unit == 1 && ten != 8) ? " et " : "-";
            return TENS[ten] + (unit == 0 ? "" : separator + UNITS[unit]);
        }
        if (number < 1000) {
            return UNITS[number / 100] + " cent" +
                    ((number % 100 != 0) ? " " + convertRecursive(number % 100) : "");
        }
        if (number < 1000000) {
            return convertRecursive(number / 1000) + " mille" +
                    ((number % 1000 != 0) ? " " + convertRecursive(number % 1000) : "");
        }
        if (number < 1000000000) {
            return convertRecursive(number / 1000000) + " million" +
                    ((number % 1000000 != 0) ? " " + convertRecursive(number % 1000000) : "");
        }
        return "nombre trop grand";
    }
}