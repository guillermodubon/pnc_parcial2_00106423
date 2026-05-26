package com.guillermodubon.parcial02_00106423.dto.request;

import com.guillermodubon.parcial02_00106423.entities.ArticleType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record UpdateArticleRequest(
        @NotBlank(message = "El nombre del articulo es obligatorio")
        @Size(max = 120, message = "El nombre del articulo no debe superar 120 caracteres")
        String name,

        @NotNull(message = "La categoria del articulo es obligatoria")
        ArticleType type,

        @NotNull(message = "El precio del articulo es obligatorio")
        @DecimalMin(value = "0.0", inclusive = false, message = "El precio debe ser mayor a cero")
        BigDecimal price,

        @NotNull(message = "El proveedor del articulo es obligatorio")
        Long providerId
) {
}
