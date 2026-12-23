package com.dem_ams.repository;

import com.dem_ams.unit.ResidentialUnit;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.Optional;

public interface ResidentialUnitRepository extends JpaRepository<ResidentialUnit, Long> {
    @Query("SELECT ru FROM ResidentialUnit ru WHERE ru.id = :unitId and ru.deletedAt is null")
    Optional<ResidentialUnit> findByUnitId(@Param("unitId") Long unitId);

    @Query("SELECT ru FROM ResidentialUnit ru WHERE ru.id IN :unitIds")
    Page<ResidentialUnit> findByUnitIdIn(@Param("unitIds") Collection<Long> unitIds, PageRequest pageRequest);
}
