package org.aqa.promo.asserts;

import org.aqa.promo.models.PaymentDto;
import org.aqa.promo.models.PurchaseOrderDto;
import org.aqa.promo.models.SupplierDto;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

public final class CommonAssertions {

  private CommonAssertions() {
  }

  // --- Supplier ---

  public static void assertSupplierEquals(SupplierDto actual, SupplierDto expected) {
    assertThat(actual.id()).as("supplier.id").isEqualTo(expected.id());
    assertThat(actual.name()).as("supplier.name").isEqualTo(expected.name());
    assertThat(actual.country()).as("supplier.country").isEqualTo(expected.country());
    assertThat(actual.inn()).as("supplier.inn").isEqualTo(expected.inn());
  }

  // --- Payment ---

  public static void assertPaymentFields(PaymentDto actual,
      int expectedId,
      int accountId,
      Integer orderId,
      String amount,
      String status) {
    assertThat(actual.id()).as("payment.id").isEqualTo(expectedId);
    assertThat(actual.accountId()).as("payment.accountId").isEqualTo(accountId);
    assertThat(actual.orderId()).as("payment.orderId").isEqualTo(orderId);
    assertThat(actual.amount()).as("payment.amount").isEqualByComparingTo(new BigDecimal(amount));
    assertThat(actual.status()).as("payment.status").isEqualTo(status);
    assertThat(actual.paymentDate()).as("payment.paymentDate").isNotNull();
  }

  // --- PurchaseOrder ---

  public static void assertOrderFields(PurchaseOrderDto actual,
      int supplierId,
      String status,
      String totalAmount) {
    assertThat(actual.supplierId()).as("order.supplierId").isEqualTo(supplierId);
    assertThat(actual.status()).as("order.status").isEqualTo(status);
    assertThat(actual.totalAmount()).as("order.totalAmount")
        .isEqualByComparingTo(new BigDecimal(totalAmount));
    assertThat(actual.createdAt()).as("order.createdAt").isNotNull();
  }

  // --- Коллекции ---

  public static <T> void assertNotEmpty(List<T> list, String description) {
    assertThat(list).as(description).isNotEmpty();
  }

  public static <T> void assertSize(List<T> list, int expected, String description) {
    assertThat(list).as(description).hasSize(expected);
  }
}
