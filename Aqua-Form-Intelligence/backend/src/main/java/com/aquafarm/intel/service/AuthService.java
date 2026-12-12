package com.aquafarm.intel.service;
import com.aquafarm.intel.domain.*; import com.aquafarm.intel.dto.AuthDtos.*; import com.aquafarm.intel.repo.UserRepository; import com.aquafarm.intel.security.JwtUtil;
import org.springframework.security.authentication.*; import org.springframework.security.crypto.password.PasswordEncoder; import org.springframework.stereotype.Service;
@Service
public class AuthService {
  private final UserRepository users; private final PasswordEncoder encoder; private final AuthenticationManager authManager; private final JwtUtil jwt; private final AuditService audit;
  public AuthService(UserRepository users, PasswordEncoder encoder, AuthenticationManager authManager, JwtUtil jwt, AuditService audit){
    this.users=users; this.encoder=encoder; this.authManager=authManager; this.jwt=jwt; this.audit=audit; }
  public AuthResponse register(RegisterRequest r){
    if (users.existsByUsername(r.username())) throw new IllegalArgumentException("Username already exists");
    User u = new User(); u.setUsername(r.username()); u.setPasswordHash(encoder.encode(r.password())); u.setFullName(r.fullName()); u.setRole(r.role()==null?Role.ANALYST:r.role());
    users.save(u); audit.log("REGISTER","User",u.getId().toString(),"User registered"); 
    return new AuthResponse(jwt.generate(u.getUsername(), u.getRole().name()), u.getUsername(), u.getFullName(), u.getRole().name());
  }
  public AuthResponse login(LoginRequest r){
    authManager.authenticate(new UsernamePasswordAuthenticationToken(r.username(), r.password()));
    User u = users.findByUsername(r.username()).orElseThrow();
    audit.log("LOGIN","User",u.getId().toString(),"User login");
    return new AuthResponse(jwt.generate(u.getUsername(), u.getRole().name()), u.getUsername(), u.getFullName(), u.getRole().name());
  }
}
