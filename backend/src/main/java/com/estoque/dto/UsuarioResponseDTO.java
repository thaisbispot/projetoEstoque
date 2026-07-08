package com.estoque.dto;

import com.estoque.model.Usuario;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UsuarioResponseDTO {

    private Long id;
    private String nome;
    private String sobrenome;
    private String matricula;
    private String email;
    private String usuario;
    private String funcao;

    public static UsuarioResponseDTO fromEntity(Usuario usuario) {
        return UsuarioResponseDTO.builder()
                .id(usuario.getId())
                .nome(usuario.getNome())
                .sobrenome(usuario.getSobrenome())
                .matricula(usuario.getMatricula())
                .email(usuario.getEmail())
                .usuario(usuario.getUsuario())
                .funcao(usuario.getFuncao())
                .build();
    }
}
