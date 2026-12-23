package com.dem_ams.assembler;

import com.dem_ams.controller.UserController;
import com.dem_ams.dto.UserModelResponse;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@Component
public class UserModelAssembler implements RepresentationModelAssembler<UserModelResponse, EntityModel<UserModelResponse>> {

    @Override
    public  EntityModel<UserModelResponse> toModel(UserModelResponse userModel) {
        return EntityModel.of(userModel,
                linkTo(methodOn(UserController.class).getUser(null)).withSelfRel());
    }
}
