package com.dem_ams.controller;

import com.dem_ams.assembler.AddressModelAssembler;
import com.dem_ams.dto.AddressResponse;
import com.dem_ams.dto.AddressRequest;
import com.dem_ams.dto.AddressResponse;
import com.dem_ams.model.Address;
import com.dem_ams.model.CustomUserDetails;
import com.dem_ams.model.Address;
import com.dem_ams.service.AddressService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PagedResourcesAssembler;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.PagedModel;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.logging.Logger;

@RestController
@RequestMapping("/api/addresses")
public class AddressController {
    private static Logger logger = Logger.getLogger(AddressController.class.getName());

    private final AddressService addressService;
    private final AddressModelAssembler addressAssembler;

    public AddressController(
            AddressService addressService,
            AddressModelAssembler addressAssembler) {
        this.addressService = addressService;
        this.addressAssembler = addressAssembler;
    }

    @GetMapping("/{requestedId}")
    public ResponseEntity<EntityModel<AddressResponse>> getAddressById(
            @PathVariable Long requestedId,
            @AuthenticationPrincipal CustomUserDetails principal) {
        Address address = addressService.getAddressForUser(requestedId, principal);
        AddressResponse addressResponse = AddressResponse.from(address);
        return ResponseEntity.ok(addressAssembler.toModel(addressResponse));
    }

    @GetMapping
    public ResponseEntity<PagedModel<EntityModel<AddressResponse>>> getAllAddresses(
            Pageable pageable,
            PagedResourcesAssembler<AddressResponse> pageAssembler,
            @AuthenticationPrincipal CustomUserDetails principal) {
        Page<Address> page = addressService.getAddressesForUser(pageable, principal);
        Page<AddressResponse> addressResponsePage = page.map(AddressResponse::from);
        return ResponseEntity.ok(pageAssembler.toModel(addressResponsePage));
    }

    @PostMapping
    public ResponseEntity<EntityModel<AddressResponse>> createAddress(
            @RequestBody AddressRequest addressRequest,
            @AuthenticationPrincipal CustomUserDetails principal) {
        Address address = addressService.createAddress(addressRequest, principal.getUser().getId());
        return new ResponseEntity<>(addressAssembler.toModel(AddressResponse.from(address)), HttpStatus.CREATED);
    }

    @PutMapping("/{requestedId}")
    public ResponseEntity<EntityModel<AddressResponse>> updateAddress(
            @RequestBody AddressRequest addressRequest,
            @PathVariable Long requestedId,
            @AuthenticationPrincipal CustomUserDetails principal) {
        Address address = addressService.getAddressForUser(requestedId, principal);
        addressService.updateAddress(address, addressRequest);
        return ResponseEntity.ok(addressAssembler.toModel(AddressResponse.from(address)));
    }

    @DeleteMapping("/{requestedId}")
    public ResponseEntity<Void> deleteAddress(
            @PathVariable Long requestedId,
            @AuthenticationPrincipal CustomUserDetails principal) {
        Address address = addressService.getAddressForUser(requestedId, principal);
        addressService.deleteAddressById(address.getId());
        return ResponseEntity.noContent().build();
    }
}
