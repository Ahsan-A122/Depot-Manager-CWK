package view;

import controller.DepotController;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.IOException;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import model.Customer;
import model.InvalidParcelDataException;
import model.Parcel;

/** Holds the buttons the user interacts with to drive the simulation. */
public class ControlPanel extends JPanel {

    private static final long serialVersionUID = 1L;

    private final JButton processNextButton = new JButton("Process Next Customer");
    private final JButton endDayButton = new JButton("End Day");

    private static final String REPORT_FILE = "end_of_day_report.txt";
    private static final String LOG_FILE = "depot_log.txt";

    private final DepotController controller;
    private int lastSequenceNumber;

    /**
     * Creates the panel of buttons that drive the simulation. It must
     * contain at least a "Process Next Customer" button, which asks the
     * controller to process the next customer and shows the result in the
     * processing panel, and an "End Day" button, which asks the controller to
     * write the end-of-day report and log file and tells the user (with a
     * dialog) whether this succeeded. Use anonymous ActionListener classes,
     * not lambdas.
     *
     * @param controller      the controller that performs the actions
     * @param processingPanel the panel in which to show each processing result
     */
    public ControlPanel(DepotController controller, ProcessingPanel processingPanel) {
        this.controller = controller;
        updateLastSequenceNumber();

        processNextButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent event) {
                processingPanel.showResult(controller.processNextCustomer());
            }
        });
        JButton joinQueueButton = new JButton("Join Queue");
        joinQueueButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent event) {
                joinQueue();
            }
        });
        JButton addParcelButton = new JButton("Add Parcel");
        addParcelButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent event) {
                addParcel();
            }
        });
        JButton lookUpButton = new JButton("Look Up Parcel");
        lookUpButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent event) {
                lookUpParcel();
            }
        });
        endDayButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent event) {
                endDay();
            }
        });

        add(processNextButton);
        add(joinQueueButton);
        add(addParcelButton);
        add(lookUpButton);
        add(endDayButton);
    }

    private void joinQueue() {
        JTextField nameField = new JTextField();
        JTextField parcelIdField = new JTextField();
        String[] labels = {"Name", "Parcel ID"};
        JTextField[] fields = {nameField, parcelIdField};

        while (showForm("Join Queue", labels, fields)) {
            String name = nameField.getText().trim();
            String parcelId = parcelIdField.getText().trim().toUpperCase();
            if (name.isEmpty() || parcelId.isEmpty()) {
                showError("Please enter both a name and a parcel ID.");
            } else {
                updateLastSequenceNumber();
                lastSequenceNumber++;
                controller.addCustomerToQueue(new Customer(lastSequenceNumber, name, parcelId));
                return;
            }
        }
    }

    private void addParcel() {
        String[] labels = {"Parcel ID", "Weight", "Length", "Width", "Height", "Days in depot"};
        JTextField[] fields = new JTextField[labels.length];
        for (int i = 0; i < fields.length; i++) {
            fields[i] = new JTextField();
        }
        fields[5].setText("0");

        while (showForm("Add Parcel", labels, fields)) {
            String id = fields[0].getText().trim().toUpperCase();
            if (controller.getParcelMap().containsParcel(id)) {
                showError("Parcel " + id + " already exists.");
                continue;
            }
            try {
                controller.addParcel(new Parcel(id,
                        Double.parseDouble(fields[1].getText().trim()),
                        Double.parseDouble(fields[2].getText().trim()),
                        Double.parseDouble(fields[3].getText().trim()),
                        Double.parseDouble(fields[4].getText().trim()),
                        Integer.parseInt(fields[5].getText().trim())));
                return;
            } catch (NumberFormatException e) {
                showError("Weight and dimensions must be numbers, and days a whole number.");
            } catch (InvalidParcelDataException e) {
                showError(e.getMessage());
            }
        }
    }

    private void lookUpParcel() {
        String input = JOptionPane.showInputDialog(this, "Parcel ID:", "Look Up Parcel",
                JOptionPane.QUESTION_MESSAGE);
        if (input == null) {
            return;
        }
        String id = input.trim().toUpperCase();
        Parcel parcel = controller.getParcelMap().getParcel(id);
        if (parcel == null) {
            showError("Parcel " + id + " not found.");
            return;
        }
        String details = "Parcel ID: " + parcel.getId()
                + "\nWeight: " + parcel.getWeight()
                + "\nSize: " + parcel.getLength() + " x " + parcel.getWidth() + " x " + parcel.getHeight()
                + "\nDays in depot: " + parcel.getDaysInDepot()
                + "\nStatus: " + (parcel.isCollected() ? "Collected" : "Awaiting collection");
        JOptionPane.showMessageDialog(this, details, "Parcel Details", JOptionPane.INFORMATION_MESSAGE);
    }

    private void endDay() {
        try {
            controller.endDay(REPORT_FILE, LOG_FILE);
            JOptionPane.showMessageDialog(this, "Saved " + REPORT_FILE + " and " + LOG_FILE + ".",
                    "End Day", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException e) {
            showError("Could not save the end of day files: " + e.getMessage());
        }
    }

    /** Keeps new sequence numbers higher than any already issued. */
    private void updateLastSequenceNumber() {
        for (Customer customer : controller.getCustomerQueue().getQueueSnapshot()) {
            lastSequenceNumber = Math.max(lastSequenceNumber, customer.getSequenceNumber());
        }
    }

    private boolean showForm(String title, String[] labels, JTextField[] fields) {
        JPanel form = new JPanel(new GridLayout(labels.length, 2, 8, 8));
        for (int i = 0; i < labels.length; i++) {
            form.add(new JLabel(labels[i] + ":"));
            form.add(fields[i]);
        }
        int choice = JOptionPane.showConfirmDialog(this, form, title,
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        return choice == JOptionPane.OK_OPTION;
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
