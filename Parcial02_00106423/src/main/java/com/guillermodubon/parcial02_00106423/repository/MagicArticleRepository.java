package com.guillermodubon.parcial02_00106423.repository;

import com.guillermodubon.parcial02_00106423.entities.MagicArticle;
import com.guillermodubon.parcial02_00106423.entities.ArticleType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface MagicArticleRepository extends JpaRepository<MagicArticle, Long> {

    boolean existsByNormalizedName(String normalizedName);

    boolean existsByNormalizedNameAndIdNot(String normalizedName, Long id);

    boolean existsByProvider_Id(Long providerId);

    boolean existsByProvider_IdAndTypeNot(Long providerId, ArticleType type);

    @Query("""
            select a
            from MagicArticle a
            join fetch a.provider p
            where (:type is null or a.type = :type)
              and (:providerId is null or p.id = :providerId)
              and (:maxPrice is null or a.price <= :maxPrice)
            order by a.id
            """)
    List<MagicArticle> findWithFilters(
            @Param("type") ArticleType type,
            @Param("providerId") Long providerId,
            @Param("maxPrice") BigDecimal maxPrice
    );

    @Query("""
            select a
            from MagicArticle a
            join fetch a.provider
            where a.id = :id
            """)
    Optional<MagicArticle> findByIdWithProvider(@Param("id") Long id);
}
