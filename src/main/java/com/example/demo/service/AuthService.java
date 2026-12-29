package com.example.demo.service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Set;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.security.oauth2.jwt.JwtTimestampValidator;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.stereotype.Service;

import com.example.demo.dto.LoginResponse;
import com.example.demo.dto.UserInfo;
import com.example.demo.entity.AppUser;
import com.example.demo.exception.UnauthorizedException;
import com.example.demo.repository.AppUserRepository;

// 登入流程:
// 1. 檢查 Google 給的證明(ID token)是不是真的
// 2. 找到或建立這個使用者
// 3. 發一張我們網站自己的通行證(JWT)給前端
@Service
public class AuthService
{
    // Google 公開的「驗章用的公鑰」放在這個網址,用來確認證明真的是 Google 簽發的
    private static final String GOOGLE_KEYS_URL = "https://www.googleapis.com/oauth2/v3/certs";
    private static final Set<String> GOOGLE_ISSUERS = Set.of("accounts.google.com", "https://accounts.google.com");

    private final JwtDecoder googleTokenDecoder;
    private final JwtEncoder appTokenEncoder;
    private final AppUserRepository userRepository;
    private final long expireDays;

    public AuthService(
            @Value("${google.oauth.client-id}") String clientId,
            @Value("${app.jwt.expire-days}") long expireDays,
            JwtEncoder appTokenEncoder,
            AppUserRepository userRepository)
    {
        this.appTokenEncoder = appTokenEncoder;
        this.userRepository = userRepository;
        this.expireDays = expireDays;
        this.googleTokenDecoder = buildGoogleTokenDecoder(clientId);
    }

    // 檢查 Google 證明的規則:簽章正確(用 Google 的公鑰)、沒過期、是 Google 發的、而且是發給「我們網站」的
    private static JwtDecoder buildGoogleTokenDecoder(String clientId)
    {
        NimbusJwtDecoder decoder = NimbusJwtDecoder.withJwkSetUri(GOOGLE_KEYS_URL).build();

        OAuth2TokenValidator<Jwt> issuedByGoogle = jwt -> jwt.getClaim("iss") != null
                && GOOGLE_ISSUERS.contains(jwt.getClaim("iss").toString())
                        ? OAuth2TokenValidatorResult.success()
                        : OAuth2TokenValidatorResult.failure(new OAuth2Error("invalid_token", "不是 Google 簽發的", null));

        // aud(對象)要是我們的用戶端 ID:避免別的網站拿它收到的證明來登入我們的網站
        OAuth2TokenValidator<Jwt> issuedForUs = jwt -> jwt.getAudience() != null && jwt.getAudience().contains(clientId)
                ? OAuth2TokenValidatorResult.success()
                : OAuth2TokenValidatorResult.failure(new OAuth2Error("invalid_token", "不是發給這個網站的", null));

        decoder.setJwtValidator(new DelegatingOAuth2TokenValidator<>(new JwtTimestampValidator(), issuedByGoogle, issuedForUs));
        return decoder;
    }

    public LoginResponse loginWithGoogle(String credential)
    {
        // 1. 檢查證明。偽造、過期、不是給我們網站的,都會在這裡失敗
        Jwt google;
        try
        {
            google = googleTokenDecoder.decode(credential);
        }
        catch (JwtException e)
        {
            throw new UnauthorizedException("Google 登入驗證失敗,請重新登入");
        }

        // 2. 用 Google 帳號編號(sub)找使用者;第一次登入就建立新的。每次登入都更新名字、Email、大頭貼
        AppUser user = userRepository.findByGoogleSub(google.getSubject()).orElseGet(AppUser::new);
        user.setGoogleSub(google.getSubject());
        user.setEmail(google.getClaimAsString("email"));
        user.setName(google.getClaimAsString("name"));
        user.setPictureUrl(google.getClaimAsString("picture"));
        userRepository.save(user);

        // 3. 發通行證
        return new LoginResponse(issueToken(user), toUserInfo(user));
    }

    // 目前登入的人的資料(前端重新整理頁面時,用通行證問「我是誰」)
    public UserInfo getUserInfo(Long userId)
    {
        return userRepository.findById(userId)
                .map(this::toUserInfo)
                .orElseThrow(() -> new UnauthorizedException("找不到這個使用者,請重新登入"));
    }

    // 通行證內容:subject = 使用者 id、什麼時候發的、什麼時候過期。
    // 用 JWT_SECRET 簽名(HS256),別人沒有這把密鑰就偽造不了
    private String issueToken(AppUser user)
    {
        Instant now = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("chooseyourfood")
                .subject(user.getId().toString())
                .issuedAt(now)
                .expiresAt(now.plus(expireDays, ChronoUnit.DAYS))
                .build();
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        return appTokenEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
    }

    private UserInfo toUserInfo(AppUser user)
    {
        return new UserInfo(user.getName(), user.getEmail(), user.getPictureUrl());
    }
}
