package org.aqa.promo.tests.db;

import org.aqa.promo.models.SupplierDto;
import org.aqa.promo.utils.DbClient;
import org.aqa.promo.utils.SqlQueries;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import static org.assertj.core.api.Assertions.assertThat;

@Tag("db")
public class DbConnectionTest {

    @Test
    @DisplayName("Проверка получения поставщика из таблицы public.suppliers по ID")
    void shouldFindSupplierById() throws Exception {
        SupplierDto expectedSupplier = new SupplierDto(1, "ООО \"ТехноСнаб\"", "Россия", "7701000001");

        try (Connection conn = DbClient.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(SqlQueries.SELECT_SUPPLIER_BY_ID)) {

            pstmt.setInt(1, expectedSupplier.id());

            try (ResultSet rs = pstmt.executeQuery()) {
                assertThat(rs.next())
                    .as("Поставщик с id = %d должен существовать в БД", expectedSupplier.id())
                    .isTrue();

                SupplierDto actualSupplier = SupplierDto.fromResultSet(rs);
                assertThat(actualSupplier)
                    .usingRecursiveComparison()
                    .isEqualTo(expectedSupplier);
            }
        }
    }
}
