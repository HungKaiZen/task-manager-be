package com.hungjava.user.domain.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.util.Set;

@Entity
@Table(name = "tbl_permission")
@Setter
@Getter
public class Permission extends AbstractEntity<Integer> {

    private String name;

    private String description;

    @OneToMany(mappedBy = "permission")
    private Set<RoleHasPermission> permissions;
}
