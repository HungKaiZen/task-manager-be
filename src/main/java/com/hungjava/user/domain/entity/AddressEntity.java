package com.hungjava.user.domain.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "tbl_address")
@Setter
@Getter
public class AddressEntity extends AbstractEntity<Long> {
    @Column(name = "apartment_number", length = 255)
    private String apartmentNumber;
    private String floor;
    private String building;
    @Column(name = "street_number", length = 255)
    private String streetNumber;

    @Column(name = "street_name", length = 255)
    private String streetName;

    private String city;

    private String country;
    @Column(name = "address_type", length = 255)
    private Integer addressType;

    @Column(name = "user_id")
    private Long userId;
}
