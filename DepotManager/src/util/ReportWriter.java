package util;

import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import model.Parcel;
import model.ParcelMap;
import model.Worker;

/**
 * Writes the end-of-day report: collected parcels (and their fees, if
 * known), uncollected parcels, and summary counts/totals.
 *
 * Since the ParcelMap only tracks whether a parcel is collected (not the
 * fee it was collected for), the report recomputes each collected
 * parcel's fee afresh using {@link Worker#calculateFee}, via a
 * short-lived Worker instance, so the report and the live processing use
 * exactly the same, single formula.
 */
public final class ReportWriter {

    private ReportWriter() {
        // utility class: no instances
    }

    /**
     * Writes the end-of-day report to the given file, using UTF-8 encoding.
     * The report contains, in this order:
     *   - a heading line "=== END OF DAY REPORT ===";
     *   - a "COLLECTED PARCELS:" section listing each collected parcel's ID and
     *     fee (recalculated with Worker.calculateFee), or "(none)";
     *   - an "UNCOLLECTED PARCELS:" section listing each uncollected parcel's
     *     ID, weight, dimensions and days in depot, or "(none)";
     *   - a "SUMMARY:" section with the lines "Total parcels: [n]",
     *     "Collected: [n]", "Uncollected: [n]" and
     *     "Total fees collected: £[total]" (total rounded to 2 decimal places).
     *
     * @param filePath  path of the report file to write
     * @param parcelMap the parcels to report on
     * @throws IOException if the file cannot be written
     */
    public static void writeReport(String filePath, ParcelMap parcelMap) throws IOException {
        Worker worker = new Worker("Report");
        List<Parcel> collected = new ArrayList<>();
        for (Parcel parcel : parcelMap.getAllParcels()) {
            if (parcel.isCollected()) {
                collected.add(parcel);
            }
        }
        List<Parcel> uncollected = parcelMap.getUncollectedParcels();

        StringWriter report = new StringWriter();
        PrintWriter out = new PrintWriter(report);
        out.println("=== END OF DAY REPORT ===");
        out.println();

        out.println("COLLECTED PARCELS:");
        double totalFees = 0.0;
        for (Parcel parcel : collected) {
            double fee = worker.calculateFee(parcel);
            totalFees += fee;
            out.println(String.format(Locale.UK, "%s, fee £%.2f", parcel.getId(), fee));
        }
        if (collected.isEmpty()) {
            out.println("(none)");
        }
        out.println();

        out.println("UNCOLLECTED PARCELS:");
        for (Parcel parcel : uncollected) {
            out.println(parcel.getId() + ", weight " + parcel.getWeight()
                    + ", dimensions " + parcel.getLength() + "x" + parcel.getWidth() + "x" + parcel.getHeight()
                    + ", days in depot " + parcel.getDaysInDepot());
        }
        if (uncollected.isEmpty()) {
            out.println("(none)");
        }
        out.println();

        out.println("SUMMARY:");
        out.println("Total parcels: " + parcelMap.size());
        out.println("Collected: " + collected.size());
        out.println("Uncollected: " + uncollected.size());
        out.println(String.format(Locale.UK, "Total fees collected: £%.2f", totalFees));

        try (Writer writer = new OutputStreamWriter(new FileOutputStream(filePath), StandardCharsets.UTF_8)) {
            writer.write(report.toString());
        }
    }
}
