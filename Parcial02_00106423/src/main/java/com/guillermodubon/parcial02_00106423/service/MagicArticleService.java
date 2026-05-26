package com.guillermodubon.parcial02_00106423.service;

import com.guillermodubon.parcial02_00106423.entities.MagicArticle;
import com.guillermodubon.parcial02_00106423.entities.MagicProvider;
import com.guillermodubon.parcial02_00106423.entities.ArticleType;
import com.guillermodubon.parcial02_00106423.dto.request.CreateArticleRequest;
import com.guillermodubon.parcial02_00106423.dto.request.UpdateArticleRequest;
import com.guillermodubon.parcial02_00106423.dto.response.ArticleResponse;
import com.guillermodubon.parcial02_00106423.dto.response.ProviderResponse;
import com.guillermodubon.parcial02_00106423.exception.BadRequestException;
import com.guillermodubon.parcial02_00106423.exception.BusinessRuleException;
import com.guillermodubon.parcial02_00106423.exception.ConflictException;
import com.guillermodubon.parcial02_00106423.exception.NotFoundException;
import com.guillermodubon.parcial02_00106423.repository.MagicArticleRepository;
import com.guillermodubon.parcial02_00106423.repository.MagicProviderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class MagicArticleService {

    private final MagicArticleRepository articleRepository;
    private final MagicProviderRepository providerRepository;

    @Transactional
    public ArticleResponse create(CreateArticleRequest request) {
        String normalizedName = normalize(request.name());
        if (articleRepository.existsByNormalizedName(normalizedName)) {
            throw new ConflictException("Ya existe un articulo con ese nombre");
        }

        MagicProvider provider = getProvider(request.providerId());
        validateProvider(provider, request.type());

        MagicArticle article = MagicArticle.builder()
                .name(cleanName(request.name()))
                .normalizedName(normalizedName)
                .type(request.type())
                .price(request.price())
                .provider(provider)
                .build();

        return toResponse(articleRepository.save(article));
    }

    @Transactional(readOnly = true)
    public List<ArticleResponse> findAll(ArticleType type, Long providerId, BigDecimal maxPrice) {
        if (maxPrice != null && maxPrice.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BadRequestException("El precio maximo debe ser mayor a cero");
        }

        return articleRepository.findWithFilters(type, providerId, maxPrice)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public ArticleResponse findById(Long id) {
        return toResponse(getArticle(id));
    }

    @Transactional
    public ArticleResponse update(Long id, UpdateArticleRequest request) {
        MagicArticle article = getArticle(id);
        String normalizedName = normalize(request.name());

        if (articleRepository.existsByNormalizedNameAndIdNot(normalizedName, id)) {
            throw new ConflictException("Ya existe un articulo con ese nombre");
        }

        MagicProvider provider = getProvider(request.providerId());
        validateProvider(provider, request.type());

        article.setName(cleanName(request.name()));
        article.setNormalizedName(normalizedName);
        article.setType(request.type());
        article.setPrice(request.price());
        article.setProvider(provider);

        return toResponse(articleRepository.save(article));
    }

    @Transactional
    public void delete(Long id) {
        MagicArticle article = getArticle(id);
        articleRepository.delete(article);
    }

    private MagicArticle getArticle(Long id) {
        return articleRepository.findByIdWithProvider(id)
                .orElseThrow(() -> new NotFoundException("Articulo no encontrado"));
    }

    private MagicProvider getProvider(Long providerId) {
        return providerRepository.findById(providerId)
                .orElseThrow(() -> new NotFoundException("Proveedor no encontrado"));
    }

    private void validateProvider(MagicProvider provider, ArticleType articleType) {
        if (!Boolean.TRUE.equals(provider.getActive())) {
            throw new BusinessRuleException("El proveedor asignado esta inactivo");
        }

        if (provider.getType() != articleType) {
            throw new BusinessRuleException("El tipo del articulo debe coincidir con el tipo del proveedor");
        }
    }

    private ArticleResponse toResponse(MagicArticle article) {
        MagicProvider provider = article.getProvider();
        ProviderResponse providerResponse = new ProviderResponse(
                provider.getId(),
                provider.getName(),
                provider.getType(),
                provider.getActive()
        );

        return new ArticleResponse(
                article.getId(),
                article.getName(),
                article.getType(),
                article.getPrice(),
                providerResponse
        );
    }

    private String cleanName(String name) {
        return name == null ? null : name.trim();
    }

    private String normalize(String value) {
        return value == null ? null : value.trim().toLowerCase(Locale.ROOT);
    }

}
