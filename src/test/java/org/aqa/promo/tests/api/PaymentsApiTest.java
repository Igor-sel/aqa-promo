package org.aqa.promo.tests.api;

import org.aqa.promo.BaseApiTest;
import org.aqa.promo.constants.ApiEndpoint;
import org.aqa.promo.constants.HttpStatus;
import org.aqa.promo.models.PaymentDto;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

public class PaymentsApiTest extends BaseApiTest {

    @Test
    @DisplayName("GET /payments?status=eq.SUCCESS — фильтрация по статусу")
    void shouldFilterPaymentsByStatus() {
        List<PaymentDto> successPayments = send(
                ApiEndpoint.GET_PAYMENTS,
                Map.of(PaymentDto.FIELD_STATUS, "eq.SUCCESS"),
                null)
            .statusCode(HttpStatus.OK.getCode())
            .extract()
            .jsonPath()
            .getList(".", PaymentDto.class);

        assertThat(successPayments)
            .isNotEmpty()
            .allSatisfy(p -> assertThat(p.status()).isEqualTo("SUCCESS"));
    }

    @Test
    @DisplayName("GET /payments?order_id=eq.101 — все платежи по заказу")
    void shouldReturnPaymentsForOrder() {
        List<PaymentDto> payments = send(
                ApiEndpoint.GET_PAYMENTS,
                Map.of(PaymentDto.FIELD_ORDER_ID, "eq.101"),
                null)
            .statusCode(HttpStatus.OK.getCode())
            .extract()
            .jsonPath()
            .getList(".", PaymentDto.class);

        assertThat(payments)
            .hasSize(2)
            .allSatisfy(p -> assertThat(p.orderId()).isEqualTo(101));
    }

    @Test
    @DisplayName("GET /payments?order_id=is.null — платежи без привязки к заказу")
    void shouldReturnPaymentsWithoutOrder() {
        List<PaymentDto> orphanPayments = send(
                ApiEndpoint.GET_PAYMENTS,
                Map.of(PaymentDto.FIELD_ORDER_ID, "is.null"),
                null)
            .statusCode(HttpStatus.OK.getCode())
            .extract()
            .jsonPath()
            .getList(".", PaymentDto.class);

        assertThat(orphanPayments)
            .isNotEmpty()
            .allSatisfy(p -> assertThat(p.orderId()).isNull());
    }

    @Test
    @DisplayName("POST /payments — создание платежа и проверка через API")
    void shouldCreatePayment() {
        PaymentDto newPayment = new PaymentDto(
            5001,
            101,
            new BigDecimal("1000.00"),
            "PENDING",
            new Timestamp(System.currentTimeMillis())
        );

        PaymentDto[] created = sendWithHeaders(
            ApiEndpoint.CREATE_PAYMENT,
            Map.of("Prefer", "return=representation"),
            newPayment)
            .statusCode(HttpStatus.CREATED.getCode())
            .extract()
            .as(PaymentDto[].class);

        assertThat(created).hasSize(1);
        PaymentDto saved = created[0];
        assertThat(saved.id()).isNotNull();

        try {
            PaymentDto fetched = send(
                ApiEndpoint.GET_PAYMENTS,
                Map.of(PaymentDto.FIELD_ID, "eq." + saved.id()),
                null)
                .statusCode(HttpStatus.OK.getCode())
                .extract()
                .jsonPath()
                .getList(".", PaymentDto.class)
                .get(0);

            assertThat(fetched.id()).isEqualTo(saved.id());
            assertThat(fetched.accountId()).isEqualTo(5001);
            assertThat(fetched.orderId()).isEqualTo(101);
            assertThat(fetched.amount()).isEqualByComparingTo("1000.00");
            assertThat(fetched.status()).isEqualTo("PENDING");
            assertThat(fetched.paymentDate()).isNotNull();
        } finally {
            send(ApiEndpoint.DELETE_PAYMENT,
                Map.of(PaymentDto.FIELD_ID, "eq." + saved.id()),
                null)
                .statusCode(HttpStatus.NO_CONTENT.getCode());
        }
    }
}
