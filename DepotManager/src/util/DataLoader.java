package util;

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import model.Customer;
import model.InvalidParcelDataException;
import model.Parcel;

/**
 * Reads Parcel and Customer data from plain-text, comma-separated files.
 *
 * Expected parcel file format, one parcel per line:
 *   id,weight,length,width,height,daysInDepot
 *   e.g. C101,10,2,5,2,2
 *
 * Expected customer file format, one customer per line:
 *   sequenceNumber,name,parcelId
 *   e.g. 1,John Brown,C101
 *
 * Blank lines and lines starting with '#' are ignored in both files.
 */
public final class DataLoader {

    private static final int PARCEL_FIELDS = 6;
    private static final int CUSTOMER_FIELDS = 3;

    private DataLoader() {
        // utility class: no instances
    }

    /**
     * Reads parcels from a text file in the format described above. Leading
     * and trailing spaces around each line and each field are ignored.
     *
     * @param filePath path of the parcel data file
     * @return the parcels, in file order
     * @throws IOException                if the file cannot be read
     * @throws InvalidParcelDataException if a line does not have exactly six
     *                                    fields, or holds invalid parcel data
     */
    public static List<Parcel> loadParcels(String filePath) throws IOException, InvalidParcelDataException {
        List<Parcel> parcels = new ArrayList<>();
        for (String line : readRecords(filePath)) {
            String[] fields = splitFields(line);
            if (fields.length != PARCEL_FIELDS) {
                throw new InvalidParcelDataException("Expected " + PARCEL_FIELDS + " fields: " + line);
            }
            parcels.add(new Parcel(fields[0],
                    Double.parseDouble(fields[1]),
                    Double.parseDouble(fields[2]),
                    Double.parseDouble(fields[3]),
                    Double.parseDouble(fields[4]),
                    Integer.parseInt(fields[5])));
        }
        return parcels;
    }

    /**
     * Reads customers from a text file in the format described above. Leading
     * and trailing spaces around each line and each field are ignored.
     *
     * @param filePath path of the customer data file
     * @return the customers, in file order
     * @throws IOException if the file cannot be read or a line does not have
     *                     three fields
     */
    public static List<Customer> loadCustomers(String filePath) throws IOException {
        List<Customer> customers = new ArrayList<>();
        for (String line : readRecords(filePath)) {
            String[] fields = splitFields(line);
            if (fields.length != CUSTOMER_FIELDS) {
                throw new IOException("Expected " + CUSTOMER_FIELDS + " fields: " + line);
            }
            customers.add(new Customer(Integer.parseInt(fields[0]), fields[1], fields[2]));
        }
        return customers;
    }

    /** Returns the trimmed lines of a file, without blank lines and comments. */
    private static List<String> readRecords(String filePath) throws IOException {
        List<String> records = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(filePath), StandardCharsets.UTF_8))) {
            String line = reader.readLine();
            while (line != null) {
                String record = line.trim();
                if (!record.isEmpty() && !record.startsWith("#")) {
                    records.add(record);
                }
                line = reader.readLine();
            }
        }
        return records;
    }

    private static String[] splitFields(String line) {
        String[] fields = line.split(",", -1);
        for (int i = 0; i < fields.length; i++) {
            fields[i] = fields[i].trim();
        }
        return fields;
    }
}
