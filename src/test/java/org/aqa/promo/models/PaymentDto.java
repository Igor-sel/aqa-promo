package org.aqa.promo.models;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;

@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public record PaymentDto(
    @JsonProperty("id") Integer id,
    @JsonProperty("account_id") Integer accountId,
    @JsonProperty("order_id") Integer orderId,
    @JsonProperty("amount") BigDecimal amount,
    @JsonProperty("status") String status,
    @JsonProperty("payment_date")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss")
    Timestamp paymentDate
) {
    public static final String FIELD_ID = "id";
    public static final String FIELD_ACCOUNT_ID = "account_id";
    public static final String FIELD_ORDER_ID = "order_id";
    public static final String FIELD_AMOUNT = "amount";
    public static final String FIELD_STATUS = "status";
    public static final String FIELD_PAYMENT_DATE = "payment_date";

    public PaymentDto(Integer accountId, Integer orderId, BigDecimal amount, String status, Timestamp paymentDate) {
        this(null, accountId, orderId, amount, status, paymentDate);
    }

    public static PaymentDto fromResultSet(ResultSet rs) throws SQLException {
        return new PaymentDto(
            rs.getInt(FIELD_ID),
            rs.getInt(FIELD_ACCOUNT_ID),
            rs.getObject(FIELD_ORDER_ID) == null ? null : rs.getInt(FIELD_ORDER_ID),
            rs.getBigDecimal(FIELD_AMOUNT),
            rs.getString(FIELD_STATUS),
            rs.getTimestamp(FIELD_PAYMENT_DATE)
        );
    }
}
