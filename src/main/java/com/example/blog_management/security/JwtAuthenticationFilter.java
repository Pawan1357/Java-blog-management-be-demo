// package com.example.blog_management.security;

// import jakarta.servlet.FilterChain;
// import jakarta.servlet.ServletException;
// import jakarta.servlet.http.HttpServletRequest;
// import jakarta.servlet.http.HttpServletResponse;
// import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
// import org.springframework.security.core.authority.SimpleGrantedAuthority;
// import org.springframework.security.core.context.SecurityContextHolder;
// import org.springframework.web.filter.OncePerRequestFilter;

// import java.io.IOException;
// import java.util.List;
// import java.util.stream.Collectors;

// import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
// import org.springframework.stereotype.Component;

// @Component
// public class JwtAuthenticationFilter extends OncePerRequestFilter {

//     private final JwtUtil jwtUtil;

//     public JwtAuthenticationFilter(JwtUtil jwtUtil) {
//         this.jwtUtil = jwtUtil;
//     }

//     @Override
//     protected void doFilterInternal(
//             HttpServletRequest request,
//             HttpServletResponse response,
//             FilterChain filterChain
//     ) throws ServletException, IOException {
//         // System.out.println("🔥 JWT FILTER HIT: " + request.getRequestURI());


//         String authHeader = request.getHeader("Authorization");

//         if (authHeader != null && authHeader.startsWith("Bearer ") && SecurityContextHolder.getContext().getAuthentication() == null) {

//             String token = authHeader.substring(7);

//             if (jwtUtil.isTokenValid(token)) {

//                 String username = jwtUtil.extractUsername(token);

//                 // @SuppressWarnings("unchecked")
//                 // List<String> roles = (List<String>) jwtUtil
//                 //         .getClaims(token)
//                 //         .get("roles");
//                 Object rolesObj = jwtUtil.getClaims(token).get("roles");

//                 List<SimpleGrantedAuthority> authorities = List.of();
                
//                 if (rolesObj instanceof List<?> rolesList) {
//                     authorities = rolesList.stream()
//                             .map(Object::toString)
//                             .map(SimpleGrantedAuthority::new)
//                             .toList();
//                 }


//                 // var authorities = roles.stream()
//                 //         .map(role -> new SimpleGrantedAuthority("ROLE_" + role))
//                 //         .collect(Collectors.toList());
//                 // Set<String> roles = user.getRoles();

//                 List<SimpleGrantedAuthority> authorities =
//                         roles == null
//                                 ? List.of()
//                                 : roles.stream()
//                                        .map(SimpleGrantedAuthority::new)
//                                        .toList();

//                 UsernamePasswordAuthenticationToken authentication =
//                         new UsernamePasswordAuthenticationToken(
//                                 username,
//                                 null,
//                                 authorities
//                         );

//                 // SecurityContextHolder.getContext()
//                 //         .setAuthentication(authentication);
//                 authentication.setDetails(
//                         new WebAuthenticationDetailsSource().buildDetails(request)
//                 );

//                 SecurityContextHolder.getContext().setAuthentication(authentication);
//             }
//         }

//         filterChain.doFilter(request, response);
//     }
// }

package com.example.blog_management.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;
import java.util.Objects;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;

    public JwtAuthenticationFilter(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        String requestUri = request.getRequestURI();
        String authHeader = request.getHeader("Authorization");

        System.out.println("--------------------------------------------------");
        System.out.println("🔐 JWT FILTER HIT");
        System.out.println("➡️ URI: " + requestUri);
        System.out.println("➡️ Authorization Header: " + authHeader);

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            System.out.println("⚠️ No Bearer token found, skipping authentication");
            filterChain.doFilter(request, response);
            return;
        }

        if (SecurityContextHolder.getContext().getAuthentication() != null) {
            System.out.println("ℹ️ Authentication already exists in context, skipping");
            filterChain.doFilter(request, response);
            return;
        }

        String token = authHeader.substring(7);

        if (!jwtUtil.isTokenValid(token)) {
            System.out.println("❌ Invalid or expired JWT token");
            filterChain.doFilter(request, response);
            return;
        }

        String username = jwtUtil.extractUsername(token);
        System.out.println("✅ Token valid for user: " + username);

        Object rolesObj = jwtUtil.getClaims(token).get("roles");
        System.out.println("📦 Raw roles claim: " + rolesObj);

        List<SimpleGrantedAuthority> authorities = List.of();

        if (rolesObj instanceof List<?> rolesList) {
            authorities = rolesList.stream()
                    .filter(Objects::nonNull)
                    .map(Object::toString)
                    .map(SimpleGrantedAuthority::new)
                    .toList();
        }

        System.out.println("🛂 Mapped Authorities: " + authorities);

        UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken(
                        username,
                        null,
                        authorities
                );

        authentication.setDetails(
                new WebAuthenticationDetailsSource().buildDetails(request)
        );

        SecurityContextHolder.getContext().setAuthentication(authentication);

        System.out.println("🎯 SecurityContext authentication SET");
        System.out.println("--------------------------------------------------");

        filterChain.doFilter(request, response);
    }
}
