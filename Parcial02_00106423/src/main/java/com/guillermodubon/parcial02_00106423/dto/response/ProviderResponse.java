package com.guillermodubon.parcial02_00106423.dto.response;

import com.guillermodubon.parcial02_00106423.entities.ArticleType;

public record ProviderResponse(
        Long id,
        String name,
        ArticleType type,
        Boolean active
) {
}
