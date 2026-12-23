package com.dem_ams.service;

import com.dem_ams.dto.AddressRequest;
import com.dem_ams.exception.ResourceNotFoundException;
import com.dem_ams.model.Address;
import com.dem_ams.model.CustomUserDetails;
import com.dem_ams.model.UserModel;
import com.dem_ams.repository.AddressRepository;
import com.dem_ams.repository.UserModelRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.logging.Logger;

@Service
@Transactional
public class AddressService {
    private static final Logger LOGGER = Logger.getLogger(AddressService.class.getName());

    private final AddressRepository addressRepository;
    private final UserModelRepository userModelRepository;

    public AddressService(
            UserModelRepository userModelRepository,
            AddressRepository addressRepository) {
        this.userModelRepository = userModelRepository;
        this.addressRepository = addressRepository;
    }

    public Address getAddressForUser(Long id, CustomUserDetails principal) {
        if (principal.isAdmin()) {
            return getAddressById(id);
        }
        return getAddressByIdAndUserId(id, principal.getUser().getId());
    }

    public Address getAddressByIdAndUserId(Long id, Long userId) {
        return addressRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Could not find address with user id", String.valueOf(id)));
    }

    private Address getAddressById(Long id) {
        return addressRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Could not find address with id", String.valueOf(id)));
    }

    // TODO: get addresses: tenant -> my addresses. admin -> all my addresses. landlord -> addresses of tenants in a property
    public Page<Address> getAddressesForUser(Pageable pageable, CustomUserDetails principal) {
        if (principal.isAdmin()) {
            return getAllAddresses(pageable);
        }
        return getAllAddressesByUserId(principal.getUser().getId(), pageable);
    }

    private Page<Address> getAllAddressesByUserId(Long userId, Pageable pageable) {
        return addressRepository.findAllByUserId(userId,
                PageRequest.of(
                        pageable.getPageNumber(),
                        pageable.getPageSize(),
                        pageable.getSort()
        ));
    }

    private Page<Address> getAllAddresses(Pageable pageable) {
        return addressRepository.findAll(
                PageRequest.of(
                        pageable.getPageNumber(),
                        pageable.getPageSize(),
                        pageable.getSort()
        ));
    }

    public Address createAddress(AddressRequest addressRequest, Long userId) {
        UserModel userModel = userModelRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Could not find user with id", String.valueOf(userId)));

        Address addressToCreate = new Address();
        applyRequestToAddress(addressToCreate, addressRequest);
        addressToCreate.setUser(userModel);
        return addressRepository.saveAndFlush(addressToCreate);
    }

    public void updateAddress(Address addressToUpdate, AddressRequest addressRequest) {
        applyRequestToAddress(addressToUpdate, addressRequest);
        addressRepository.saveAndFlush(addressToUpdate);
    }

    private static void applyRequestToAddress(Address address, AddressRequest addressRequest) {
        address.setCountry(addressRequest.country());
        address.setAddressLine(addressRequest.addressLine());
        address.setCity(addressRequest.city());
        address.setProvince(addressRequest.province());
        address.setZipCode(addressRequest.zipCode());
        address.setStreet(addressRequest.street());
        address.setAddressType(addressRequest.addressType());
    }

    public void deleteAddressById(Long id) { addressRepository.deleteById(id); }
}
