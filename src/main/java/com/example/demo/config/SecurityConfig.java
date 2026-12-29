package com.example.demo.config;

import java.nio.charset.StandardCharsets;
import java.util.List;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import com.nimbusds.jose.jwk.source.ImmutableSecret;

// 登入相關設定:哪些 API 要登入、怎麼檢查通行證、允許哪些前端網址呼叫(CORS)
@Configuration
public class SecurityConfig
{
    // 簽通行證用的密鑰(從 JWT_SECRET 環境變數讀)。HS256 規定至少 32 個位元組
    @Bean
    SecretKey jwtSecretKey(@Value("${app.jwt.secret}") String secret)
    {
        byte[] bytes = secret.getBytes(StandardCharsets.UTF_8);
        if (bytes.length < 32)
        {
            throw new IllegalStateException("JWT_SECRET 至少要 32 個字元");
        }
        return new SecretKeySpec(bytes, "HmacSHA256");
    }

    // 檢查前端帶來的通行證:簽名對不對、有沒有過期
    @Bean
    JwtDecoder jwtDecoder(SecretKey jwtSecretKey)
    {
        return NimbusJwtDecoder.withSecretKey(jwtSecretKey).macAlgorithm(MacAlgorithm.HS256).build();
    }

    // 發通行證(AuthService 用)
    @Bean
    JwtEncoder jwtEncoder(SecretKey jwtSecretKey)
    {
        return new NimbusJwtEncoder(new ImmutableSecret<>(jwtSecretKey));
    }

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception
    {
        http
                .cors(Customizer.withDefaults())
                // CSRF 防護是給「用 Cookie 登入」的網站用的;我們用通行證放在請求標頭,不需要
                .csrf(AbstractHttpConfigurer::disable)
                // 不用 Session(伺服器不記住誰登入了),每次請求都看通行證
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        // 瀏覽器在跨網址請求前會先送 OPTIONS 詢問(CORS 預檢),要放行
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        // 登入本身當然不用先登入
                        .requestMatchers(HttpMethod.POST, "/api/auth/google").permitAll()
                        // 健康檢查(叫醒後端用)不用登入
                        .requestMatchers(HttpMethod.GET, "/api/health").permitAll()
                        // 其他全部要登入(搜尋、收藏、次數)
                        .anyRequest().authenticated())
                // 用 JWT 通行證登入:請求標頭要有 Authorization: Bearer 通行證
                .oauth2ResourceServer(oauth -> oauth.jwt(Customizer.withDefaults()));
        return http.build();
    }

    // 允許哪些前端網址呼叫後端(原本在 WebConfig,加了 Spring Security 之後改在這裡設定)
    @Bean
    CorsConfigurationSource corsConfigurationSource(@Value("${app.cors.allowed-origins}") String[] allowedOrigins)
    {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(List.of(allowedOrigins));
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE"));
        config.setAllowedHeaders(List.of("Authorization", "Content-Type"));
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/api/**", config);
        return source;
    }
}
