package com.revshop.service;

import com.revshop.config.LoggerConfig;
import com.revshop.dao.PaymentDAO;
import com.revshop.enums.PaymentMethod;
import com.revshop.enums.PaymentStatus;
import com.revshop.model.Payment;
import com.revshop.model.OrderItem;
import com.revshop.model.Product;
import com.revshop.dao.OrderDAO;
import com.revshop.dao.ProductDAO;
import com.revshop.dao.SellerDAO;
import com.revshop.enums.NotificationType;
import org.slf4j.Logger;

import java.util.List;
import java.util.Scanner;

public class PaymentService {

    private static final Logger logger =
            LoggerConfig.getLogger(PaymentService.class);

    private final PaymentDAO paymentDAO = new PaymentDAO();
    private final Scanner scanner = new Scanner(System.in);


    public void makePayment(int orderId) {

        if (orderId <= 0) {
            logger.error("Invalid order id");
            return;
        }

        System.out.println("Select Payment Method:");
        System.out.println("1. CARD");
        System.out.println("2. UPI");
        System.out.println("3. NET_BANKING");

        PaymentMethod method = null;
        String input = scanner.nextLine().trim();

        // allow numeric selection or text entry (case‑insensitive)
        if (input.matches("\\d+")) {
            int choice = Integer.parseInt(input);
            switch (choice) {
                case 1:
                    method = PaymentMethod.CARD;
                    break;
                case 2:
                    method = PaymentMethod.UPI;
                    break;
                case 3:
                    method = PaymentMethod.NET_BANKING;
                    break;
                default:
                    logger.error("Invalid payment method selected");
                    return;
            }
        } else {
            // user typed word
            switch (input.toUpperCase()) {
                case "CARD":
                    method = PaymentMethod.CARD;
                    break;
                case "UPI":
                    method = PaymentMethod.UPI;
                    break;
                case "NET_BANKING":
                case "NETBANKING":
                    method = PaymentMethod.NET_BANKING;
                    break;
                default:
                    logger.error("Invalid payment method selected");
                    return;
            }
        }

        // generate 8-character identifier (UUID-derived)
        String randomId = java.util.UUID.randomUUID().toString()
                .replace("-", "").substring(0, 8);

        Payment payment = new Payment();
        payment.setPaymentId(randomId);
        payment.setOrderId(orderId);
        payment.setPaymentMethod(method);
        payment.setPaymentStatus(PaymentStatus.SUCCESS);

        boolean success = paymentDAO.makePayment(payment);

        if (success) {
            logger.info("Payment processed successfully");
            // decrement stock for ordered items and notify seller if low
            OrderDAO orderDAO = new OrderDAO();
            ProductDAO productDAO = new ProductDAO();
            SellerDAO sellerDAO = new SellerDAO();
            NotificationService notifSvc = new NotificationService();

            List<OrderItem> items = orderDAO.getItemsByOrderId(orderId);
            for (OrderItem item : items) {
                int prodId = item.getProductId();
                int qty = item.getQuantity();
                productDAO.getProductById(prodId).ifPresent(p -> {
                    int newQty = p.getQuantity() - qty;
                    if (newQty < 0) newQty = 0;
                    productDAO.updateStock(prodId, newQty);
                    if (newQty <= p.getInventoryThreshold()) {
                        int sellerUserId = sellerDAO.getUserIdBySellerId(p.getSellerId());
                        String message = String.format("Product '%s' low on stock: %d remaining",
                                p.getProductName(), newQty);
                        notifSvc.addNotification(sellerUserId, message, NotificationType.STOCK);
                    }
                });
            }
        } else {
            logger.error("Payment failed");
        }
    }


    public void updatePaymentStatus(int paymentId,
                                    PaymentStatus status) {

        if (paymentId <= 0) {
            logger.error("Invalid payment id");
            return;
        }

        if (status == null) {
            logger.error("Payment status cannot be null");
            return;
        }

        paymentDAO.updatePaymentStatus(
                paymentId,
                status.name()
        );

        logger.info("Payment status updated");
    }
}