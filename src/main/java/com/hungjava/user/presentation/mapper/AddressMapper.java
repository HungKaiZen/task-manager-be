package com.hungjava.user.presentation.mapper;

import com.hungjava.user.domain.entity.AddressEntity;
import com.hungjava.user.presentation.dto.request.AddressCreationRequest;
import com.hungjava.user.presentation.dto.response.AddressResponse;

public class AddressMapper {

    public static AddressEntity toEntity(AddressCreationRequest dto) {
        AddressEntity address = new AddressEntity();

        address.setApartmentNumber(dto.getApartmentNumber());
        address.setFloor(dto.getFloor());
        address.setBuilding(dto.getBuilding());
        address.setStreetName(dto.getStreetName());
        address.setStreetName(dto.getStreetName());
        address.setCity(dto.getCity());
        address.setCountry(dto.getCountry());
        address.setAddressType(dto.getAddressType());

        return address;
    }


    public static AddressResponse toResponse(AddressEntity entity) {
        AddressResponse addressResponse = new AddressResponse();
        addressResponse.setApartmentNumber(entity.getApartmentNumber());
        addressResponse.setFloor(entity.getFloor());
        addressResponse.setBuilding(entity.getBuilding());
        addressResponse.setStreetNumber(entity.getStreetNumber());
        addressResponse.setStreetName(entity.getStreetName());
        addressResponse.setCity(entity.getCity());
        addressResponse.setCountry(entity.getCountry());
        addressResponse.setAddressType(entity.getAddressType());

        return addressResponse;
    }



}
