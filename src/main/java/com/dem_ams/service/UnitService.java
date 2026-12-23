package com.dem_ams.service;

import com.dem_ams.exception.ResourceNotFoundException;
import com.dem_ams.dto.CommercialUnitDetails;
import com.dem_ams.dto.IUnitDetails;
import com.dem_ams.dto.ResidentialUnitDetails;
import com.dem_ams.dto.UnitRequest;
import com.dem_ams.model.CustomUserDetails;
import com.dem_ams.model.Property;
import com.dem_ams.enums.UnitType;
import com.dem_ams.repository.ResidentialUnitRepository;
import com.dem_ams.repository.UnitRepository;
import com.dem_ams.unit.CommercialUnit;
import com.dem_ams.unit.ResidentialUnit;
import com.dem_ams.unit.Unit;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.logging.Logger;

@Service
public class UnitService {

    private static final Logger logger = Logger.getLogger(UnitService.class.getName());

    private final UnitRepository unitRepository;
    private final ResidentialUnitRepository residentialUnitRepository;
    private final PropertyService propertyService;

    public UnitService(UnitRepository unitRepository,
                       ResidentialUnitRepository residentialUnitRepository,
                       PropertyService propertyService) {
        this.unitRepository = unitRepository;
        this.residentialUnitRepository = residentialUnitRepository;
        this.propertyService = propertyService;
    }

    public Unit getUnitForUser(Long id, String type, Long userId) {
        Unit unit = getUnitByIdAndLandlordProfileUserId(id, userId);
        IUnitDetails unitDetails = getUnitDetailsByUnitId(unit.getId(), type);
        unit.setUnitDetails(unitDetails);
        return unit;
    }

    public Unit getUnitByIdAndLandlordProfileUserId(Long id, Long userId) {
        return unitRepository.findByIdAndLandlordProfileUserId(id, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Could not find unit with id", String.valueOf(id)));
    }

    private ResidentialUnit getResidentialUnitByUnitId(Long unitId) {
        return residentialUnitRepository.findByUnitId(unitId)
                .orElseThrow(() -> new ResourceNotFoundException("Could not find residential unit with unitId", String.valueOf(unitId)));
    }

    private CommercialUnit getCommercialUnitByUnitId(Long unitId) {
        return new CommercialUnit();
    }

    public IUnitDetails getUnitDetailsByUnitId(Long unitId, String type) {
        UnitType unitType = UnitType.valueOf(type.toUpperCase());

        return switch (unitType) {
            case RESIDENTIAL -> ResidentialUnitDetails.from(getResidentialUnitByUnitId(unitId));
            case COMMERCIAL -> CommercialUnitDetails.from(getCommercialUnitByUnitId(unitId));
        };
    }

    public Page<Unit> getUnitsForUser(Pageable pageable, CustomUserDetails principal, String type) {
        UnitType unitType = UnitType.valueOf(type.toUpperCase());

        if (principal.isLandlord()) {
            return getUnitsByLandlordProfileUserId(principal.getUser().getId(), pageable);
        }

        return getAllUnits(pageable);
    }

    // TODO: could implement a factory for sorts?
    private Page<Unit> getAllUnits(Pageable pageable) {
        return unitRepository.findAll(
                PageRequest.of(
                        pageable.getPageNumber(),
                        pageable.getPageSize(),
                        pageable.getSortOr(Sort.by(Sort.Direction.ASC, "createdAt"))
                ));
    }

    private Page<Unit> getUnitsByLandlordProfileUserId(Long landlordProfileUserId, Pageable pageable) {
        return unitRepository.findAllByLandlordProfileUserId(landlordProfileUserId,
                PageRequest.of(
                        pageable.getPageNumber(),
                        pageable.getPageSize(),
                        pageable.getSortOr(Sort.by(Sort.Direction.ASC, "createdAt"))
                ));
    }

    @Transactional
    public Unit createUnit(UnitRequest unitRequest, Long landlordProfileUserId) {
        Property property = propertyService.getPropertyByIdAndLandlordProfileUserId(unitRequest.propertyId(), landlordProfileUserId);
        return toUnit(unitRequest, property);
    }

    @Transactional
    public void updateUnit(Unit unitToUpdate, UnitRequest unitRequest, Long landlordProfileUserId) {
        Property property = propertyService.getPropertyByIdAndLandlordProfileUserId(unitRequest.propertyId(), landlordProfileUserId);
        toUnit(unitRequest, property);
    }

    @Transactional
    public void deleteUnitById(Long id) { unitRepository.deleteById(id); }

    private Unit toUnit(UnitRequest unitRequest, Property property) {
        if (unitRequest.unitType().equals(UnitType.RESIDENTIAL)) {
            ResidentialUnit residentialUnit = createResidentialUnit(unitRequest);
            ResidentialUnitDetails residentialUnitDetails = ResidentialUnitDetails.from(residentialUnit);
            residentialUnit.setProperty(property);
            residentialUnit.setUnitType(unitRequest.unitType());
            residentialUnit.setBaseRent(unitRequest.baseRent());
            residentialUnit.setSquareMeters(unitRequest.squareMeters());
            residentialUnit.setCurrency(unitRequest.currency());
            residentialUnit.setStatus(unitRequest.status());
            residentialUnit.setUnitDetails(residentialUnitDetails);
            return unitRepository.saveAndFlush(residentialUnit);
        }
        return new ResidentialUnit();
    }

    private ResidentialUnit createResidentialUnit(UnitRequest unitRequest) {
        ResidentialUnit residentialUnit = new ResidentialUnit();
        ResidentialUnitDetails unitDetails = (ResidentialUnitDetails) unitRequest.unitDetails();
        residentialUnit.setUnitNumber(unitDetails.unit_number());
        residentialUnit.setFloor(unitDetails.unit_floor());
        residentialUnit.setBedroomQuantity(unitDetails.bedroom_quantity());
        residentialUnit.setBathroomQuantity(unitDetails.bathroom_quantity());
        return residentialUnit;
    }
}
