package com.guillermodubon.parcial02_00106423.service;

import com.guillermodubon.parcial02_00106423.entities.MagicProvider;
import com.guillermodubon.parcial02_00106423.dto.request.CreateProviderRequest;
import com.guillermodubon.parcial02_00106423.dto.request.UpdateProviderRequest;
import com.guillermodubon.parcial02_00106423.dto.response.ProviderResponse;
import com.guillermodubon.parcial02_00106423.exception.BusinessRuleException;
import com.guillermodubon.parcial02_00106423.exception.ConflictException;
import com.guillermodubon.parcial02_00106423.exception.NotFoundException;
import com.guillermodubon.parcial02_00106423.repository.MagicArticleRepository;
import com.guillermodubon.parcial02_00106423.repository.MagicProviderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
@RequiredArgsConstructor
public class MagicProviderService {

    private final MagicProviderRepository providerRepository;
    private final MagicArticleRepository articleRepository;

    @Transactional
    public ProviderResponse create(CreateProviderRequest request) {
        String normalizedName = normalize(request.name());
        if (providerRepository.existsByNormalizedName(normalizedName)) {
            throw new ConflictException("Ya existe un proveedor con ese nombre");
        }

        MagicProvider provider = MagicProvider.builder()
                .name(cleanName(request.name()))
                .normalizedName(normalizedName)
                .type(request.type())
                .active(request.active() == null || request.active())
                .build();

        return toResponse(providerRepository.save(provider));
    }

    @Transactional(readOnly = true)
    public ProviderResponse findById(Long id) {
        return toResponse(getProvider(id));
    }

    @Transactional
    public ProviderResponse update(Long id, UpdateProviderRequest request) {
        MagicProvider provider = getProvider(id);
        String normalizedName = normalize(request.name());

        if (providerRepository.existsByNormalizedNameAndIdNot(normalizedName, id)) {
            throw new ConflictException("Ya existe un proveedor con ese nombre");
        }

        if (articleRepository.existsByProvider_IdAndTypeNot(id, request.type())) {
            throw new BusinessRuleException("No se puede cambiar el tipo del proveedor porque tiene articulos de otro tipo");
        }

        provider.setName(cleanName(request.name()));
        provider.setNormalizedName(normalizedName);
        provider.setType(request.type());
        provider.setActive(request.active());

        return toResponse(providerRepository.save(provider));
    }

    @Transactional
    public void delete(Long id) {
        MagicProvider provider = getProvider(id);

        if (articleRepository.existsByProvider_Id(id)) {
            throw new ConflictException("No se puede eliminar un proveedor con articulos asociados");
        }

        providerRepository.delete(provider);
    }

    private MagicProvider getProvider(Long id) {
        return providerRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Proveedor no encontrado"));
    }

    private ProviderResponse toResponse(MagicProvider provider) {
        return new ProviderResponse(
                provider.getId(),
                provider.getName(),
                provider.getType(),
                provider.getActive()
        );
    }

    private String cleanName(String name) {
        return name == null ? null : name.trim();
    }

    private String normalize(String value) {
        return value == null ? null : value.trim().toLowerCase(Locale.ROOT);
    }
}
