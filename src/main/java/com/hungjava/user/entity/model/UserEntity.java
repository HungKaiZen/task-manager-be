package com.hungjava.user.entity.model;

import com.hungjava.auth.entity.RefreshTokenEntity;
import com.hungjava.common.constants.Gender;
import com.hungjava.common.constants.UserStatus;
import com.hungjava.common.constants.UserType;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.io.Serializable;
import java.time.Instant;
import java.util.*;

@Entity
@Table(name = "tbl_user")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserEntity extends AbstractEntity<Long> implements Serializable, UserDetails {
    @NotNull
    private String fullName;
    @NotNull
    private Date birthDate;
    @NotNull
    @Enumerated(EnumType.STRING)
    private Gender gender;
    @Column(name = "phone_number", unique = true, nullable = false)
    private String phoneNumber;
    @Column(name = "email", unique = true, nullable = false)
    private String email;
    @Column(name = "username", unique = true, nullable = false)
    private String username;
    @Column(nullable = false)
    private String password;
    @NotNull
    private String avatarUrl;
    @NotNull
    @Enumerated(EnumType.STRING)
    private UserType userType;
    @NotNull
    @Enumerated(EnumType.STRING)
    private UserStatus userStatus;

    @Column(name = "fail_attempts", nullable = false)
    private Integer failAttempts = 0;

    @Column(name = "locked_until")
    private Instant lockedUntil;

    @OneToMany(mappedBy = "user" , fetch = FetchType.EAGER, cascade = CascadeType.ALL)
    private Set<UserHasRole> roles = new HashSet<>();

    @OneToMany(mappedBy = "user")
    private Set<GroupHasUser> groups = new HashSet<>();

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<RefreshTokenEntity> refreshTokens = new ArrayList<>();

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        // get roles by user_id
        List<Role> roleList = roles.stream().map(UserHasRole::getRole).toList();
        // get role name
        List<String> roleNames = roleList.stream().map(Role::getName).toList();
        return roleNames.stream().map(SimpleGrantedAuthority::new).toList();
    }

    @Override
    public boolean isAccountNonExpired() {
        return UserDetails.super.isAccountNonExpired();
    }

    @Override
    public boolean isAccountNonLocked() {
        return UserDetails.super.isAccountNonLocked();
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return UserDetails.super.isCredentialsNonExpired();
    }

    @Override
    public boolean isEnabled() {
        return String.valueOf(UserStatus.ACTIVE).equalsIgnoreCase(String.valueOf(getUserStatus()));
    }
}
