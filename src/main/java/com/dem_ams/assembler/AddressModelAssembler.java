package com.dem_ams.assembler;

import com.dem_ams.controller.AddressController;
import com.dem_ams.dto.AddressResponse;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@Component
public class AddressModelAssembler implements RepresentationModelAssembler<AddressResponse, EntityModel<AddressResponse>>  {
    @Override
    public EntityModel<AddressResponse> toModel(AddressResponse entity) {
        return EntityModel.of(entity,
                linkTo(methodOn(AddressController.class).getAddressById(null, null)).withSelfRel()
        );
    }
}
