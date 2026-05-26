package com.guillermodubon.parcial02_00106423.dto.response;

import com.guillermodubon.parcial02_00106423.entities.ArticleType;

import java.math.BigDecimal;

public record ArticleResponse(
        Long id,
        String name,
        ArticleType type,
        BigDecimal price,
        ProviderResponse provider
) {
}
