package com.hungjava.user.presentation.dto.request;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AddressCreationRequest {

    private String apartmentNumber;
    private String floor;
    private String building;
    private String streetNumber;
    private String streetName;
    private String city;
    private String country;
    private Integer addressType;

}
