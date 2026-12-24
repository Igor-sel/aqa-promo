package org.aqa.sandbox.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;

import java.sql.ResultSet;
import java.sql.SQLException;

@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public record SupplierDto(
    Integer id,
    String name,
    String country,
    String inn
) {
    public static final String FIELD_ID = "id";
    public static final String FIELD_NAME = "name";
    public static final String FIELD_COUNTRY = "country";
    public static final String FIELD_INN = "inn";

    public SupplierDto(String name, String country, String inn) {
        this(null, name, country, inn);
    }

    public static SupplierDto fromResultSet(ResultSet rs) throws SQLException {
        return new SupplierDto(
            rs.getInt(FIELD_ID),
            rs.getString(FIELD_NAME),
            rs.getString(FIELD_COUNTRY),
            rs.getString(FIELD_INN)
        );
    }
}
