package com.dem_ams.dto;

import com.dem_ams.enums.AddressType;
import com.dem_ams.model.Address;

import java.time.LocalDateTime;

public record AddressRequest (
    String country,
    String addressLine,
    String city,
    String province,
    String zipCode,
    String street,
    AddressType addressType
) {
}
