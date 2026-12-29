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
public record PurchaseOrderDto(
    @JsonProperty("id") Integer id,
    @JsonProperty("supplier_id") Integer supplierId,
    @JsonProperty("status") String status,
    @JsonProperty("total_amount") BigDecimal totalAmount,
    @JsonProperty("created_at")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss")
    Timestamp createdAt
) {
    public static final String FIELD_ID = "id";
    public static final String FIELD_SUPPLIER_ID = "supplier_id";
    public static final String FIELD_STATUS = "status";
    public static final String FIELD_TOTAL_AMOUNT = "total_amount";
    public static final String FIELD_CREATED_AT = "created_at";

    public PurchaseOrderDto(Integer supplierId, String status, BigDecimal totalAmount, Timestamp createdAt) {
        this(null, supplierId, status, totalAmount, createdAt);
    }

    public static PurchaseOrderDto fromResultSet(ResultSet rs) throws SQLException {
        return new PurchaseOrderDto(
            rs.getInt(FIELD_ID),
            rs.getInt(FIELD_SUPPLIER_ID),
            rs.getString(FIELD_STATUS),
            rs.getBigDecimal(FIELD_TOTAL_AMOUNT),
            rs.getTimestamp(FIELD_CREATED_AT)
        );
    }
}
