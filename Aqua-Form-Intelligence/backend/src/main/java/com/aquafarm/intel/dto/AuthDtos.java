package com.aquafarm.intel.dto;
import com.aquafarm.intel.domain.Role;
public class AuthDtos {
  public record LoginRequest(String username, String password) {}
  public record RegisterRequest(String username, String password, String fullName, Role role) {}
  public record AuthResponse(String token, String username, String fullName, String role) {}
}
