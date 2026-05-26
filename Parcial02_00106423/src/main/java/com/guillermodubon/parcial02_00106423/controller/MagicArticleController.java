package com.guillermodubon.parcial02_00106423.controller;

import com.guillermodubon.parcial02_00106423.entities.ArticleType;
import com.guillermodubon.parcial02_00106423.dto.request.CreateArticleRequest;
import com.guillermodubon.parcial02_00106423.dto.request.UpdateArticleRequest;
import com.guillermodubon.parcial02_00106423.dto.response.ArticleResponse;
import com.guillermodubon.parcial02_00106423.service.MagicArticleService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/artefacts")
@RequiredArgsConstructor
public class MagicArticleController {

    private final MagicArticleService articleService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ArticleResponse create(@Valid @RequestBody CreateArticleRequest request) {
        return articleService.create(request);
    }

    @GetMapping
    public List<ArticleResponse> findAll(
            @RequestParam(required = false) ArticleType category,
            @RequestParam(required = false) Long provider,
            @RequestParam(required = false) Long providerId,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(required = false) BigDecimal priceMax
    ) {
        Long resolvedProviderId = providerId != null ? providerId : provider;
        BigDecimal resolvedMaxPrice = maxPrice != null ? maxPrice : priceMax;
        return articleService.findAll(category, resolvedProviderId, resolvedMaxPrice);
    }

    @GetMapping("/{id}")
    public ArticleResponse findById(@PathVariable Long id) {
        return articleService.findById(id);
    }

    @PutMapping("/{id}")
    public ArticleResponse update(@PathVariable Long id, @Valid @RequestBody UpdateArticleRequest request) {
        return articleService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        articleService.delete(id);
    }
}
