package view;

import java.awt.BorderLayout;
import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import model.Parcel;
import model.ParcelMap;

/** Displays the list of parcels still awaiting collection. */
public class ParcelListPanel extends JPanel {

    private static final long serialVersionUID = 1L;

    private final DefaultListModel<String> listModel = new DefaultListModel<>();
    private final JList<String> parcelList = new JList<>(listModel);

    /**
     * Creates the panel that lists the parcels awaiting collection.
     */
    public ParcelListPanel() {
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createTitledBorder("Parcels Awaiting Collection"));
        add(new JScrollPane(parcelList), BorderLayout.CENTER);
    }

    /**
     * Redisplays the uncollected parcels in the given ParcelMap, longest
     * waiting first (see ParcelMap.getUncollectedSortedByDaysInDepot).
     *
     * @param parcelMap the parcels to display
     */
    public void refresh(ParcelMap parcelMap) {
        listModel.clear();
        for (Parcel parcel : parcelMap.getUncollectedSortedByDaysInDepot()) {
            listModel.addElement(parcel.getId() + "  |  days: " + parcel.getDaysInDepot()
                    + "  |  weight: " + parcel.getWeight()
                    + "  |  size: " + parcel.getLength() + " x " + parcel.getWidth() + " x " + parcel.getHeight());
        }
    }
}
