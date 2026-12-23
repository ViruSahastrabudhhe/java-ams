package com.dem_ams.dto;

import com.dem_ams.enums.AddressType;
import com.dem_ams.model.Address;

import java.time.LocalDateTime;

public record AddressResponse (
        Long id,
        String country,
        String address_line,
        String city,
        String province,
        String zip_code,
        String street,
        AddressType address_type,
        Long user_id,
        LocalDateTime created_at,
        LocalDateTime updated_at,
        LocalDateTime deleted_at
) {
    public static AddressResponse from(Address address) {
        return new AddressResponse(
                address.getId(),
                address.getCountry(),
                address.getAddressLine(),
                address.getCity(),
                address.getProvince(),
                address.getZipCode(),
                address.getStreet(),
                address.getAddressType(),
                address.getUser().getId(),
                address.getCreatedAt(),
                address.getUpdatedAt(),
                address.getDeletedAt()
        );
    }
}
