package com.zorvyn.finance.security;

import com.zorvyn.finance.domain.Role;
import com.zorvyn.finance.domain.UserAccount;
import com.zorvyn.finance.repository.UserAccountRepository;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final UserAccountRepository users;

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain) throws ServletException, IOException {

        String auth = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (auth == null || !auth.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        String raw = auth.substring(7);
        try {
            Claims claims = jwtService.parseClaims(raw);
            String username = claims.getSubject();
            Long uid = claims.get("uid", Long.class);
            Role role = Role.valueOf(claims.get("role", String.class));

            Optional<UserAccount> row = users.findById(uid);
            boolean sameUser =
                    row.filter(UserAccount::isActive)
                            .filter(u -> u.getUsername().equals(username))
                            .filter(u -> u.getRole() == role)
                            .isPresent();
            if (!sameUser) {
                SecurityContextHolder.clearContext();
                filterChain.doFilter(request, response);
                return;
            }

            AuthUser principal = new AuthUser(uid, username, "", role, true);
            var token = new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities());
            token.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
            SecurityContextHolder.getContext().setAuthentication(token);
        } catch (JwtException | IllegalArgumentException unused) {
            SecurityContextHolder.clearContext();
        }

        filterChain.doFilter(request, response);
    }
}
