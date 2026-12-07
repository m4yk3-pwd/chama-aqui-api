package com.chamaaqui.api.repository.favorito;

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
import org.springframework.data.domain.Sort;

import com.chamaaqui.api.model.favorito.FavoritoId;
import com.chamaaqui.api.model.favorito.FavoritoModel;
import com.chamaaqui.api.model.prestador.PrestadorModel;
import com.chamaaqui.api.model.usuario.UsuarioModel;
import com.chamaaqui.api.model.usuario.enums.StatusContaEnum;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class FavoritoRepositoryTest {

    private static final PageRequest MAIS_RECENTES = PageRequest.of(0, 20, Sort.by(Sort.Direction.DESC, "createdAt"));

    @Autowired
    private FavoritoRepository favoritoRepository;

    @Autowired
    private TestEntityManager entityManager;

    private UsuarioModel cliente;

    @BeforeEach
    void setUp() {
        entityManager.getEntityManager().createNativeQuery("TRUNCATE TABLE TB_USUARIO CASCADE").executeUpdate();

        cliente = usuario("Maria");
        UsuarioModel outroCliente = usuario("Paulo");
        PrestadorModel ana = prestador("Ana Eletricista");
        PrestadorModel bruno = prestador("Bruno Técnico");
        PrestadorModel removido = prestador("Carla Removida");
        removido.setPerfilRemovido(true);
        PrestadorModel suspenso = prestador("Daniel Suspenso");
        suspenso.getUsuario().setStatus(StatusContaEnum.SUSPENSA);

        favoritar(cliente, ana);
        favoritar(cliente, removido);
        favoritar(cliente, suspenso);
        favoritar(cliente, bruno);
        favoritar(outroCliente, ana);

        entityManager.flush();
        entityManager.clear();
    }

    @Test
    void deveListarSoFavoritosVisiveisDoClienteComTotalCorreto() {
        Page<FavoritoModel> pagina = favoritoRepository.buscarVisiveisDoUsuario(
                cliente.getId(), StatusContaEnum.ATIVA, MAIS_RECENTES);

        assertThat(nomes(pagina)).containsExactlyInAnyOrder("Ana Eletricista", "Bruno Técnico");
        assertThat(pagina.getTotalElements()).isEqualTo(2);
    }

    @Test
    void deveListarIdsDeTodosOsPrestadoresFavoritadosPeloCliente() {
        assertThat(favoritoRepository.buscarIdsDosPrestadoresDoUsuario(cliente.getId())).hasSize(4).doesNotHaveDuplicates();
    }

    @Test
    void devePaginar() {
        Page<FavoritoModel> pagina = favoritoRepository.buscarVisiveisDoUsuario(
                cliente.getId(), StatusContaEnum.ATIVA, PageRequest.of(1, 1, Sort.by(Sort.Direction.DESC, "createdAt")));

        assertThat(pagina.getContent()).hasSize(1);
        assertThat(pagina.getTotalElements()).isEqualTo(2);
    }

    @Test
    void deveRemoverPelaChaveCompostaSemAfetarOutrosClientes() {
        PrestadorModel ana = favoritoRepository.buscarVisiveisDoUsuario(cliente.getId(), StatusContaEnum.ATIVA, MAIS_RECENTES)
                .getContent().stream()
                .map(FavoritoModel::getPrestador)
                .filter(prestador -> prestador.getNomeProfissional().equals("Ana Eletricista"))
                .findFirst().orElseThrow();

        favoritoRepository.deleteById(new FavoritoId(cliente.getId(), ana.getId()));
        entityManager.flush();

        assertThat(favoritoRepository.existsById(new FavoritoId(cliente.getId(), ana.getId()))).isFalse();
        assertThat(favoritoRepository.count()).isEqualTo(4);
    }

    private List<String> nomes(Page<FavoritoModel> pagina) {
        return pagina.getContent().stream().map(favorito -> favorito.getPrestador().getNomeProfissional()).toList();
    }

    private UsuarioModel usuario(String nome) {
        UsuarioModel usuario = new UsuarioModel();
        usuario.setNome(nome);
        usuario.setEmail(nome.toLowerCase() + "." + System.nanoTime() + "@teste.com");
        usuario.setSenhaHash("hash");
        return entityManager.persist(usuario);
    }

    private PrestadorModel prestador(String nome) {
        PrestadorModel prestador = new PrestadorModel();
        prestador.setUsuario(usuario(nome));
        prestador.setNomeProfissional(nome);
        return entityManager.persist(prestador);
    }

    private void favoritar(UsuarioModel usuario, PrestadorModel prestador) {
        FavoritoModel favorito = new FavoritoModel();
        favorito.setId(new FavoritoId(usuario.getId(), prestador.getId()));
        favorito.setUsuario(usuario);
        favorito.setPrestador(prestador);
        entityManager.persist(favorito);
    }
}
