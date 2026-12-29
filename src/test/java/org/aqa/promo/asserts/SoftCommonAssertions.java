package org.aqa.promo.asserts;

import org.aqa.promo.models.PaymentDto;
import org.assertj.core.api.SoftAssertions;

import java.math.BigDecimal;
import java.util.List;

public final class SoftCommonAssertions {

    private SoftCommonAssertions() {
    }

    public static void assertPaymentsForOrder(List<PaymentDto> payments,
                                              int expectedOrderId,
                                              int expectedAccountId,
                                              String expectedStatus) {
        SoftAssertions soft = new SoftAssertions();

        for (PaymentDto p : payments) {
            soft.assertThat(p.orderId())
                .as("orderId платежа id=%s", p.id())
                .isEqualTo(expectedOrderId);
            soft.assertThat(p.accountId())
                .as("accountId платежа id=%s", p.id())
                .isEqualTo(expectedAccountId);
            soft.assertThat(p.status())
                .as("status платежа id=%s", p.id())
                .isEqualTo(expectedStatus);
            soft.assertThat(p.amount())
                .as("amount платежа id=%s", p.id())
                .isGreaterThan(BigDecimal.ZERO);
        }

        soft.assertAll();
    }
}
