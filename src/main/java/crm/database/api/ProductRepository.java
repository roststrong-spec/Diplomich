package crm.database.api;

import crm.core.model.Product;
import java.util.List;

public interface ProductRepository {
    List<Product> getAllProducts();
}