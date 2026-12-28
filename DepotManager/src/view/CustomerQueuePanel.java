package view;

import java.awt.BorderLayout;
import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import model.Customer;
import model.CustomerQueue;

/** Displays the current queue of customers waiting to be served. */
public class CustomerQueuePanel extends JPanel {

    private static final long serialVersionUID = 1L;

    private final DefaultListModel<String> listModel = new DefaultListModel<>();
    private final JList<String> queueList = new JList<>(listModel);

    /**
     * Creates the panel that lists the customers waiting in the queue.
     */
    public CustomerQueuePanel() {
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createTitledBorder("Customer Queue"));
        add(new JScrollPane(queueList), BorderLayout.CENTER);
    }

    /**
     * Redisplays the queue so that it matches the current contents of the
     * given CustomerQueue, in queue order.
     *
     * @param customerQueue the queue to display
     */
    public void refresh(CustomerQueue customerQueue) {
        listModel.clear();
        for (Customer customer : customerQueue.getQueueSnapshot()) {
            listModel.addElement(customer.toString());
        }
    }
}
