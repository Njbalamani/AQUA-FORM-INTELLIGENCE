package com.aquafarm.intel.security;
import io.jsonwebtoken.*; import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value; import org.springframework.stereotype.Component;
import javax.crypto.SecretKey; import java.nio.charset.StandardCharsets; import java.util.Date; import java.util.Map;
@Component
public class JwtUtil {
  private final SecretKey key; private final long expirationMs;
  public JwtUtil(@Value("${app.jwt.secret}") String secret, @Value("${app.jwt.expiration-minutes}") long expMin){
    this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8)); this.expirationMs = expMin*60_000; }
  public String generate(String username, String role){
    return Jwts.builder().subject(username).claims(Map.of("role",role)).issuedAt(new Date())
      .expiration(new Date(System.currentTimeMillis()+expirationMs)).signWith(key).compact(); }
  public Jws<Claims> parse(String token){ return Jwts.parser().verifyWith(key).build().parseSignedClaims(token); }
  public String username(String token){ return parse(token).getPayload().getSubject(); }
}
