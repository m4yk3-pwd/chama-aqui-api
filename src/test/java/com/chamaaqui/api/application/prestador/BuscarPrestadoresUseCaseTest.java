package com.chamaaqui.api.application.prestador;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import com.chamaaqui.api.application.disponibilidade.mapper.DisponibilidadeMapper;
import com.chamaaqui.api.application.categoria.mapper.CategoriaMapper;
import com.chamaaqui.api.application.contatoprestador.mapper.ContatoPrestadorMapper;
import com.chamaaqui.api.application.fotoprestador.mapper.FotoPrestadorMapper;
import com.chamaaqui.api.application.localizacao.mapper.LocalizacaoMapper;
import com.chamaaqui.api.application.prestador.mapper.PrestadorMapper;
import com.chamaaqui.api.application.servico.mapper.ServicoMapper;
import com.chamaaqui.api.config.exception.ValidacaoException;
import com.chamaaqui.api.model.categoria.CategoriaModel;
import com.chamaaqui.api.model.localizacao.CidadeModel;
import com.chamaaqui.api.model.localizacao.EstadoModel;
import com.chamaaqui.api.model.prestador.PrestadorModel;
import com.chamaaqui.api.model.prestador.dto.BuscaPrestadoresDTO;
import com.chamaaqui.api.model.prestador.dto.FiltroBuscaPrestadorDTO;
import com.chamaaqui.api.model.prestador.dto.PrestadorEncontradoDTO;
import com.chamaaqui.api.model.prestador.dto.PrestadorResumoDTO;
import com.chamaaqui.api.model.prestador.enums.OrdenacaoBuscaPrestadorEnum;
import com.chamaaqui.api.model.usuario.UsuarioModel;
import com.chamaaqui.api.service.prestador.PrestadorService;

class BuscarPrestadoresUseCaseTest {

    private final PrestadorService prestadorService = mock(PrestadorService.class);
    private final BuscarPrestadoresUseCase buscarPrestadoresUseCase = new BuscarPrestadoresUseCase(prestadorService,
            new PrestadorMapper(new LocalizacaoMapper(), new CategoriaMapper(),
                    new ContatoPrestadorMapper(), new ServicoMapper(), new FotoPrestadorMapper(), new DisponibilidadeMapper()));
    private final FiltroBuscaPrestadorDTO filtro =
            new FiltroBuscaPrestadorDTO("eletric", null, null, null, null, null, null, null, null, null, null);
    private final Pageable pageable = PageRequest.of(0, 20);

    @Test
    void deveBuscarComAOrdenacaoDefinidaEConverterParaResumo() {
        PrestadorModel prestador = prestador();
        when(prestadorService.definirOrdenacaoBusca(filtro)).thenReturn(OrdenacaoBuscaPrestadorEnum.AVALIACAO);
        when(prestadorService.buscar(filtro, OrdenacaoBuscaPrestadorEnum.AVALIACAO, pageable)).thenReturn(
                new PageImpl<>(List.of(new PrestadorEncontradoDTO(prestador, new BigDecimal("80.00"), 3.24567)), pageable, 1));

        Page<PrestadorResumoDTO> pagina = buscarPrestadoresUseCase.execute(new BuscaPrestadoresDTO(filtro, pageable));

        PrestadorResumoDTO resumo = pagina.getContent().getFirst();
        assertThat(resumo.id()).isEqualTo(prestador.getId());
        assertThat(resumo.fotoUrl()).isEqualTo("https://imagens.chamaaqui.com.br/usuarios/ana.jpg");
        assertThat(resumo.cidade().uf()).isEqualTo("MG");
        assertThat(resumo.categorias()).containsExactly("Casa e manutenção", "Tecnologia");
        assertThat(resumo.menorPreco()).isEqualByComparingTo("80");
        assertThat(resumo.distanciaKm()).isEqualByComparingTo("3.2");
    }

    @Test
    void naoDeveBuscarQuandoOFiltroForInvalido() {
        when(prestadorService.definirOrdenacaoBusca(filtro))
                .thenThrow(new ValidacaoException("Informe latitude e longitude para ordenar por distância."));

        assertThatThrownBy(() -> buscarPrestadoresUseCase.execute(new BuscaPrestadoresDTO(filtro, pageable)))
                .isInstanceOf(ValidacaoException.class);
        verify(prestadorService, never()).buscar(any(), any(), any());
    }

    private PrestadorModel prestador() {
        EstadoModel minas = new EstadoModel();
        minas.setSigla("MG");
        CidadeModel ouroPreto = new CidadeModel();
        ouroPreto.setNome("Ouro Preto");
        ouroPreto.setEstado(minas);

        UsuarioModel usuario = new UsuarioModel();
        usuario.setFotoUrl("https://imagens.chamaaqui.com.br/usuarios/ana.jpg");

        PrestadorModel prestador = new PrestadorModel();
        prestador.setId(UUID.randomUUID());
        prestador.setUsuario(usuario);
        prestador.setNomeProfissional("Ana Eletricista");
        prestador.setCidade(ouroPreto);
        prestador.getCategorias().add(categoria("Tecnologia"));
        prestador.getCategorias().add(categoria("Casa e manutenção"));
        return prestador;
    }

    private CategoriaModel categoria(String nome) {
        CategoriaModel categoria = new CategoriaModel();
        categoria.setId(UUID.randomUUID());
        categoria.setNome(nome);
        return categoria;
    }
}
