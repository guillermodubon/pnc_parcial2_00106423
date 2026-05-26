package com.guillermodubon.parcial02_00106423.dto.request;

import com.guillermodubon.parcial02_00106423.entities.ArticleType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UpdateProviderRequest(
        @NotBlank(message = "El nombre del proveedor es obligatorio")
        @Size(max = 100, message = "El nombre del proveedor no debe superar 100 caracteres")
        String name,

        @NotNull(message = "El tipo del proveedor es obligatorio")
        ArticleType type,

        @NotNull(message = "El estado activo del proveedor es obligatorio")
        Boolean active
) {
}
