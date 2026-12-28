package app;

import controller.DepotController;
import java.io.IOException;
import javax.swing.SwingUtilities;
import model.CustomerQueue;
import model.InvalidParcelDataException;
import model.ParcelMap;
import model.Worker;
import view.DepotManagerFrame;

/** Application entry point: wires up the model, controller and view. */
public class DepotManagerApp {

    /**
     * Application entry point. Creates the model objects (a ParcelMap, a
     * CustomerQueue and a Worker), creates a DepotController around them, loads
     * the initial data from data/parcels.txt and data/customers.txt (printing a
     * warning to System. Err if either file cannot be loaded), and then creates
     * and shows a DepotManagerFrame.
     *
     * @param args command-line arguments (not used)
     */
    public static void main(String[] args) {
        final DepotController controller = new DepotController(
                new ParcelMap(), new CustomerQueue(), new Worker("Depot Worker"));
        try {
            controller.loadParcelsFromFile("data/parcels.txt");
        } catch (IOException | InvalidParcelDataException | IllegalArgumentException e) {
            System.err.println("Warning: could not load parcels: " + e.getMessage());
        }
        try   {
            controller.loadCustomersFromFile("data/customers.txt");
        }   catch (IOException | IllegalArgumentException e) {
            System.err.println("Warning: could not load customers: " + e.getMessage());
        }
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                new DepotManagerFrame(controller).setVisible(true);
            }
        });
    }
}
