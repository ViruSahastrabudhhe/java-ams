package com.dem_ams.dto;

import java.io.Serializable;

public record LandlordProfileRequest(
        String firstName,
        String middleName,
        String lastName,
        String phoneNumber
) implements Serializable {
}
