package com.hungjava.user.domain.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "tbl_group")
@Setter
@Getter
public class Group extends AbstractEntity<Integer> {

    private String name;

    private String description;

    @OneToOne
    @JoinColumn(name = "role_Id")
    private Role role;
}
