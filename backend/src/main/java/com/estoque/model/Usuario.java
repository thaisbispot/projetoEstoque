package com.estoque.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "usuarios")
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Nome é obrigatório")
    @Column(nullable = false, length = 100)
    private String nome;

    @NotBlank(message = "Sobrenome é obrigatório")
    @Column(nullable = false, length = 120)
    private String sobrenome;

    @NotBlank(message = "Matrícula é obrigatória")
    @Column(nullable = false, unique = true, length = 50)
    private String matricula;

    @NotBlank(message = "CPF é obrigatório")
    @Column(nullable = false, unique = true, length = 20)
    private String cpf;

    @NotBlank(message = "Sexo é obrigatório")
    @Column(nullable = false, length = 30)
    private String sexo;

    @NotNull(message = "Data de nascimento é obrigatória")
    @Column(name = "data_nascimento", nullable = false)
    private LocalDate dataNascimento;

    @Email(message = "E-mail inválido")
    @NotBlank(message = "E-mail é obrigatório")
    @Column(nullable = false, unique = true, length = 160)
    private String email;

    @NotBlank(message = "Telefone é obrigatório")
    @Column(nullable = false, length = 30)
    private String telefone;

    @NotBlank(message = "Usuário é obrigatório")
    @Column(nullable = false, unique = true, length = 80)
    private String usuario;

    @JsonIgnore
    @Column(name = "senha_hash", nullable = false, length = 255)
    private String senhaHash;

    @NotBlank(message = "Função é obrigatória")
    @Column(nullable = false, length = 100)
    private String funcao;

    @NotBlank(message = "CEP é obrigatório")
    @Column(nullable = false, length = 20)
    private String cep;

    @NotBlank(message = "Endereço é obrigatório")
    @Column(nullable = false, length = 200)
    private String endereco;

    @NotBlank(message = "Cidade é obrigatória")
    @Column(nullable = false, length = 120)
    private String cidade;

    @NotBlank(message = "Bairro é obrigatório")
    @Column(nullable = false, length = 120)
    private String bairro;

    @NotBlank(message = "Estado é obrigatório")
    @Column(nullable = false, length = 60)
    private String estado;

    @NotBlank(message = "Número é obrigatório")
    @Column(nullable = false, length = 30)
    private String numero;

    @Column(length = 120)
    private String complemento;

    @Column(nullable = false)
    private Boolean ativo = true;

    @Column(name = "criado_em", updatable = false)
    private LocalDateTime criadoEm;

    @Column(name = "atualizado_em")
    private LocalDateTime atualizadoEm;

    @PrePersist
    protected void onCreate() {
        criadoEm = LocalDateTime.now();
        atualizadoEm = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        atualizadoEm = LocalDateTime.now();
    }
}
