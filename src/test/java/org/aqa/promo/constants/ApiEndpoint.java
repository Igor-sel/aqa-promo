package org.aqa.promo.constants;

import io.restassured.http.Method;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum ApiEndpoint {
    // Suppliers
    GET_SUPPLIERS(Method.GET, "/suppliers", "Получение списка поставщиков"),
    CREATE_SUPPLIER(Method.POST, "/suppliers", "Создание поставщика"),
    DELETE_SUPPLIER(Method.DELETE, "/suppliers", "Удаление поставщика"),

    // Purchase Orders
    GET_PURCHASE_ORDERS(Method.GET, "/purchase_orders", "Получение заказов на закупку"),
    CREATE_PURCHASE_ORDER(Method.POST, "/purchase_orders", "Создание заказа на закупку"),
    UPDATE_PURCHASE_ORDER(Method.PATCH, "/purchase_orders", "Обновление заказа на закупку"),
    DELETE_PURCHASE_ORDER(Method.DELETE, "/purchase_orders", "Удаление заказа на закупку"),

    // Payments
    GET_PAYMENTS(Method.GET, "/payments", "Получение списка платежей"),
    CREATE_PAYMENT(Method.POST, "/payments", "Создание платежа"),
    UPDATE_PAYMENT(Method.PATCH, "/payments", "Обновление платежа"),
    DELETE_PAYMENT(Method.DELETE, "/payments", "Удаление платежа"),

    // Posts (JSONPlaceholder)
    GET_POSTS(Method.GET, "/posts", "Получение списка постов"),
    CREATE_POST(Method.POST, "/posts", "Создание поста"),
    UPDATE_POST(Method.PUT, "/posts/{id}", "Обновление поста по ID"),
    DELETE_POST(Method.DELETE, "/posts/{id}", "Удаление поста по ID");

    private final Method method;
    private final String path;
    private final String description;

    // Удобный метод для красивого заголовка шага в Allure
    public String getStepTitle() {
        return String.format("%s %s — %s", method.name(), path, description);
    }
}
