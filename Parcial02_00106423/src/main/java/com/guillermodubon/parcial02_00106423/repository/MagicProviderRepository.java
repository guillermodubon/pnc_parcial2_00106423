package com.guillermodubon.parcial02_00106423.repository;

import com.guillermodubon.parcial02_00106423.entities.MagicProvider;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MagicProviderRepository extends JpaRepository<MagicProvider, Long> {

    boolean existsByNormalizedName(String normalizedName);

    boolean existsByNormalizedNameAndIdNot(String normalizedName, Long id);
}
