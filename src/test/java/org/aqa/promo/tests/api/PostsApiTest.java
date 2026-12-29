package org.aqa.promo.tests.api;

import org.aqa.promo.BaseApiTest;
import org.aqa.promo.constants.ApiEndpoint;
import org.aqa.promo.constants.HttpStatus;
import org.aqa.promo.models.PostDto;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@Tag("api")
@Tag("external")
public class PostsApiTest extends BaseApiTest {

    private static final String EXTERNAL_API_URL = "https://" + "jsonplaceholder." + "typicode.com";

    @Test
    @DisplayName("POST /posts — создание нового поста через сериализацию DTO")
    void shouldCreateNewPost() {
        PostDto requestBody = new PostDto(10, "AQA Automation Post", "Testing POST with RestAssured and Jackson");

        PostDto createdPost = send(EXTERNAL_API_URL, ApiEndpoint.CREATE_POST, Map.of(), Map.of(), requestBody)
            .statusCode(HttpStatus.CREATED.getCode())
            .extract()
            .as(PostDto.class);

        assertThat(createdPost.id()).isNotNull().isPositive();
        assertThat(createdPost)
            .usingRecursiveComparison()
            .ignoringFields(PostDto.FIELD_ID)
            .isEqualTo(requestBody);
    }

    @Test
    @DisplayName("PUT /posts/1 — полное обновление существующего поста")
    void shouldUpdateExistingPost() {
        PostDto updatePayload = new PostDto(1, 1, "Updated Title", "Updated Body Content");

        PostDto updatedPost = send(EXTERNAL_API_URL, ApiEndpoint.UPDATE_POST, Map.of(PostDto.FIELD_ID, 1), Map.of(), updatePayload)
            .statusCode(HttpStatus.OK.getCode())
            .extract()
            .as(PostDto.class);

        assertThat(updatedPost)
            .usingRecursiveComparison()
            .isEqualTo(updatePayload);
    }

    @Test
    @DisplayName("GET /posts?userId=1 — фильтрация списка и проверка коллекции объектов")
    void shouldFilterPostsByUserId() {
        int targetUserId = 1;

        List<PostDto> userPosts = send(EXTERNAL_API_URL, ApiEndpoint.GET_POSTS, Map.of(), Map.of(PostDto.FIELD_USER_ID, targetUserId), null)
            .statusCode(HttpStatus.OK.getCode())
            .extract()
            .jsonPath()
            .getList(".", PostDto.class);

        assertThat(userPosts)
            .isNotEmpty()
            .hasSize(10)
            .allSatisfy(post -> {
                assertThat(post.userId()).isEqualTo(targetUserId);
                assertThat(post.title()).isNotBlank();
            });
    }

    @Test
    @DisplayName("DELETE /posts/1 — удаление поста")
    void shouldDeletePost() {
        send(EXTERNAL_API_URL, ApiEndpoint.DELETE_POST, Map.of(PostDto.FIELD_ID, 1), Map.of(), null)
            .statusCode(HttpStatus.OK.getCode());
    }
}
