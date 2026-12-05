package com.chamaaqui.api.controller.prestador;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

import com.chamaaqui.api.model.disponibilidade.dto.DisponibilidadeResponseDTO;
import com.chamaaqui.api.model.disponibilidade.enums.DiaSemanaEnum;
import com.chamaaqui.api.application.prestador.AdicionarFotoPrestadorUseCase;
import com.chamaaqui.api.application.prestador.BuscarPerfilDoPrestadorUseCase;
import com.chamaaqui.api.application.prestador.BuscarPerfilPublicoPrestadorUseCase;
import com.chamaaqui.api.application.prestador.BuscarPrestadoresUseCase;
import com.chamaaqui.api.application.prestador.RemoverFotoPrestadorUseCase;
import com.chamaaqui.api.application.prestador.SalvarPerfilPrestadorUseCase;
import com.chamaaqui.api.config.exception.ArmazenamentoIndisponivelException;
import com.chamaaqui.api.config.exception.EntidadeNaoEncontradaException;
import com.chamaaqui.api.config.exception.ValidacaoException;
import com.chamaaqui.api.config.security.UsuarioAutenticado;
import com.chamaaqui.api.model.contatoprestador.dto.ContatoPrestadorResponseDTO;
import com.chamaaqui.api.model.fotoprestador.dto.EnvioFotoPrestadorDTO;
import com.chamaaqui.api.model.fotoprestador.dto.FotoPrestadorResponseDTO;
import com.chamaaqui.api.model.fotoprestador.dto.RemocaoFotoPrestadorDTO;
import com.chamaaqui.api.model.localizacao.dto.CidadeResponseDTO;
import com.chamaaqui.api.model.prestador.dto.BuscaPrestadoresDTO;
import com.chamaaqui.api.model.prestador.dto.PerfilPrestadorResponseDTO;
import com.chamaaqui.api.model.prestador.dto.PrestadorResumoDTO;
import com.chamaaqui.api.model.prestador.dto.SalvarPerfilPrestadorDTO;
import com.chamaaqui.api.model.prestador.enums.OrdenacaoBuscaPrestadorEnum;
import com.chamaaqui.api.model.usuario.enums.StatusContaEnum;

@WebMvcTest(PrestadorController.class)
@AutoConfigureMockMvc(addFilters = false)
class PrestadorControllerTest {

    private static final String CORPO_VALIDO = """
            {
              "nomeProfissional": "João Eletricista",
              "cidadeId": "3fa85f64-5717-4562-b3fc-2c963f66afa6",
              "categoriaIds": ["0b9a4a6e-0a8f-4d0f-9c5a-1d2e3f4a5b6c"],
              "regiaoCidadeIds": ["3fa85f64-5717-4562-b3fc-2c963f66afa6"],
              "contatos": [{ "tipo": "WHATSAPP", "valor": "(31) 99999-8888" }],
              "servicos": [{ "categoriaId": "0b9a4a6e-0a8f-4d0f-9c5a-1d2e3f4a5b6c", "titulo": "Instalação de chuveiro" }],
              "disponibilidades": [{ "dia": "SEGUNDA", "horaInicio": "08:00", "horaFim": "18:00" }]
            }
            """;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private SalvarPerfilPrestadorUseCase salvarPerfilPrestadorUseCase;

    @MockitoBean
    private BuscarPerfilDoPrestadorUseCase buscarPerfilDoPrestadorUseCase;

    @MockitoBean
    private BuscarPerfilPublicoPrestadorUseCase buscarPerfilPublicoPrestadorUseCase;

    @MockitoBean
    private BuscarPrestadoresUseCase buscarPrestadoresUseCase;

    @MockitoBean
    private AdicionarFotoPrestadorUseCase adicionarFotoPrestadorUseCase;

    @MockitoBean
    private RemoverFotoPrestadorUseCase removerFotoPrestadorUseCase;

    private final UUID usuarioId = UUID.randomUUID();
    private final UUID prestadorId = UUID.randomUUID();

    @Test
    void deveSalvarPerfilDoUsuarioLogado() throws Exception {
        when(salvarPerfilPrestadorUseCase.execute(any(SalvarPerfilPrestadorDTO.class))).thenReturn(resposta(true));

        mockMvc.perform(put("/prestadores/me").with(prestadorLogado())
                        .contentType(MediaType.APPLICATION_JSON).content(CORPO_VALIDO))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(prestadorId.toString()))
                .andExpect(jsonPath("$.contatos[0].link").value("https://wa.me/5531999998888"))
                .andExpect(jsonPath("$.disponibilidades[0].horaInicio").value("08:00"))
                .andExpect(jsonPath("$.disponibilidades[0].horaFim").value("18:00"));

        ArgumentCaptor<SalvarPerfilPrestadorDTO> captor = ArgumentCaptor.forClass(SalvarPerfilPrestadorDTO.class);
        verify(salvarPerfilPrestadorUseCase).execute(captor.capture());
        assertThat(captor.getValue().usuarioId()).isEqualTo(usuarioId);
        assertThat(captor.getValue().dados().nomeProfissional()).isEqualTo("João Eletricista");
        assertThat(captor.getValue().dados().servicos()).hasSize(1);
        assertThat(captor.getValue().dados().disponibilidades()).singleElement()
                .satisfies(disponibilidade -> assertThat(disponibilidade.horaFim()).isEqualTo(LocalTime.of(18, 0)));
    }

    @Test
    void deveRetornar400QuandoDisponibilidadeEstiverIncompleta() throws Exception {
        mockMvc.perform(put("/prestadores/me").with(prestadorLogado())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(CORPO_VALIDO.replace("\"horaFim\": \"18:00\"", "\"horaFim\": null")))
                .andExpect(status().isBadRequest());

        verify(salvarPerfilPrestadorUseCase, never()).execute(any());
    }

    @Test
    void deveRetornar400QuandoPerfilEstiverIncompleto() throws Exception {
        mockMvc.perform(put("/prestadores/me").with(prestadorLogado())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{ \"nomeProfissional\": \"João\", \"categoriaIds\": [], \"contatos\": [] }"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.details.length()").value(4));

        verify(salvarPerfilPrestadorUseCase, never()).execute(any());
    }

    @Test
    void deveRetornar400QuandoContatoDaListaForInvalido() throws Exception {
        String corpo = CORPO_VALIDO.replace("\"valor\": \"(31) 99999-8888\"", "\"valor\": \"\"");

        mockMvc.perform(put("/prestadores/me").with(prestadorLogado())
                        .contentType(MediaType.APPLICATION_JSON).content(corpo))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.details[0].field").value("contatos[0].valor"));
    }

    @Test
    void deveRetornar400QuandoRegraDeNegocioFalhar() throws Exception {
        when(salvarPerfilPrestadorUseCase.execute(any(SalvarPerfilPrestadorDTO.class)))
                .thenThrow(new ValidacaoException("Marque apenas um contato como principal."));

        mockMvc.perform(put("/prestadores/me").with(prestadorLogado())
                        .contentType(MediaType.APPLICATION_JSON).content(CORPO_VALIDO))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Marque apenas um contato como principal."));
    }

    @Test
    void deveRetornar400QuandoCorpoForMalFormatado() throws Exception {
        mockMvc.perform(put("/prestadores/me").with(prestadorLogado())
                        .contentType(MediaType.APPLICATION_JSON).content("{ \"nomeProfissional\": "))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Corpo da requisição inválido ou mal formatado."));
    }

    @Test
    void deveBuscarPerfilDoUsuarioLogado() throws Exception {
        when(buscarPerfilDoPrestadorUseCase.execute(usuarioId)).thenReturn(resposta(true));

        mockMvc.perform(get("/prestadores/me").with(prestadorLogado()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.latitude").value(-20.3857));
    }

    @Test
    void deveRetornar404QuandoPerfilAindaNaoExistir() throws Exception {
        when(buscarPerfilDoPrestadorUseCase.execute(usuarioId))
                .thenThrow(new EntidadeNaoEncontradaException("Perfil de prestador não encontrado."));

        mockMvc.perform(get("/prestadores/me").with(prestadorLogado()))
                .andExpect(status().isNotFound());
    }

    @Test
    void deveBuscarPerfilPublicoSemCoordenadas() throws Exception {
        when(buscarPerfilPublicoPrestadorUseCase.execute(prestadorId)).thenReturn(resposta(false));

        mockMvc.perform(get("/prestadores/{id}", prestadorId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nomeProfissional").value("João Eletricista"))
                .andExpect(jsonPath("$.latitude").doesNotExist())
                .andExpect(jsonPath("$.cidade.uf").value("MG"));
    }

    @Test
    void deveBuscarPrestadoresConvertendoOsParametros() throws Exception {
        UUID categoriaId = UUID.randomUUID();
        when(buscarPrestadoresUseCase.execute(any(BuscaPrestadoresDTO.class))).thenReturn(new PageImpl<>(
                List.of(new PrestadorResumoDTO(prestadorId, "João Eletricista", null, null, new BigDecimal("4.5"), 2,
                        List.of("Casa e manutenção"), new BigDecimal("80.00"), new BigDecimal("3.2"))),
                PageRequest.of(1, 5), 6));

        mockMvc.perform(get("/prestadores")
                        .param("termo", "eletric")
                        .param("categoriaId", categoriaId.toString())
                        .param("latitude", "-20.3857").param("longitude", "-43.5035")
                        .param("distanciaMaximaKm", "20")
                        .param("ordenacao", "PRECO")
                        .param("dia", "SABADO").param("horario", "19:00")
                        .param("page", "1").param("size", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].nomeProfissional").value("João Eletricista"))
                .andExpect(jsonPath("$.content[0].distanciaKm").value(3.2))
                .andExpect(jsonPath("$.page.totalElements").value(6));

        ArgumentCaptor<BuscaPrestadoresDTO> captor = ArgumentCaptor.forClass(BuscaPrestadoresDTO.class);
        verify(buscarPrestadoresUseCase).execute(captor.capture());
        assertThat(captor.getValue().filtro().termo()).isEqualTo("eletric");
        assertThat(captor.getValue().filtro().categoriaId()).isEqualTo(categoriaId);
        assertThat(captor.getValue().filtro().latitude()).isEqualByComparingTo("-20.3857");
        assertThat(captor.getValue().filtro().ordenacao()).isEqualTo(OrdenacaoBuscaPrestadorEnum.PRECO);
        assertThat(captor.getValue().filtro().dia()).isEqualTo(DiaSemanaEnum.SABADO);
        assertThat(captor.getValue().filtro().horario()).isEqualTo(LocalTime.of(19, 0));
        assertThat(captor.getValue().pageable().getPageNumber()).isEqualTo(1);
        assertThat(captor.getValue().pageable().getPageSize()).isEqualTo(5);
    }

    @Test
    void deveRetornar400QuandoFiltroDeBuscaForInvalido() throws Exception {
        mockMvc.perform(get("/prestadores").param("notaMinima", "6"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.details[0].field").value("notaMinima"));
        mockMvc.perform(get("/prestadores").param("ordenacao", "QUALQUER"))
                .andExpect(status().isBadRequest());
        mockMvc.perform(get("/prestadores").param("dia", "FERIADO"))
                .andExpect(status().isBadRequest());
        mockMvc.perform(get("/prestadores").param("horario", "25:00"))
                .andExpect(status().isBadRequest());

        verify(buscarPrestadoresUseCase, never()).execute(any());
    }

    @Test
    void deveAdicionarFotoAoPerfilDoUsuarioLogado() throws Exception {
        UUID fotoId = UUID.randomUUID();
        when(adicionarFotoPrestadorUseCase.execute(any(EnvioFotoPrestadorDTO.class))).thenReturn(
                new FotoPrestadorResponseDTO(fotoId, "https://imagens.chamaaqui.com.br/prestadores/foto.jpg",
                        "Quadro de energia", (short) 0));

        mockMvc.perform(multipart("/prestadores/me/fotos").file(imagem())
                        .param("textoAlternativo", "Quadro de energia").with(prestadorLogado()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(fotoId.toString()))
                .andExpect(jsonPath("$.url").value("https://imagens.chamaaqui.com.br/prestadores/foto.jpg"));

        ArgumentCaptor<EnvioFotoPrestadorDTO> captor = ArgumentCaptor.forClass(EnvioFotoPrestadorDTO.class);
        verify(adicionarFotoPrestadorUseCase).execute(captor.capture());
        assertThat(captor.getValue().usuarioId()).isEqualTo(usuarioId);
        assertThat(captor.getValue().textoAlternativo()).isEqualTo("Quadro de energia");
        assertThat(captor.getValue().arquivo().getOriginalFilename()).isEqualTo("foto.jpg");
    }

    @Test
    void deveRetornar400QuandoFotoNaoForEnviada() throws Exception {
        mockMvc.perform(multipart("/prestadores/me/fotos").with(prestadorLogado()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("O campo 'arquivo' é obrigatório."));

        verify(adicionarFotoPrestadorUseCase, never()).execute(any());
    }

    @Test
    void deveRetornar503QuandoArmazenamentoEstiverIndisponivel() throws Exception {
        when(adicionarFotoPrestadorUseCase.execute(any(EnvioFotoPrestadorDTO.class)))
                .thenThrow(new ArmazenamentoIndisponivelException("O armazenamento de imagens não está configurado."));

        mockMvc.perform(multipart("/prestadores/me/fotos").file(imagem()).with(prestadorLogado()))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.message").value("O armazenamento de imagens não está configurado."));
    }

    @Test
    void deveRemoverFotoDoPerfilDoUsuarioLogado() throws Exception {
        UUID fotoId = UUID.randomUUID();

        mockMvc.perform(delete("/prestadores/me/fotos/{fotoId}", fotoId).with(prestadorLogado()))
                .andExpect(status().isNoContent());

        verify(removerFotoPrestadorUseCase).execute(new RemocaoFotoPrestadorDTO(usuarioId, fotoId));
    }

    @Test
    void deveRetornar404QuandoFotoNaoForDoPrestador() throws Exception {
        UUID fotoId = UUID.randomUUID();
        when(removerFotoPrestadorUseCase.execute(new RemocaoFotoPrestadorDTO(usuarioId, fotoId)))
                .thenThrow(new EntidadeNaoEncontradaException("Foto não encontrada."));

        mockMvc.perform(delete("/prestadores/me/fotos/{fotoId}", fotoId).with(prestadorLogado()))
                .andExpect(status().isNotFound());
    }

    @AfterEach
    void limparUsuarioLogado() {
        SecurityContextHolder.clearContext();
    }

    private RequestPostProcessor prestadorLogado() {
        UsuarioAutenticado usuario = new UsuarioAutenticado(usuarioId, "joao@email.com", null, StatusContaEnum.ATIVA,
                List.of(new SimpleGrantedAuthority("ROLE_PRESTADOR")));
        return requisicao -> {
            SecurityContextHolder.getContext().setAuthentication(
                    UsernamePasswordAuthenticationToken.authenticated(usuario, null, usuario.getAuthorities()));
            return requisicao;
        };
    }

    private MockMultipartFile imagem() {
        return new MockMultipartFile("arquivo", "foto.jpg", MediaType.IMAGE_JPEG_VALUE, new byte[]{(byte) 0xFF, (byte) 0xD8, (byte) 0xFF});
    }

    private PerfilPrestadorResponseDTO resposta(boolean comCoordenadas) {
        return new PerfilPrestadorResponseDTO(
                prestadorId, "João Eletricista", null, null, null,
                new CidadeResponseDTO(UUID.randomUUID(), 3146107, "Ouro Preto", "MG"),
                comCoordenadas ? new BigDecimal("-20.3857") : null,
                comCoordenadas ? new BigDecimal("-43.5035") : null,
                null, BigDecimal.ZERO, 0, List.of(), List.of(),
                List.of(new ContatoPrestadorResponseDTO("WHATSAPP", "WhatsApp", "31999998888", true,
                        "https://wa.me/5531999998888")),
                List.of(), List.of(),
                List.of(new DisponibilidadeResponseDTO(DiaSemanaEnum.SEGUNDA, LocalTime.of(8, 0), LocalTime.of(18, 0))));
    }
}
