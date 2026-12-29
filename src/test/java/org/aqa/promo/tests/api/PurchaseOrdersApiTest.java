package org.aqa.promo.tests.api;

import org.aqa.promo.BaseApiTest;
import org.aqa.promo.constants.ApiEndpoint;
import org.aqa.promo.constants.HttpStatus;
import org.aqa.promo.models.PurchaseOrderDto;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@Tag("api")
public class PurchaseOrdersApiTest extends BaseApiTest {

    @Test
    @DisplayName("GET /purchase_orders?status=eq.COMPLETED — фильтрация по статусу")
    void shouldFilterOrdersByStatus() {
        List<PurchaseOrderDto> completed = send(
                ApiEndpoint.GET_PURCHASE_ORDERS,
                Map.of(PurchaseOrderDto.FIELD_STATUS, "eq.COMPLETED"),
                null)
            .statusCode(HttpStatus.OK.getCode())
            .extract()
            .jsonPath()
            .getList(".", PurchaseOrderDto.class);

        assertThat(completed)
            .isNotEmpty()
            .allSatisfy(o -> assertThat(o.status()).isEqualTo("COMPLETED"));
    }

    @Test
    @DisplayName("GET /purchase_orders?supplier_id=eq.1 — заказы поставщика 1")
    void shouldReturnOrdersForSupplier() {
        List<PurchaseOrderDto> orders = send(
                ApiEndpoint.GET_PURCHASE_ORDERS,
                Map.of(PurchaseOrderDto.FIELD_SUPPLIER_ID, "eq.1"),
                null)
            .statusCode(HttpStatus.OK.getCode())
            .extract()
            .jsonPath()
            .getList(".", PurchaseOrderDto.class);

        assertThat(orders)
            .isNotEmpty()
            .allSatisfy(o -> assertThat(o.supplierId()).isEqualTo(1));
    }

    @Test
    @DisplayName("GET /purchase_orders?total_amount=gte.500000 — заказы от 500000")
    void shouldFilterOrdersByMinAmount() {
        List<PurchaseOrderDto> largeOrders = send(
                ApiEndpoint.GET_PURCHASE_ORDERS,
                Map.of(PurchaseOrderDto.FIELD_TOTAL_AMOUNT, "gte.500000"),
                null)
            .statusCode(HttpStatus.OK.getCode())
            .extract()
            .jsonPath()
            .getList(".", PurchaseOrderDto.class);

        assertThat(largeOrders)
            .isNotEmpty()
            .allSatisfy(o -> assertThat(o.totalAmount())
                .isGreaterThanOrEqualTo(new BigDecimal("500000")));
    }
}
