package com.aquafarm.intel.controller;
import com.aquafarm.intel.dto.AuthDtos.*; import com.aquafarm.intel.service.AuthService; import jakarta.validation.Valid; import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/auth")
public class AuthController {
  private final AuthService auth; public AuthController(AuthService auth){this.auth=auth;}
  @PostMapping("/register") public AuthResponse register(@RequestBody @Valid RegisterRequest r){ return auth.register(r); }
  @PostMapping("/login") public AuthResponse login(@RequestBody @Valid LoginRequest r){ return auth.login(r); }
}
