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
import java.time.Duration;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

@Tag("e2e")
public class AwaitilityDemoTest extends BaseApiTest {

    private static final Map<String, String> RETURN_REPRESENTATION = Map.of("Prefer", "return=representation");

    @Test
    @DisplayName("Awaitility: ожидание появления платежа в БД после создания через API")
    void shouldWaitForPaymentToAppearInDb() {
        PaymentDto newPayment = new PaymentDto(
            5001,
            101,
            new BigDecimal("777.77"),
            "PENDING",
            new Timestamp(System.currentTimeMillis())
        );

        PaymentDto[] created = sendWithHeaders(
            ApiEndpoint.CREATE_PAYMENT,
            RETURN_REPRESENTATION,
            newPayment)
            .statusCode(HttpStatus.CREATED.getCode())
            .extract()
            .as(PaymentDto[].class);

        assertThat(created).hasSize(1);
        PaymentDto saved = created[0];
        assertThat(saved.id()).isNotNull();

        try {
            Allure.step("Дождаться появления записи в БД (Awaitility)", () -> {
                await()
                    .atMost(Duration.ofSeconds(5))
                    .pollInterval(Duration.ofMillis(200))
                    .untilAsserted(() -> {
                        try (Connection conn = DbClient.getConnection();
                             PreparedStatement pstmt = conn.prepareStatement(SqlQueries.SELECT_PAYMENT_BY_ID)) {
                            pstmt.setInt(1, saved.id());
                            try (ResultSet rs = pstmt.executeQuery()) {
                                assertThat(rs.next())
                                    .as("Платёж id=%d должен появиться в БД", saved.id())
                                    .isTrue();
                                PaymentDto dbPayment = PaymentDto.fromResultSet(rs);
                                assertThat(dbPayment.status()).isEqualTo("PENDING");
                                assertThat(dbPayment.amount()).isEqualByComparingTo("777.77");
                            }
                        }
                    });
            });
        } finally {
            send(ApiEndpoint.DELETE_PAYMENT,
                Map.of(PaymentDto.FIELD_ID, "eq." + saved.id()),
                null)
                .statusCode(HttpStatus.NO_CONTENT.getCode());
        }
    }
}
