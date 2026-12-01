package com.urlservice.web.dto;

import com.urlservice.validation.ValidShortenableUrl;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ShortenRequest(

        @NotBlank(message = "url must not be blank")
        @Size(max = 2048, message = "url must be at most 2048 characters")
        @ValidShortenableUrl
        String url
) {
}
