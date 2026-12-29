package org.aqa.promo.tests.e2e;

import io.qameta.allure.Allure;
import org.aqa.promo.BaseApiTest;
import org.aqa.promo.constants.ApiEndpoint;
import org.aqa.promo.constants.HttpStatus;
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
import java.sql.Timestamp;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@Tag("e2e")
public class PaymentsE2eTest extends BaseApiTest {

    private static final Map<String, String> RETURN_REPRESENTATION = Map.of("Prefer", "return=representation");

    @Test
    @DisplayName("E2E: Создание платежа через API -> Проверка в БД -> Удаление")
    void shouldCreatePaymentVerifyInDbAndDelete() throws Exception {
        PaymentDto newPayment = new PaymentDto(
            5001,
            101,
            new BigDecimal("555.55"),
            "PENDING",
            new Timestamp(System.currentTimeMillis())
        );

        PaymentDto[] createdArray = sendWithHeaders(
                ApiEndpoint.CREATE_PAYMENT,
                RETURN_REPRESENTATION,
                newPayment)
            .statusCode(HttpStatus.CREATED.getCode())
            .extract()
            .as(PaymentDto[].class);

        assertThat(createdArray).hasSize(1);
        PaymentDto created = createdArray[0];
        assertThat(created.id()).isNotNull();

        try {
            Allure.step("Проверить наличие и поля платежа в БД", () -> {
                try (Connection conn = DbClient.getConnection();
                     PreparedStatement pstmt = conn.prepareStatement(SqlQueries.SELECT_PAYMENT_BY_ID)) {
                    pstmt.setInt(1, created.id());
                    try (ResultSet rs = pstmt.executeQuery()) {
                        assertThat(rs.next())
                            .as("Платёж должен существовать в таблице payments")
                            .isTrue();

                        PaymentDto dbPayment = PaymentDto.fromResultSet(rs);
                        assertThat(dbPayment.accountId()).isEqualTo(5001);
                        assertThat(dbPayment.orderId()).isEqualTo(101);
                        assertThat(dbPayment.amount()).isEqualByComparingTo("555.55");
                        assertThat(dbPayment.status()).isEqualTo("PENDING");
                        assertThat(dbPayment.paymentDate()).isNotNull();
                    }
                }
            });
        } finally {
            send(ApiEndpoint.DELETE_PAYMENT,
                    Map.of(PaymentDto.FIELD_ID, "eq." + created.id()),
                    null)
                .statusCode(HttpStatus.NO_CONTENT.getCode());
        }

        Allure.step("Убедиться в отсутствии удалённого платежа в БД", () -> {
            try (Connection conn = DbClient.getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(SqlQueries.SELECT_PAYMENT_BY_ID)) {
                pstmt.setInt(1, created.id());
                try (ResultSet rs = pstmt.executeQuery()) {
                    assertThat(rs.next())
                        .as("После DELETE платёж должен исчезнуть из БД")
                        .isFalse();
                }
            }
        });
    }
}
