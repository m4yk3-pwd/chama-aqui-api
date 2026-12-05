package com.chamaaqui.api.repository.moderacao;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import com.chamaaqui.api.model.moderacao.ModeracaoModel;
import com.chamaaqui.api.model.moderacao.enums.AcaoModeracaoEnum;
import com.chamaaqui.api.model.moderacao.enums.AlvoModeracaoEnum;
import com.chamaaqui.api.model.usuario.UsuarioModel;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class ModeracaoRepositoryTest {

    private static final PageRequest MAIS_RECENTES = PageRequest.of(0, 20, Sort.by(Sort.Direction.DESC, "createdAt"));

    @Autowired
    private ModeracaoRepository moderacaoRepository;

    @Autowired
    private TestEntityManager entityManager;

    @BeforeEach
    void setUp() {
        entityManager.getEntityManager().createNativeQuery("TRUNCATE TABLE TB_MODERACAO CASCADE").executeUpdate();

        UsuarioModel administrador = new UsuarioModel();
        administrador.setNome("Administrador");
        administrador.setEmail("admin." + System.nanoTime() + "@teste.com");
        administrador.setSenhaHash("hash");
        entityManager.persist(administrador);

        registrar(administrador, AlvoModeracaoEnum.AVALIACAO, AcaoModeracaoEnum.REMOVER);
        registrar(administrador, AlvoModeracaoEnum.PRESTADOR, AcaoModeracaoEnum.REMOVER);
        registrar(administrador, AlvoModeracaoEnum.USUARIO, AcaoModeracaoEnum.SUSPENDER);

        entityManager.flush();
        entityManager.clear();
    }

    @Test
    void deveListarTodosComAdministradorCarregado() {
        Page<ModeracaoModel> pagina = moderacaoRepository.findAllBy(MAIS_RECENTES);

        assertThat(pagina.getTotalElements()).isEqualTo(3);
        assertThat(pagina.getContent().getFirst().getUsuario().getNome()).isEqualTo("Administrador");
    }

    @Test
    void deveFiltrarPorAlvo() {
        Page<ModeracaoModel> pagina = moderacaoRepository.findByAlvo(AlvoModeracaoEnum.PRESTADOR, MAIS_RECENTES);

        assertThat(pagina.getContent()).extracting(ModeracaoModel::getAlvo).containsExactly(AlvoModeracaoEnum.PRESTADOR);
        assertThat(pagina.getTotalElements()).isEqualTo(1);
    }

    private void registrar(UsuarioModel administrador, AlvoModeracaoEnum alvo, AcaoModeracaoEnum acao) {
        ModeracaoModel moderacao = new ModeracaoModel();
        moderacao.setUsuario(administrador);
        moderacao.setAlvo(alvo);
        moderacao.setAlvoId(UUID.randomUUID());
        moderacao.setAcao(acao);
        entityManager.persist(moderacao);
    }
}
