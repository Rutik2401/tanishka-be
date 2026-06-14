package com.tanishka.common.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Stateless auth: verifies the Bearer access token and populates the
 * SecurityContext with the principal + permission authorities. No DB hit per
 * request — authorities come from the verified token claims.
 */
@Component
public class JwtAuthFilter extends OncePerRequestFilter {

    private static final String BEARER = "Bearer ";

    private final JwtService jwtService;

    public JwtAuthFilter(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    @Override
    @SuppressWarnings("unchecked")
    protected void doFilterInternal(@NonNull HttpServletRequest request,
                                    @NonNull HttpServletResponse response,
                                    @NonNull FilterChain chain) throws ServletException, IOException {
        String header = request.getHeader("Authorization");
        if (header != null && header.startsWith(BEARER)
                && SecurityContextHolder.getContext().getAuthentication() == null) {
            String token = header.substring(BEARER.length());
            try {
                Claims claims = jwtService.parse(token);
                List<String> roles = claims.get("roles", List.class);
                List<String> perms = claims.get("perms", List.class);
                if (roles == null) roles = List.of();
                if (perms == null) perms = List.of();

                String schoolIdRaw = claims.get("schoolId", String.class);
                Long schoolId = (schoolIdRaw == null || schoolIdRaw.isBlank()) ? null : Long.valueOf(schoolIdRaw);

                AppUserPrincipal principal = new AppUserPrincipal(
                        UUID.fromString(claims.getSubject()),
                        claims.get("name", String.class),
                        claims.get("userType", String.class),
                        schoolId,
                        Set.copyOf(roles),
                        Set.copyOf(perms));

                // Authorities = permissions + ROLE_* for hasRole() checks.
                var authorities = perms.stream()
                        .map(SimpleGrantedAuthority::new)
                        .collect(Collectors.toList());
                roles.forEach(r -> authorities.add(new SimpleGrantedAuthority("ROLE_" + r)));

                var authentication = new UsernamePasswordAuthenticationToken(principal, null, authorities);
                authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                SecurityContextHolder.getContext().setAuthentication(authentication);
            } catch (JwtException | IllegalArgumentException ex) {
                // Invalid token → leave context unauthenticated; entry point returns 401.
                SecurityContextHolder.clearContext();
            }
        }
        chain.doFilter(request, response);
    }
}
