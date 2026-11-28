package org.delcom.ifs25003p6pbo2026springbootcashflow.framework.auth;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.delcom.ifs25003p6pbo2026springbootcashflow.domain.repository.IUserRepository;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Pengguna yang belum login dialihkan di sisi server (HTTP 302) dari "/" ke "/login",
 * sehingga browser tidak perlu memuat bundle Vaadin hanya untuk redirect lewat JavaScript.
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 10)
public class RootRedirectFilter extends OncePerRequestFilter {
    private final IUserRepository userRepository;

    public RootRedirectFilter(IUserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String root = request.getContextPath() + "/";
        return !"GET".equals(request.getMethod())
                || !root.equals(request.getRequestURI())
                || request.getParameter("v-r") != null;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        boolean loggedIn = AuthSession.currentUser(request.getSession(false), userRepository).isPresent();
        if (loggedIn) {
            chain.doFilter(request, response);
            return;
        }
        response.setHeader("Cache-Control", "no-store");
        response.sendRedirect(request.getContextPath() + "/login");
    }
}