package view;

import java.awt.BorderLayout;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import model.ProcessingResult;

/** Displays details of the parcel most recently processed by the worker. */
public class ProcessingPanel extends JPanel {

    private static final long serialVersionUID = 1L;

    private final JTextArea detailsArea = new JTextArea(6, 24);

    /**
     * Creates the panel that shows the outcome of the most recent
     * processing of a customer.
     */
    public ProcessingPanel() {
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createTitledBorder("Current Processing"));
        detailsArea.setEditable(false);
        detailsArea.setLineWrap(true);
        detailsArea.setWrapStyleWord(true);
        add(new JScrollPane(detailsArea), BorderLayout.CENTER);
    }

    /**
     * Shows the given result: for a successful result, the customer's name,
     * the parcel ID and the fee; for a failed result, the failure message.
     * A null result clears the display.
     *
     * @param result the result to show (may be null)
     */
    public void showResult(ProcessingResult result) {
        if (result == null) {
            detailsArea.setText("");
        } else if (result.isSuccess()) {
            detailsArea.setText(String.format(Locale.UK, "Customer: %s%nParcel: %s%nFee: £%.2f%n",
                    result.getCustomer().getName(), result.getParcel().getId(), result.getFee()));
        } else {
            detailsArea.setText(result.getMessage());
        }
    }
}
