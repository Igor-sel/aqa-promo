package org.aqa.sandbox.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;

@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public record PostDto(
    Integer id,
    Integer userId,
    String title,
    String body
) {
    public static final String FIELD_ID = "id";
    public static final String FIELD_USER_ID = "userId";
    public static final String FIELD_TITLE = "title";
    public static final String FIELD_BODY = "body";

    public PostDto(Integer userId, String title, String body) {
        this(null, userId, title, body);
    }
}
