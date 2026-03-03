package com.revshop.dao;

import com.revshop.config.DatabaseConfig;
import com.revshop.config.LoggerConfig;
import com.revshop.model.Payment;
import org.slf4j.Logger;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class PaymentDAO {
    private static final Connection connection= DatabaseConfig.getConnection();
    private static Logger logger= LoggerConfig.getLogger(CartDAO.class);
    public boolean makePayment(Payment payment){

        boolean isPaymentDone = false;

        String sql = "insert into payment(payment_id, order_id, payment_method, payment_status) values(?,?,?,?)";

        try(PreparedStatement preparedStatement =
                    connection.prepareStatement(sql)){

            preparedStatement.setString(1, payment.getPaymentId());
            preparedStatement.setInt(2, payment.getOrderId());
            preparedStatement.setString(3, payment.getPaymentMethod().name());
            preparedStatement.setString(4, payment.getPaymentStatus().name());

            int rows = preparedStatement.executeUpdate();

            if (rows > 0) {
                isPaymentDone = true;
            }

        } catch (SQLException e){
            logger.error("Error While Payment!!!!", e);
        }

        return isPaymentDone;
    }
    public void updatePaymentStatus(
                                    int paymentId,
                                    String Paymentstatus)  {

        String sql = "UPDATE payment SET payment_status = ? WHERE payment_id = ?";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, Paymentstatus);
            ps.setInt(2, paymentId);
            ps.executeUpdate();
            logger.info("payment updated successfull!!!");
        }catch (SQLException e){
            logger.error("error updating payment status....");
        }
    }
}
