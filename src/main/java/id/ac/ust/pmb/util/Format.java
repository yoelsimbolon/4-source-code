package id.ac.ust.pmb.util;

import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.Locale;

/** Utilitas format tanggal & angka berbahasa Indonesia. */
public final class Format {

    private static final Locale ID = Locale.forLanguageTag("id-ID");

    private Format() { }

    public static String tanggal(Date d) {
        return d == null ? "-" : new SimpleDateFormat("dd MMM yyyy", ID).format(d);
    }

    public static String tanggalJam(Date d) {
        return d == null ? "-" : new SimpleDateFormat("dd MMM yyyy, HH:mm", ID).format(d);
    }

    public static String tanggal(LocalDate d) {
        return d == null ? "-" : d.format(DateTimeFormatter.ofPattern("dd MMMM yyyy", ID));
    }

    public static String nilai(double v) {
        return String.format(ID, "%.2f", v);
    }
}
