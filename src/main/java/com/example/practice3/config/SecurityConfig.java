package com.example.practice3.config;

import org.springframework.boot.autoconfigure.security.servlet.PathRequest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;

@Configuration // bean 등록
@EnableWebSecurity // Security 설정 클래스명
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        // 비밀번호 암호화 도구
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)throws Exception {
        // SecurityFilterChain : 어떤 요청을 어떻게 보호할지 정의
        // 이 빈을 직접 만들면 boot 의 기본 보안설정( 모든 경로 잠금 + 로그인폼 ) 이 물러난다.
        http
                .csrf(AbstractHttpConfigurer::disable)
                // CSRF 보안끔
                // 쿠키세션이 아니라 Authorization 헤더로 토큰을 보내는 api 방식에서는 일반적으로 끈다.
                // 켜 두면 post 요청이 403 으로 거부됨
                .formLogin(AbstractHttpConfigurer::disable) // 기본 로그인폼 끔
                .httpBasic(AbstractHttpConfigurer::disable) // HTTP Basic 인증 끔
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                // SessionCreationPolicy.STATELESS : 세션을 만들지도 쓰지도 않음
                // h2 콘솔이 iframe 을 쓰는데 Security 가 기본으로 차단
                .headers(headers ->
                        headers.frameOptions(frame -> frame.sameOrigin()))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(PathRequest.toH2Console()).permitAll()
                        .requestMatchers(AntPathRequestMatcher.antMatcher("/error")).permitAll()
                        .requestMatchers(AntPathRequestMatcher.antMatcher("/api/auth/**")).permitAll()
                        .anyRequest().authenticated()
                // authorizeHttpRequests : 경로별 접근 규칙
                // 위에서 아래로 먼저 맞는 규칙이 적용,  anyRequest() 는 반드시 맨 마지막
                // PathRequest.toH2Console() : h2 콘솔 경로 매치, 문자열 패턴 대신 사용해서 위 예외를 피한다.
                // antMatcher("/error") : 경로를 ant 방식으로 명시, h2 콘솔이 켜진 상태에서는   requestMatchers("문자열") 이 예외를 던질 수 있어서 명시
                // anyRequest().authenticated() : 나머지는 모두 인증 필요
                );
        return http.build();
    }
}///
