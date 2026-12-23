package com.dem_ams.repository;

import com.dem_ams.model.Address;
import com.dem_ams.model.Lease;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface AddressRepository extends JpaRepository<Address, Long> {
    @Query("SELECT add FROM Address add WHERE add.id = :id and add.user.id = :userId and add.deletedAt is null")
    Optional<Address> findByIdAndUserId(@Param("id") Long id, @Param("userId") Long userId);

    @Query("SELECT add FROM Address add WHERE add.user.id=:userId and add.deletedAt is null")
    Page<Address> findAllByUserId(@Param("userId") Long userId, PageRequest pageRequest);

    @Query("SELECT add FROM Address add WHERE add.deletedAt is null")
    Page<Address> findAll(PageRequest pageRequest);
}
