package com.authservices.Entity;

import com.authservices.Enum.USER_ROLE;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "roles")
@Getter
@Setter
public class Role {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID, generator = "uuid")
    @Column(updatable = false, nullable = false, length = 36)
    private String roleId;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, unique = true, length = 50)
    private USER_ROLE role;

    @Column(columnDefinition = "TEXT")
    private String description;


    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name = "role_permissions",
            joinColumns = @JoinColumn(name = "role_id"),
            inverseJoinColumns = @JoinColumn(name = "permission_id")
    )
    private Set<Permission> permissions = new HashSet<>();
}
