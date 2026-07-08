package com.estoque.service;

import com.estoque.dto.LoginRequestDTO;
import com.estoque.dto.UsuarioCadastroDTO;
import com.estoque.dto.UsuarioResponseDTO;
import com.estoque.model.Usuario;
import com.estoque.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import java.util.Base64;

@Service
@RequiredArgsConstructor
public class UsuarioService {

    private static final int ITERATIONS = 120_000;
    private static final int KEY_LENGTH = 256;
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private final UsuarioRepository usuarioRepository;

    @Transactional
    public UsuarioResponseDTO cadastrar(UsuarioCadastroDTO dto) {
        validarDuplicidade(dto);

        Usuario usuario = new Usuario();
        usuario.setNome(dto.getNome().trim());
        usuario.setSobrenome(dto.getSobrenome().trim());
        usuario.setMatricula(dto.getMatricula().trim());
        usuario.setCpf(dto.getCpf().trim());
        usuario.setSexo(dto.getSexo().trim());
        usuario.setDataNascimento(dto.getDataNascimento());
        usuario.setEmail(dto.getEmail().trim().toLowerCase());
        usuario.setTelefone(dto.getTelefone().trim());
        usuario.setUsuario(dto.getUsuario().trim());
        usuario.setSenhaHash(hashSenha(dto.getSenha()));
        usuario.setFuncao(dto.getFuncao().trim());
        usuario.setCep(dto.getCep().trim());
        usuario.setEndereco(dto.getEndereco().trim());
        usuario.setCidade(dto.getCidade().trim());
        usuario.setBairro(dto.getBairro().trim());
        usuario.setEstado(dto.getEstado().trim());
        usuario.setNumero(dto.getNumero().trim());
        usuario.setComplemento(normalizarOpcional(dto.getComplemento()));
        usuario.setAtivo(true);

        return UsuarioResponseDTO.fromEntity(usuarioRepository.save(usuario));
    }

    public UsuarioResponseDTO login(LoginRequestDTO dto) {
        Usuario usuario = usuarioRepository.findByUsuarioIgnoreCaseAndAtivoTrue(dto.getUsuario().trim())
                .orElseThrow(() -> new IllegalArgumentException("Usuário ou senha inválidos."));

        if (!senhaConfere(dto.getSenha(), usuario.getSenhaHash())) {
            throw new IllegalArgumentException("Usuário ou senha inválidos.");
        }

        return UsuarioResponseDTO.fromEntity(usuario);
    }

    private void validarDuplicidade(UsuarioCadastroDTO dto) {
        if (usuarioRepository.existsByUsuarioIgnoreCase(dto.getUsuario().trim())) {
            throw new IllegalArgumentException("Usuário já cadastrado.");
        }
        if (usuarioRepository.existsByEmailIgnoreCase(dto.getEmail().trim())) {
            throw new IllegalArgumentException("E-mail já cadastrado.");
        }
        if (usuarioRepository.existsByCpf(dto.getCpf().trim())) {
            throw new IllegalArgumentException("CPF já cadastrado.");
        }
        if (usuarioRepository.existsByMatriculaIgnoreCase(dto.getMatricula().trim())) {
            throw new IllegalArgumentException("Matrícula já cadastrada.");
        }
    }

    private String normalizarOpcional(String valor) {
        if (valor == null || valor.isBlank()) {
            return null;
        }
        return valor.trim();
    }

    private String hashSenha(String senha) {
        byte[] salt = new byte[16];
        SECURE_RANDOM.nextBytes(salt);
        byte[] hash = pbkdf2(senha.toCharArray(), salt, ITERATIONS);

        return "pbkdf2_sha256$" + ITERATIONS + "$"
                + Base64.getEncoder().encodeToString(salt) + "$"
                + Base64.getEncoder().encodeToString(hash);
    }

    private boolean senhaConfere(String senha, String senhaHash) {
        String[] partes = senhaHash.split("\\$");
        if (partes.length != 4 || !"pbkdf2_sha256".equals(partes[0])) {
            return false;
        }

        int iterations = Integer.parseInt(partes[1]);
        byte[] salt = Base64.getDecoder().decode(partes[2]);
        byte[] hashSalvo = Base64.getDecoder().decode(partes[3]);
        byte[] hashInformado = pbkdf2(senha.toCharArray(), salt, iterations);

        return MessageDigest.isEqual(hashSalvo, hashInformado);
    }

    private byte[] pbkdf2(char[] senha, byte[] salt, int iterations) {
        try {
            PBEKeySpec spec = new PBEKeySpec(senha, salt, iterations, KEY_LENGTH);
            SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
            return factory.generateSecret(spec).getEncoded();
        } catch (InvalidKeySpecException | java.security.NoSuchAlgorithmException e) {
            throw new IllegalStateException("Não foi possível proteger a senha.", e);
        }
    }
}
