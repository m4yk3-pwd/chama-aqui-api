package com.chamaaqui.api.config.security;

import java.util.Set;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.chamaaqui.api.service.auth.TokenService;

import lombok.RequiredArgsConstructor;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@EnableConfigurationProperties(JwtProperties.class)
@RequiredArgsConstructor
public class SecurityConfig {

    private static final Set<String> ROTAS_PUBLICAS_POST = Set.of(
            "/auth/login",
            "/auth/cadastro",
            "/auth/refresh"
    );

    private static final String[] ROTAS_DOCUMENTACAO = {
            "/swagger-ui.html",
            "/swagger-ui/**",
            "/v3/api-docs/**"
    };

    private static final String[] ROTAS_PUBLICAS_GET = {
            "/categorias",
            "/categorias/*",
            "/estados",
            "/estados/*/cidades",
            "/tipos-contato",
            "/prestadores",
            "/prestadores/*",
            "/prestadores/*/avaliacoes"
    };

    private static final String[] ROTAS_SOMENTE_PRESTADOR = {
            "/prestadores/me/**"
    };

    private static final String[] ROTAS_SOMENTE_CLIENTE = {
            "/favoritos/**"
    };

    private static final String[] ROTAS_SOMENTE_ADMINISTRADOR = {
            "/admin/usuarios/**",
            "/admin/avaliacoes/**",
            "/admin/prestadores/**",
            "/admin/moderacoes/**"
    };

    private final TokenService tokenService;
    private final SecurityExceptionHandler securityExceptionHandler;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .cors(Customizer.withDefaults())
                .httpBasic(AbstractHttpConfigurer::disable)
                .formLogin(AbstractHttpConfigurer::disable)
                .sessionManagement(sessao -> sessao.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(rotas -> rotas
                        .requestMatchers(HttpMethod.POST, ROTAS_PUBLICAS_POST.toArray(String[]::new)).permitAll()
                        .requestMatchers(ROTAS_SOMENTE_PRESTADOR).hasRole("PRESTADOR")
                        .requestMatchers(ROTAS_SOMENTE_CLIENTE).hasRole("CLIENTE")
                        .requestMatchers(ROTAS_SOMENTE_ADMINISTRADOR).hasRole("ADMINISTRADOR")
                        .requestMatchers(HttpMethod.POST, "/solicitacoes", "/avaliacoes").hasRole("CLIENTE")
                        .requestMatchers(HttpMethod.GET, "/solicitacoes/enviadas").hasRole("CLIENTE")
                        .requestMatchers(HttpMethod.PATCH, "/solicitacoes/*/cancelar").hasRole("CLIENTE")
                        .requestMatchers(HttpMethod.GET, "/solicitacoes/recebidas").hasRole("PRESTADOR")
                        .requestMatchers(HttpMethod.PATCH, "/solicitacoes/*/concluir").hasRole("PRESTADOR")
                        .requestMatchers(HttpMethod.GET, ROTAS_PUBLICAS_GET).permitAll()
                        .requestMatchers(HttpMethod.GET, ROTAS_DOCUMENTACAO).permitAll()
                        .requestMatchers("/error").permitAll()
                        .anyRequest().authenticated())
                .exceptionHandling(excecoes -> excecoes
                        .authenticationEntryPoint(securityExceptionHandler)
                        .accessDeniedHandler(securityExceptionHandler))
                .addFilterBefore(
                        new JwtAuthenticationFilter(tokenService, securityExceptionHandler, ROTAS_PUBLICAS_POST),
                        UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(UserDetailsService userDetailsService,
                                                       PasswordEncoder passwordEncoder) {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder);
        provider.setPreAuthenticationChecks(usuario -> { });
        provider.setPostAuthenticationChecks(usuario -> { });
        return new ProviderManager(provider);
    }
}
