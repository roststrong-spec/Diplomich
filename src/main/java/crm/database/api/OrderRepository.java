package crm.database.api;

import crm.core.model.CartItem;
import crm.core.model.Customer;
import crm.core.model.Order;
import java.util.List;

public interface OrderRepository {
    List<Order> getAllOrders();
    void saveOrder(Order order);
    Customer findCustomerByPhone(String phone);
    void saveCustomer(Customer customer);
    long saveReceipt(String sellerName, String customerPhone, boolean delivery, String address, double discount, double total, String status, List<CartItem> items);
    List<String> getUnpaidReceiptsStrings();
    String getCustomerInfoByReceiptId(long receiptId);
    List<String> getReceiptItemsDetails(long receiptId);
    void updateReceiptStatus(long receiptId, String newStatus);

    // ⚡ ОСОБЛИВА УВАГА НА ЦІ МЕТОДИ (Перевір, щоб назви збігалися з Impl):
    void finalizeReceiptPayment(long receiptId, String method, String type, String activeUser);
    List<String> getHistoricalCashReports();
    double calculateCurrentShiftCashTurnover();
    String getActiveShiftStatus();
    void openCashierShift(String name, String role);
    void closeCashierShift(double finalCash);

    List<String> getAllReceiptsForArchive();
    List<CartItem> getCartItemsByReceiptId(long receiptId);
    List<String> getAllAvailableServices();
    void saveReceiptServices(long receiptId, List<String> serviceNames);
    void removeProductFromReceipt(long receiptId, long productId, double priceToSubtract);
    void removeServiceFromReceipt(long receiptId, String serviceName, double priceToSubtract);
    List<String> getCashierReceiptsForArchive();
    List<String> getReceiptServicesDetails(long receiptId);
    String getCustomerPhoneByReceiptId(long receiptId);
    void deleteOldReceipt(long receiptId);
    String getReceiptMetaDetails(long receiptId);
    int getActiveDiscountForCategory(String category);
    void setCategoryDiscount(String category, int percent);
}