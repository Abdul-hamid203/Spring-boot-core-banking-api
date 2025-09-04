package com.example.BankingApplication.Filters;

import com.example.BankingApplication.Configs.JwtComponent;
import com.example.BankingApplication.Services.UsersDetailService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Component
@RequiredArgsConstructor
public class JwtRequestFilter extends OncePerRequestFilter {
    private final JwtComponent jwtComponent;
    private final UsersDetailService usersDetailService;

    private static final List<String> whitelabels = List.of(
            "/swagger-ui.html",
            "/swagger-ui/**",
            "/v3/api-docs/**",
            "/v2/api-docs",
            "/swagger-resources/**",
            "/webjars/**",
            "/public/**"
    );
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {

        final String header = request.getHeader("Authorization");

        if(header == null){
            filterChain.doFilter(request,response);
            return;
        }

        if(!header.startsWith("Bearer "))
            return;

        final String token = header.substring(7);

        if(!jwtComponent.isValid(token))
            return;

        final String username = jwtComponent.getUsername(token);
        UserDetails authUser = usersDetailService.loadUserByUsername(username);

        if(SecurityContextHolder.getContext().getAuthentication() == null){
            UsernamePasswordAuthenticationToken authtoken = new UsernamePasswordAuthenticationToken(authUser,null,authUser.getAuthorities());
            authtoken.setDetails( new WebAuthenticationDetailsSource().buildDetails(request));

            SecurityContextHolder.getContext().setAuthentication(authtoken);
        }
        filterChain.doFilter(request,response);
    }
}
