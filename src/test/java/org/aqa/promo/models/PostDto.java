package org.aqa.promo.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public record PostDto(
    @JsonProperty("id") Integer id,
    @JsonProperty("userId") Integer userId,
    @JsonProperty("title") String title,
    @JsonProperty("body") String body
) {
    public static final String FIELD_ID = "id";
    public static final String FIELD_USER_ID = "userId";
    public static final String FIELD_TITLE = "title";
    public static final String FIELD_BODY = "body";

    public PostDto(Integer userId, String title, String body) {
        this(null, userId, title, body);
    }
}
