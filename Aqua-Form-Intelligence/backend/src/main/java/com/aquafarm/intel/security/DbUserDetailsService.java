package com.aquafarm.intel.security;
import com.aquafarm.intel.repo.UserRepository; import org.springframework.security.core.userdetails.*; import org.springframework.stereotype.Service;
@Service
public class DbUserDetailsService implements UserDetailsService {
  private final UserRepository repo; public DbUserDetailsService(UserRepository repo){this.repo=repo;}
  @Override public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
    var u = repo.findByUsername(username).orElseThrow(() -> new UsernameNotFoundException("User not found"));
    return User.withUsername(u.getUsername()).password(u.getPasswordHash()).roles(u.getRole().name()).disabled(!u.isEnabled()).build();
  }
}
