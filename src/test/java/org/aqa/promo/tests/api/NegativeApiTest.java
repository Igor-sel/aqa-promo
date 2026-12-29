package org.aqa.promo.tests.api;

import org.aqa.promo.BaseApiTest;
import org.aqa.promo.constants.ApiEndpoint;
import org.aqa.promo.constants.HttpStatus;
import org.aqa.promo.models.PaymentDto;
import org.aqa.promo.models.PurchaseOrderDto;
import org.aqa.promo.models.SupplierDto;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@Tag("api")
public class NegativeApiTest extends BaseApiTest {

    @Test
    @DisplayName("POST /suppliers с дублирующимся inn -> 409 Conflict (UNIQUE constraint)")
    void shouldRejectDuplicateSupplierInn() {
        SupplierDto duplicate = new SupplierDto("ООО Дубль", "Россия", "7701000001");

        sendWithHeaders(
                ApiEndpoint.CREATE_SUPPLIER,
                Map.of("Prefer", "return=representation"),
                duplicate)
            .statusCode(HttpStatus.CONFLICT.getCode());
    }

    @Test
    @DisplayName("DELETE /suppliers?id=eq.1 -> 409 Conflict (ON DELETE RESTRICT, есть заказы)")
    void shouldRejectDeleteSupplierWithOrders() {
        send(ApiEndpoint.DELETE_SUPPLIER,
                Map.of(SupplierDto.FIELD_ID, "eq.1"),
                null)
            .statusCode(HttpStatus.CONFLICT.getCode());
    }

    @Test
    @DisplayName("POST /payments с amount = -1 -> 400 Bad Request (CHECK amount > 0)")
    void shouldRejectNegativePaymentAmount() {
        PaymentDto invalid = new PaymentDto(
            5001, 101, new BigDecimal("-1.00"), "SUCCESS",
            new Timestamp(System.currentTimeMillis()));

        sendWithHeaders(
                ApiEndpoint.CREATE_PAYMENT,
                Map.of("Prefer", "return=representation"),
                invalid)
            .statusCode(HttpStatus.BAD_REQUEST.getCode());
    }

    @Test
    @DisplayName("POST /purchase_orders с несуществующим supplier_id -> 409 Conflict (FK)")
    void shouldRejectOrderWithUnknownSupplier() {
        PurchaseOrderDto invalid = new PurchaseOrderDto(
            9999, "NEW", new BigDecimal("100.00"),
            new Timestamp(System.currentTimeMillis()));

        sendWithHeaders(
                ApiEndpoint.CREATE_PURCHASE_ORDER,
                Map.of("Prefer", "return=representation"),
                invalid)
            .statusCode(HttpStatus.CONFLICT.getCode());
    }

    @Test
    @DisplayName("POST /purchase_orders с невалидным статусом -> 400 Bad Request (CHECK)")
    void shouldRejectInvalidOrderStatus() {
        PurchaseOrderDto invalid = new PurchaseOrderDto(
            1, "UNKNOWN_STATUS", new BigDecimal("100.00"),
            new Timestamp(System.currentTimeMillis()));

        sendWithHeaders(
                ApiEndpoint.CREATE_PURCHASE_ORDER,
                Map.of("Prefer", "return=representation"),
                invalid)
            .statusCode(HttpStatus.BAD_REQUEST.getCode());
    }

    @Test
    @DisplayName("GET /suppliers?id=eq.9999 -> 200 OK с пустым массивом (PostgREST-специфика)")
    void shouldReturnEmptyArrayForNonExistentSupplier() {
        String body = send(ApiEndpoint.GET_SUPPLIERS,
                Map.of(SupplierDto.FIELD_ID, "eq.9999"),
                null)
            .statusCode(HttpStatus.OK.getCode())
            .extract()
            .asString();

        assertThat(body).isEqualTo("[]");
    }
}
