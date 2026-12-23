package com.dem_ams.dto;

import com.dem_ams.unit.CommercialUnit;

public record CommercialUnitDetails(
) implements IUnitDetails {
    public static CommercialUnitDetails from(CommercialUnit commercialUnit) {
        return new CommercialUnitDetails();
    }
}
