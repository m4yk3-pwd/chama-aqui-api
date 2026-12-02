package com.chamaaqui.api.repository.usuario;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

import com.chamaaqui.api.model.usuario.UsuarioModel;
import com.chamaaqui.api.model.usuario.dto.FiltroBuscaUsuarioDTO;
import com.chamaaqui.api.model.usuario.enums.StatusContaEnum;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class UsuarioBuscaRepositoryTest {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private TestEntityManager entityManager;

    @BeforeEach
    void setUp() {
        entityManager.getEntityManager().createNativeQuery("TRUNCATE TABLE TB_USUARIO CASCADE").executeUpdate();

        usuario("Carla Souza", "carla@email.com", StatusContaEnum.ATIVA);
        usuario("Ana Lima", "ana@email.com", StatusContaEnum.SUSPENSA);
        usuario("Bruno Reis", "bruno.souza@email.com", StatusContaEnum.ATIVA);

        entityManager.flush();
        entityManager.clear();
    }

    @Test
    void deveListarTodosOrdenadosPorNomeQuandoNaoHouverFiltro() {
        assertThat(nomes(new FiltroBuscaUsuarioDTO(null, null)))
                .containsExactly("Ana Lima", "Bruno Reis", "Carla Souza");
    }

    @Test
    void deveBuscarTermoNoNomeOuNoEmailIgnorandoMaiusculas() {
        assertThat(nomes(new FiltroBuscaUsuarioDTO("SOUZA", null))).containsExactly("Bruno Reis", "Carla Souza");
        assertThat(nomes(new FiltroBuscaUsuarioDTO("ana@", null))).containsExactly("Ana Lima");
        assertThat(nomes(new FiltroBuscaUsuarioDTO("100%", null))).isEmpty();
    }

    @Test
    void deveFiltrarPorStatusECombinarComTermo() {
        assertThat(nomes(new FiltroBuscaUsuarioDTO(null, StatusContaEnum.SUSPENSA))).containsExactly("Ana Lima");
        assertThat(nomes(new FiltroBuscaUsuarioDTO("souza", StatusContaEnum.ATIVA)))
                .containsExactly("Bruno Reis", "Carla Souza");
    }

    @Test
    void devePaginarComTotalCorreto() {
        Page<UsuarioModel> pagina = usuarioRepository.buscar(new FiltroBuscaUsuarioDTO(null, null), PageRequest.of(1, 2));

        assertThat(pagina.getContent()).extracting(UsuarioModel::getNome).containsExactly("Carla Souza");
        assertThat(pagina.getTotalElements()).isEqualTo(3);
    }

    private List<String> nomes(FiltroBuscaUsuarioDTO filtro) {
        return usuarioRepository.buscar(filtro, PageRequest.of(0, 20)).getContent().stream()
                .map(UsuarioModel::getNome)
                .toList();
    }

    private void usuario(String nome, String email, StatusContaEnum status) {
        UsuarioModel usuario = new UsuarioModel();
        usuario.setNome(nome);
        usuario.setEmail(email);
        usuario.setSenhaHash("hash");
        usuario.setStatus(status);
        entityManager.persist(usuario);
    }
}
