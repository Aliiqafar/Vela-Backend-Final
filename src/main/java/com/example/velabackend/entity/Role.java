//package com.example.velabackend.entity;
//
//import com.example.velabackend.enums.UserRole;
//import com.example.velabackend.util.enum_converter.UserRoleTypeConverter;
//import jakarta.persistence.*;
//import lombok.AllArgsConstructor;
//import lombok.Getter;
//import lombok.NoArgsConstructor;
//import lombok.Setter;
//import org.springframework.stereotype.Service;
//
//import java.util.HashSet;
//import java.util.Set;
//
//@Entity
//@Table(name = "roles")
//@Getter
//@Setter
//@AllArgsConstructor
//@NoArgsConstructor
//public class Role {
//
//    @Id
//    @GeneratedValue(strategy = GenerationType.IDENTITY)
//    private Long id;
//
//    @Column(nullable = false, unique = true)
//    private String name; // e.g. "ROLE_BUYER", "ROLE_SELLER", "ROLE_ADMIN"
//
//    @Column(name = "user_system_role", nullable = false, updatable = false)
//    @Convert(converter = UserRoleTypeConverter.class)
//    private UserRole userSystemRole;
//
//    @Column()
//    private boolean active;
//
//    @Column(name = "created_by")
//    private String createdBy;
//
//    @ManyToMany(fetch = FetchType.LAZY, mappedBy = "role", cascade = CascadeType.MERGE)
//    private Set<UserEntity> users = new HashSet<>();
//}
