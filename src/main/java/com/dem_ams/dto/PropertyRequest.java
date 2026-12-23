package com.dem_ams.dto;

import com.dem_ams.enums.BillingType;

import java.io.Serializable;

public record PropertyRequest(
        String name,
        String propertyType,
        Double propertyValue,
        BillingType billingType,
        Double size,
        String description
) implements Serializable {
}
