package org.aqa.promo.tests.db;

import org.aqa.promo.BaseApiTest;
import org.aqa.promo.models.PaymentDto;
import org.aqa.promo.utils.DbClient;
import org.aqa.promo.utils.SqlQueries;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import static org.assertj.core.api.Assertions.assertThat;

@Tag("db")
public class PaymentsDbTest extends BaseApiTest {

    @Test
    @DisplayName("Сумма успешных платежей по заказу 101 = 320000.00")
    void shouldSumSuccessPaymentsForOrder() throws Exception {
        try (Connection conn = DbClient.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(SqlQueries.SUM_SUCCESS_PAYMENTS_BY_ORDER_ID)) {
            pstmt.setInt(1, 101);
            try (ResultSet rs = pstmt.executeQuery()) {
                assertThat(rs.next()).isTrue();
                assertThat(rs.getBigDecimal(1))
                    .isEqualByComparingTo(new BigDecimal("320000.00"));
            }
        }
    }

    @Test
    @DisplayName("Сумма успешных платежей по заказу 102 = 170000.00 (один платёж)")
    void shouldSumSingleSuccessPayment() throws Exception {
        try (Connection conn = DbClient.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(SqlQueries.SUM_SUCCESS_PAYMENTS_BY_ORDER_ID)) {
            pstmt.setInt(1, 102);
            try (ResultSet rs = pstmt.executeQuery()) {
                assertThat(rs.next()).isTrue();
                assertThat(rs.getBigDecimal(1))
                    .isEqualByComparingTo(new BigDecimal("170000.00"));
            }
        }
    }

    @Test
    @DisplayName("Количество платежей со статусом FAILED = 1")
    void shouldCountFailedPayments() throws Exception {
        try (Connection conn = DbClient.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(SqlQueries.COUNT_PAYMENTS_BY_STATUS)) {
            pstmt.setString(1, "FAILED");
            try (ResultSet rs = pstmt.executeQuery()) {
                assertThat(rs.next()).isTrue();
                assertThat(rs.getLong(1)).isEqualTo(1L);
            }
        }
    }

    @Test
    @DisplayName("Платежи без привязки к заказу — ровно один (id=8)")
    void shouldFindOrphanPayment() throws Exception {
        try (Connection conn = DbClient.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(SqlQueries.SELECT_PAYMENTS_WITH_NULL_ORDER);
             ResultSet rs = pstmt.executeQuery()) {
            assertThat(rs.next()).isTrue();
            PaymentDto orphan = PaymentDto.fromResultSet(rs);
            assertThat(orphan.id()).isEqualTo(8);
            assertThat(orphan.orderId()).isNull();
            assertThat(orphan.status()).isEqualTo("PENDING");
            assertThat(rs.next()).isFalse();
        }
    }
}
