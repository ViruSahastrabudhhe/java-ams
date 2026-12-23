package com.dem_ams.unit;

import com.dem_ams.dto.IUnitDetails;
import com.dem_ams.enums.UnitType;

import java.util.Collection;
import java.util.Map;
import java.util.Optional;

public interface UnitDetailsLoader {
    UnitType supports();
    Optional<? extends IUnitDetails> load(Long unitId);
    Map<Long, ? extends IUnitDetails> loadAll(Collection<Long> unitIds);
}
