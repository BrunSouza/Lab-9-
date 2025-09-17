package br.ufpb.dcx.dsc.repositorios.models;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

@Entity
@Table(name = "tb_user")
@Getter
@Setter
public class User implements UserDetails {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "user_id")
    private Long userId;

    @Column(name = "nome")
    private String nome;

    @Column(name = "email", unique = true) // Email deve ser único
    private String email;

    @Column(name = "password")
    private String password; // <-- CAMPO ESSENCIAL PARA SENHA

    @Column(name = "role")
    private String role; // <-- CAMPO ESSENCIAL PARA PERMISSÃO

    @OneToOne
    @JoinColumn(name = "photo_id")
    private Photo photo;

    @ManyToMany
    @JoinTable(name = "org_user",
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "org_id"))
    private Collection<Organizacao> organizacaos;

    // MÉTODOS DA INTERFACE UserDetails IMPLEMENTADOS ABAIXO

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        // Retorna a permissão do usuário
        return List.of(new SimpleGrantedAuthority(this.role));
    }

    @Override
    public String getUsername() {
        // O Spring usará o email como "username" para login
        return this.email;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true; // Conta nunca expira
    }

    @Override
    public boolean isAccountNonLocked() {
        return true; // Conta nunca é bloqueada
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true; // Credenciais nunca expiram
    }

    @Override
    public boolean isEnabled() {
        return true; // Conta está sempre habilitada
    }
}