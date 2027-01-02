package com.incredibleindia.booking;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.*;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.*;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.*;
import org.springframework.web.filter.OncePerRequestFilter;
import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.*;

@Configuration @EnableMethodSecurity
class SecurityConfiguration {
 @Bean JwtRequestFilter jwtRequestFilter(JwtTokenService jwt,UserRepository users){return new JwtRequestFilter(jwt,users);}\n @Bean PasswordEncoder passwordEncoder(){return new BCryptPasswordEncoder(12);}
 @Bean SecretKey jwtKey(@Value("${app.jwt.secret}") String secret){
  if(secret==null||secret.getBytes(StandardCharsets.UTF_8).length<32)throw new IllegalStateException("JWT_SECRET must be at least 32 characters.");
  return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
 }
 @Bean JwtTokenService jwtTokenService(SecretKey key,@Value("${app.jwt.expiration-minutes:30}") long minutes){return new JwtTokenService(key,minutes);}
 @Bean SecurityFilterChain security(HttpSecurity http,JwtTokenService jwt,UserRepository users)throws Exception{
  return http.csrf(c->c.disable()).cors(c->{}).sessionManagement(s->s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
   .authorizeHttpRequests(a->a.requestMatchers("/api/auth/**","/api/catalog/**","/api/payments/razorpay/webhook","/actuator/health/**").permitAll().requestMatchers(HttpMethod.OPTIONS,"/**").permitAll().anyRequest().authenticated())
   .addFilterBefore(new JwtRequestFilter(jwt,users),UsernamePasswordAuthenticationFilter.class).build();
 }
 @Bean CorsConfigurationSource cors(@Value("${app.frontend-origin}") String origin){
  CorsConfiguration c=new CorsConfiguration();c.setAllowedOrigins(List.of(origin));c.setAllowedMethods(List.of("GET","POST","PUT","PATCH","DELETE","OPTIONS"));c.setAllowedHeaders(List.of("Authorization","Content-Type","X-Request-Id"));c.setAllowCredentials(false);
  UrlBasedCorsConfigurationSource s=new UrlBasedCorsConfigurationSource();s.registerCorsConfiguration("/api/**",c);return s;
 }
}
class JwtTokenService {
 private final SecretKey key;private final long minutes;
 JwtTokenService(SecretKey k,long m){key=k;minutes=m;}
 String issue(AppUser u){Instant now=Instant.now();return Jwts.builder().subject(u.id().toString()).claim("role",u.role().name()).issuedAt(Date.from(now)).expiration(Date.from(now.plusSeconds(minutes*60))).signWith(key).compact();}
 String subject(String token){return Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload().getSubject();}
}
class JwtRequestFilter extends OncePerRequestFilter {
 private final JwtTokenService jwt;private final UserRepository users;
 JwtRequestFilter(JwtTokenService j,UserRepository u){jwt=j;users=u;}
 @Override protected void doFilterInternal(HttpServletRequest req,HttpServletResponse res,FilterChain chain)throws ServletException,java.io.IOException{
  String h=req.getHeader("Authorization");
  if(h!=null&&h.startsWith("Bearer "))try{
   AppUser u=users.findById(UUID.fromString(jwt.subject(h.substring(7)))).orElse(null);
   if(u!=null&&u.enabled())org.springframework.security.core.context.SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(u.id().toString(),null,List.of(new SimpleGrantedAuthority("ROLE_"+u.role().name()))));
  }catch(Exception ignored){org.springframework.security.core.context.SecurityContextHolder.clearContext();}
  chain.doFilter(req,res);
 }
}