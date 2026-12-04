package it.tommasofloro.resource_allocation_backend.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.Check;

import java.lang.annotation.Target;

@Entity
@Table(name = "user_accounts")
@Check(constraints = "role <> 'RESPONSABILE_FUNZIONE' OR function_id IS NOT NULL")
public class UserAccount {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String username;

    @Column(name = "password_hash", nullable = false)
    private String passwordHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AccountRole role;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "function_id")
    private Function function;

    public UserAccount() {
    }

    public UserAccount(String username, String passwordHash, AccountRole role, Function function) {
        this.username = username;
        this.passwordHash = passwordHash;
        this.role = role;
        this.function = function;
    }

    public Long getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public AccountRole getRole() {
        return role;
    }

    public Function getFunction() {
        return function;
    }
}
