package org.aqa.sandbox.utils;

public final class SqlQueries {

    private SqlQueries() {
    }

    // Suppliers
    public static final String SELECT_SUPPLIER_BY_ID =
            "SELECT id, name, country, inn FROM public.suppliers WHERE id = ?";

    // Purchase Orders
    public static final String SELECT_PURCHASE_ORDER_BY_ID =
            "SELECT id, supplier_id, status, total_amount, created_at FROM public.purchase_orders WHERE id = ?";

    // Payments
    public static final String SELECT_PAYMENTS_BY_ORDER_ID =
            "SELECT id, account_id, order_id, amount, status, payment_date FROM public.payments WHERE order_id = ?";
}