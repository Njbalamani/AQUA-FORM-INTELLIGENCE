package com.aquafarm.intel.security;
import jakarta.servlet.*; import jakarta.servlet.http.*; import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder; import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component; import org.springframework.web.filter.OncePerRequestFilter; import java.io.IOException;
@Component
public class JwtAuthFilter extends OncePerRequestFilter {
  private final JwtUtil jwt; private final DbUserDetailsService uds;
  public JwtAuthFilter(JwtUtil jwt, DbUserDetailsService uds){this.jwt=jwt; this.uds=uds;}
  @Override protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain chain) throws ServletException, IOException {
    String h = req.getHeader("Authorization");
    if (h!=null && h.startsWith("Bearer ")) {
      String token = h.substring(7);
      try {
        String username = jwt.username(token);
        if (username!=null && SecurityContextHolder.getContext().getAuthentication()==null) {
          var details = uds.loadUserByUsername(username);
          var auth = new UsernamePasswordAuthenticationToken(details, null, details.getAuthorities());
          auth.setDetails(new WebAuthenticationDetailsSource().buildDetails(req));
          SecurityContextHolder.getContext().setAuthentication(auth);
        }
      } catch (Exception ignored) {}
    }
    chain.doFilter(req,res);
  }
}
