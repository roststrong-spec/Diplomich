package crm.ui.api;

import crm.core.model.Order;
import crm.core.model.Product;
import crm.core.model.Role;
import javafx.scene.Node;
import java.util.List;
import java.util.Set;

public interface CrmPage {
    String getPageTitle();
    Node getViewNode();
    void refreshData(List<Order> orders, List<Product> products);
    Set<Role> getAllowedRoles();
}