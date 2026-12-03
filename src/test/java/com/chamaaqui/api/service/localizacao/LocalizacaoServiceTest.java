package com.chamaaqui.api.service.localizacao;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import com.chamaaqui.api.config.exception.EntidadeNaoEncontradaException;
import com.chamaaqui.api.config.exception.ValidacaoException;
import com.chamaaqui.api.model.localizacao.CidadeModel;
import com.chamaaqui.api.model.localizacao.EstadoModel;
import com.chamaaqui.api.repository.localizacao.CidadeRepository;
import com.chamaaqui.api.repository.localizacao.EstadoRepository;

@ExtendWith(MockitoExtension.class)
class LocalizacaoServiceTest {

    @Mock
    private EstadoRepository estadoRepository;

    @Mock
    private CidadeRepository cidadeRepository;

    @InjectMocks
    private LocalizacaoService localizacaoService;

    private final Pageable pageable = PageRequest.of(0, 20);

    @Test
    void deveListarEstadosOrdenadosPorNome() {
        EstadoModel minas = new EstadoModel();
        when(estadoRepository.findAll(Sort.by("nome"))).thenReturn(List.of(minas));

        assertThat(localizacaoService.listarEstados()).containsExactly(minas);
    }

    @Test
    void deveBuscarEstadoComSiglaNormalizada() {
        EstadoModel minas = new EstadoModel();
        when(estadoRepository.findBySigla("MG")).thenReturn(Optional.of(minas));

        assertThat(localizacaoService.buscarEstadoPorSigla(" mg ")).isSameAs(minas);
    }

    @Test
    void deveLancarExcecaoQuandoSiglaNaoExistir() {
        when(estadoRepository.findBySigla("XX")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> localizacaoService.buscarEstadoPorSigla("xx"))
                .isInstanceOf(EntidadeNaoEncontradaException.class)
                .hasMessage("Estado com sigla XX não encontrado.");
    }

    @Test
    void deveBuscarCidadePorIdOuRejeitarInexistente() {
        CidadeModel ouroPreto = new CidadeModel();
        UUID id = UUID.randomUUID();
        UUID inexistente = UUID.randomUUID();
        when(cidadeRepository.findById(id)).thenReturn(Optional.of(ouroPreto));
        when(cidadeRepository.findById(inexistente)).thenReturn(Optional.empty());

        assertThat(localizacaoService.buscarCidadePorId(id)).isSameAs(ouroPreto);
        assertThatThrownBy(() -> localizacaoService.buscarCidadePorId(inexistente))
                .isInstanceOf(ValidacaoException.class);
    }

    @Test
    void deveBuscarCidadesPorIdsOuRejeitarQuandoAlgumaNaoExistir() {
        CidadeModel ouroPreto = new CidadeModel();
        Set<UUID> existentes = Set.of(UUID.randomUUID());
        Set<UUID> comInexistente = Set.of(UUID.randomUUID(), UUID.randomUUID());
        when(cidadeRepository.findAllById(existentes)).thenReturn(List.of(ouroPreto));
        when(cidadeRepository.findAllById(comInexistente)).thenReturn(List.of(ouroPreto));

        assertThat(localizacaoService.buscarCidadesPorIds(existentes)).containsExactly(ouroPreto);
        assertThatThrownBy(() -> localizacaoService.buscarCidadesPorIds(comInexistente))
                .isInstanceOf(ValidacaoException.class);
    }

    @Test
    void deveListarTodasAsCidadesQuandoNomeNaoForInformado() {
        EstadoModel minas = new EstadoModel();
        when(cidadeRepository.findByEstado(minas, pageable)).thenReturn(new PageImpl<>(List.of()));

        localizacaoService.listarCidades(minas, "  ", pageable);

        verify(cidadeRepository).findByEstado(minas, pageable);
        verify(cidadeRepository, never()).findByEstadoAndNomeContainingIgnoreCase(any(), any(), any());
    }

    @Test
    void deveFiltrarCidadesPeloTrechoDoNome() {
        EstadoModel minas = new EstadoModel();
        when(cidadeRepository.findByEstadoAndNomeContainingIgnoreCase(minas, "ouro", pageable))
                .thenReturn(new PageImpl<>(List.of()));

        localizacaoService.listarCidades(minas, " ouro ", pageable);

        verify(cidadeRepository).findByEstadoAndNomeContainingIgnoreCase(minas, "ouro", pageable);
        verify(cidadeRepository, never()).findByEstado(any(), any());
    }
}
