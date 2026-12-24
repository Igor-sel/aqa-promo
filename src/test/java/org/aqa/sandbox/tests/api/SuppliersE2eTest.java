package org.aqa.sandbox.tests.api;

import io.qameta.allure.Allure;
import org.aqa.sandbox.BaseApiTest;
import org.aqa.sandbox.constants.ApiEndpoint;
import org.aqa.sandbox.constants.HttpStatus;
import org.aqa.sandbox.utils.SqlQueries;
import org.aqa.sandbox.models.SupplierDto;
import org.aqa.sandbox.utils.DbClient;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

public class SuppliersE2eTest extends BaseApiTest {

    private static final Map<String, String> RETURN_REPRESENTATION = Map.of("Prefer", "return=representation");

    @Test
    @DisplayName("E2E: Создание поставщика через API -> Проверка в PostgreSQL -> Удаление и контроль отсутствия")
    void shouldCreateVerifyInDbAndDeleteSupplier() throws Exception {
        String uniqueInn = "7799" + (System.currentTimeMillis() % 1000000);
        SupplierDto expectedSupplier = new SupplierDto("ООО \"ТестАвтоматизация\"", "Беларусь", uniqueInn);

        // 1. POST: Создаем поставщика
        SupplierDto[] createdArray = sendWithHeaders(ApiEndpoint.CREATE_SUPPLIER, RETURN_REPRESENTATION, expectedSupplier)
            .statusCode(HttpStatus.CREATED.getCode())
            .extract()
            .as(SupplierDto[].class);

        assertThat(createdArray).hasSize(1);
        SupplierDto created = createdArray[0];
        assertThat(created.id()).isNotNull();

        try {
            // 2. DB CHECK: Проверяем запись в PostgreSQL через SqlQueries и маппер DTO
            Allure.step("Проверить наличие и поля созданного поставщика в БД", () -> {
                try (Connection conn = DbClient.getConnection();
                    PreparedStatement pstmt = conn.prepareStatement(SqlQueries.SELECT_SUPPLIER_BY_ID)) {
                    pstmt.setInt(1, created.id());
                    try (ResultSet rs = pstmt.executeQuery()) {
                        assertThat(rs.next())
                            .as("Запись должна существовать в таблице suppliers")
                            .isTrue();

                        SupplierDto dbSupplier = SupplierDto.fromResultSet(rs);
                        assertThat(dbSupplier)
                            .usingRecursiveComparison()
                            .ignoringFields(SupplierDto.FIELD_ID)
                            .isEqualTo(expectedSupplier);
                    }
                }
            });
        } finally {
            // 3. DELETE: Гарантированно удаляем тестового поставщика (даже если проверка БД упадет)
            send(ApiEndpoint.DELETE_SUPPLIER, Map.of(SupplierDto.FIELD_ID, "eq." + created.id()), null)
                .statusCode(HttpStatus.NO_CONTENT.getCode());
        }

        // 4. GET + DB CHECK: Контролируем, что после удаления записи нет ни в API, ни в БД
        List<SupplierDto> afterDelete = send(ApiEndpoint.GET_SUPPLIERS, Map.of(SupplierDto.FIELD_ID, "eq." + created.id()), null)
            .statusCode(HttpStatus.OK.getCode())
            .extract()
            .jsonPath()
            .getList(".", SupplierDto.class);

        assertThat(afterDelete).isEmpty();

        Allure.step("Убедиться в отсутствии удаленной записи в БД", () -> {
            try (Connection conn = DbClient.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(SqlQueries.SELECT_SUPPLIER_BY_ID)) {
                pstmt.setInt(1, created.id());
                try (ResultSet rs = pstmt.executeQuery()) {
                    assertThat(rs.next())
                        .as("После DELETE запись должна исчезнуть из БД")
                        .isFalse();
                }
            }
        });
    }
}
