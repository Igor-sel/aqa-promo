package org.aqa.promo.utils;

public final class SqlQueries {

  private SqlQueries() {
  }

  // Suppliers
  public static final String SELECT_SUPPLIER_BY_ID =
      "SELECT id, name, country, inn FROM public.suppliers WHERE id = ?";

  // Payments
  public static final String SELECT_PAYMENTS_BY_ORDER_ID =
      "SELECT id, account_id, order_id, amount, status, payment_date FROM public.payments WHERE order_id = ?";

  // Purchase Orders — выборка по ID
  public static final String SELECT_PURCHASE_ORDER_BY_ID =
      "SELECT id, supplier_id, status, total_amount, created_at FROM public.purchase_orders WHERE id = ?";

  // Purchase Orders — список заказов поставщика
  public static final String SELECT_ORDERS_BY_SUPPLIER_ID =
      "SELECT id, supplier_id, status, total_amount, created_at FROM public.purchase_orders WHERE supplier_id = ? ORDER BY id";

  // Payments — выборка по ID
  public static final String SELECT_PAYMENT_BY_ID =
      "SELECT id, account_id, order_id, amount, status, payment_date FROM public.payments WHERE id = ?";

  // Payments — сумма успешных платежей по заказу
  public static final String SUM_SUCCESS_PAYMENTS_BY_ORDER_ID =
      "SELECT COALESCE(SUM(amount), 0) FROM public.payments WHERE order_id = ? AND status = 'SUCCESS'";

  // Payments — количество платежей по статусу
  public static final String COUNT_PAYMENTS_BY_STATUS =
      "SELECT COUNT(*) FROM public.payments WHERE status = ?";

  // Payments — платежи без привязки к заказу
  public static final String SELECT_PAYMENTS_WITH_NULL_ORDER =
      "SELECT id, account_id, order_id, amount, status, payment_date FROM public.payments WHERE order_id IS NULL";

  // Cleanup — удалить платёж по ID
  public static final String DELETE_PAYMENT_BY_ID =
      "DELETE FROM public.payments WHERE id = ?";

  // Cleanup — удалить заказ по ID
  public static final String DELETE_ORDER_BY_ID =
      "DELETE FROM public.purchase_orders WHERE id = ?";
}
