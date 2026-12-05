package com.chamaaqui.api.service.prestador;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import com.chamaaqui.api.config.exception.EntidadeNaoEncontradaException;
import com.chamaaqui.api.config.exception.ValidacaoException;
import com.chamaaqui.api.model.avaliacao.dto.ResumoAvaliacoesDTO;
import com.chamaaqui.api.model.categoria.CategoriaModel;
import com.chamaaqui.api.model.contatoprestador.ContatoPrestadorModel;
import com.chamaaqui.api.model.localizacao.CidadeModel;
import com.chamaaqui.api.model.prestador.PrestadorModel;
import com.chamaaqui.api.model.prestador.dto.FiltroBuscaPrestadorDTO;
import com.chamaaqui.api.model.prestador.dto.PrestadorEncontradoDTO;
import com.chamaaqui.api.model.prestador.enums.OrdenacaoBuscaPrestadorEnum;
import com.chamaaqui.api.model.servico.ServicoModel;
import com.chamaaqui.api.model.usuario.UsuarioModel;
import com.chamaaqui.api.model.usuario.enums.StatusContaEnum;
import com.chamaaqui.api.repository.prestador.PrestadorRepository;
import com.chamaaqui.api.service.usuario.UsuarioService;

@ExtendWith(MockitoExtension.class)
class PrestadorServiceTest {

    @Mock
    private PrestadorRepository prestadorRepository;

    @Mock
    private UsuarioService usuarioService;

    @InjectMocks
    private PrestadorService prestadorService;

    private final UUID usuarioId = UUID.randomUUID();

    @Test
    void deveBuscarPerfilDoUsuario() {
        PrestadorModel prestador = new PrestadorModel();
        when(prestadorRepository.findByUsuarioId(usuarioId)).thenReturn(Optional.of(prestador));

        assertThat(prestadorService.buscarDoUsuario(usuarioId)).isSameAs(prestador);
    }

    @Test
    void deveLancarNaoEncontradoQuandoUsuarioNaoTiverPerfil() {
        when(prestadorRepository.findByUsuarioId(usuarioId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> prestadorService.buscarDoUsuario(usuarioId))
                .isInstanceOf(EntidadeNaoEncontradaException.class);
    }

    @Test
    void deveReaproveitarPerfilExistente() {
        PrestadorModel prestador = new PrestadorModel();
        when(prestadorRepository.findByUsuarioId(usuarioId)).thenReturn(Optional.of(prestador));

        assertThat(prestadorService.buscarOuCriarDoUsuario(usuarioId)).isSameAs(prestador);
        verify(usuarioService, never()).buscarReferencia(usuarioId);
    }

    @Test
    void deveCriarPerfilNovoVinculadoAoUsuario() {
        UsuarioModel usuario = new UsuarioModel();
        when(prestadorRepository.findByUsuarioId(usuarioId)).thenReturn(Optional.empty());
        when(usuarioService.buscarReferencia(usuarioId)).thenReturn(usuario);

        PrestadorModel novo = prestadorService.buscarOuCriarDoUsuario(usuarioId);

        assertThat(novo.getId()).isNull();
        assertThat(novo.getUsuario()).isSameAs(usuario);
    }

    @Test
    void deveExibirPerfilPublicoDeContaAtiva() {
        PrestadorModel prestador = prestadorComConta(StatusContaEnum.ATIVA, false);
        when(prestadorRepository.findById(prestador.getId())).thenReturn(Optional.of(prestador));

        assertThat(prestadorService.buscarPublico(prestador.getId())).isSameAs(prestador);
    }

    @Test
    void deveOcultarPerfilRemovidoOuDeContaNaoAtiva() {
        PrestadorModel removido = prestadorComConta(StatusContaEnum.ATIVA, true);
        PrestadorModel suspenso = prestadorComConta(StatusContaEnum.SUSPENSA, false);
        when(prestadorRepository.findById(removido.getId())).thenReturn(Optional.of(removido));
        when(prestadorRepository.findById(suspenso.getId())).thenReturn(Optional.of(suspenso));

        assertThatThrownBy(() -> prestadorService.buscarPublico(removido.getId()))
                .isInstanceOf(EntidadeNaoEncontradaException.class);
        assertThatThrownBy(() -> prestadorService.buscarPublico(suspenso.getId()))
                .isInstanceOf(EntidadeNaoEncontradaException.class);
    }

    @Test
    void deveExigirLatitudeELongitudeJuntas() {
        assertThatCode(() -> prestadorService.validarCoordenadas(null, null)).doesNotThrowAnyException();
        assertThatCode(() -> prestadorService.validarCoordenadas(BigDecimal.ONE, BigDecimal.TEN)).doesNotThrowAnyException();
        assertThatThrownBy(() -> prestadorService.validarCoordenadas(BigDecimal.ONE, null))
                .isInstanceOf(ValidacaoException.class);
        assertThatThrownBy(() -> prestadorService.validarCoordenadas(null, BigDecimal.ONE))
                .isInstanceOf(ValidacaoException.class);
    }

    @Test
    void deveSubstituirColecoesAnteriores() {
        PrestadorModel prestador = new PrestadorModel();
        prestador.getCategorias().add(new CategoriaModel());
        prestador.getRegioesAtuacao().add(new CidadeModel());
        prestador.getContatos().add(new ContatoPrestadorModel());
        prestador.getServicos().add(new ServicoModel());
        CategoriaModel novaCategoria = new CategoriaModel();
        CidadeModel novaCidade = new CidadeModel();
        ContatoPrestadorModel novoContato = new ContatoPrestadorModel();

        prestadorService.substituirCategoriasERegioes(prestador, Set.of(novaCategoria), Set.of(novaCidade));
        prestadorService.substituirContatosEServicos(prestador, List.of(novoContato), List.of());

        assertThat(prestador.getCategorias()).containsExactly(novaCategoria);
        assertThat(prestador.getRegioesAtuacao()).containsExactly(novaCidade);
        assertThat(prestador.getContatos()).containsExactly(novoContato);
        assertThat(prestador.getServicos()).isEmpty();
    }

    @Test
    void deveAtualizarNotaMediaArredondadaETotal() {
        PrestadorModel prestador = new PrestadorModel();

        prestadorService.atualizarNota(prestador, new ResumoAvaliacoesDTO(10.0 / 3, 3L));

        assertThat(prestador.getNotaMedia()).isEqualByComparingTo("3.3");
        assertThat(prestador.getTotalAvaliacoes()).isEqualTo(3);

        prestadorService.atualizarNota(prestador, new ResumoAvaliacoesDTO(4.75, 4L));
        assertThat(prestador.getNotaMedia()).isEqualByComparingTo("4.8");
    }

    @Test
    void deveZerarNotaQuandoNaoHouverAvaliacoes() {
        PrestadorModel prestador = new PrestadorModel();
        prestador.setNotaMedia(new BigDecimal("4.0"));
        prestador.setTotalAvaliacoes(1);

        prestadorService.atualizarNota(prestador, new ResumoAvaliacoesDTO(null, 0L));

        assertThat(prestador.getNotaMedia()).isEqualByComparingTo("0");
        assertThat(prestador.getTotalAvaliacoes()).isZero();
    }

    @Test
    void deveBuscarComTravaOuLancarNaoEncontrado() {
        PrestadorModel prestador = new PrestadorModel();
        UUID id = UUID.randomUUID();
        UUID inexistente = UUID.randomUUID();
        when(prestadorRepository.buscarComTravaParaAtualizacao(id)).thenReturn(Optional.of(prestador));
        when(prestadorRepository.buscarComTravaParaAtualizacao(inexistente)).thenReturn(Optional.empty());

        assertThat(prestadorService.buscarComTravaParaAtualizarNota(id)).isSameAs(prestador);
        assertThatThrownBy(() -> prestadorService.buscarComTravaParaAtualizarNota(inexistente))
                .isInstanceOf(EntidadeNaoEncontradaException.class);
    }

    @Test
    void deveDefinirOrdenacaoPadraoDaBusca() {
        assertThat(prestadorService.definirOrdenacaoBusca(filtroBusca(null, null, null, null)))
                .isEqualTo(OrdenacaoBuscaPrestadorEnum.AVALIACAO);
        assertThat(prestadorService.definirOrdenacaoBusca(filtroBusca(BigDecimal.ONE, BigDecimal.TEN, null, null)))
                .isEqualTo(OrdenacaoBuscaPrestadorEnum.DISTANCIA);
        assertThat(prestadorService.definirOrdenacaoBusca(
                filtroBusca(BigDecimal.ONE, BigDecimal.TEN, null, OrdenacaoBuscaPrestadorEnum.PRECO)))
                .isEqualTo(OrdenacaoBuscaPrestadorEnum.PRECO);
    }

    @Test
    void deveExigirLocalizacaoParaDistancia() {
        assertThatThrownBy(() -> prestadorService.definirOrdenacaoBusca(
                filtroBusca(null, null, BigDecimal.TEN, null)))
                .isInstanceOf(ValidacaoException.class)
                .hasMessage("Informe latitude e longitude para filtrar por distância.");
        assertThatThrownBy(() -> prestadorService.definirOrdenacaoBusca(
                filtroBusca(null, null, null, OrdenacaoBuscaPrestadorEnum.DISTANCIA)))
                .isInstanceOf(ValidacaoException.class)
                .hasMessage("Informe latitude e longitude para ordenar por distância.");
        assertThatThrownBy(() -> prestadorService.definirOrdenacaoBusca(
                filtroBusca(BigDecimal.ONE, null, null, null)))
                .isInstanceOf(ValidacaoException.class);
    }

    @Test
    void deveBuscarIgnorandoOSortDoPageable() {
        FiltroBuscaPrestadorDTO filtro = filtroBusca(null, null, null, null);
        Page<PrestadorEncontradoDTO> pagina = new PageImpl<>(List.of());
        when(prestadorRepository.buscar(filtro, OrdenacaoBuscaPrestadorEnum.NOME, PageRequest.of(2, 10)))
                .thenReturn(pagina);

        assertThat(prestadorService.buscar(filtro, OrdenacaoBuscaPrestadorEnum.NOME,
                PageRequest.of(2, 10, Sort.by("usuario.senhaHash")))).isSameAs(pagina);
    }

    private FiltroBuscaPrestadorDTO filtroBusca(BigDecimal latitude, BigDecimal longitude, BigDecimal distanciaMaxima,
                                                OrdenacaoBuscaPrestadorEnum ordenacao) {
        return new FiltroBuscaPrestadorDTO(null, null, null, latitude, longitude, distanciaMaxima, null, null,
                null, null, ordenacao);
    }

    private PrestadorModel prestadorComConta(StatusContaEnum status, boolean removido) {
        UsuarioModel usuario = new UsuarioModel();
        usuario.setStatus(status);
        PrestadorModel prestador = new PrestadorModel();
        prestador.setId(UUID.randomUUID());
        prestador.setUsuario(usuario);
        prestador.setPerfilRemovido(removido);
        return prestador;
    }

    @Test
    void deveRemoverERestaurarPerfil() {
        PrestadorModel prestador = new PrestadorModel();
        when(prestadorRepository.save(prestador)).thenReturn(prestador);

        prestadorService.alterarRemocao(prestador, true);
        assertThat(prestador.getPerfilRemovido()).isTrue();

        prestadorService.alterarRemocao(prestador, false);
        assertThat(prestador.getPerfilRemovido()).isFalse();
    }

    @Test
    void naoDeveRemoverPerfilJaRemovidoNemRestaurarPerfilVisivel() {
        PrestadorModel removido = new PrestadorModel();
        removido.setPerfilRemovido(true);

        assertThatThrownBy(() -> prestadorService.alterarRemocao(removido, true))
                .isInstanceOf(ValidacaoException.class)
                .hasMessage("O perfil já está removido.");
        assertThatThrownBy(() -> prestadorService.alterarRemocao(new PrestadorModel(), false))
                .isInstanceOf(ValidacaoException.class)
                .hasMessage("O perfil não está removido.");
        verify(prestadorRepository, never()).save(any());
    }

    @Test
    void buscarPorIdDeveEncontrarPerfilMesmoRemovido() {
        PrestadorModel removido = new PrestadorModel();
        removido.setPerfilRemovido(true);
        UUID id = UUID.randomUUID();
        when(prestadorRepository.findById(id)).thenReturn(Optional.of(removido));

        assertThat(prestadorService.buscarPorId(id)).isSameAs(removido);
    }
}
