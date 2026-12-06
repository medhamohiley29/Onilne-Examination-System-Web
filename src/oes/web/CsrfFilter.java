package oes.web;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

/**
 * Stops cross-site request forgery: another website can't make a logged-in user's browser
 * submit a form here, because every POST must carry this session's secret token.
 * Multipart uploads are parsed by their servlet, which checks the token itself (see isValid).
 */
public class CsrfFilter implements Filter {

    static final String TOKEN = "csrfToken";
    static final String FIELD = "_csrf";
    private static final SecureRandom RANDOM = new SecureRandom();

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;

        if (req.getServletPath().startsWith("/assets/")) {
            chain.doFilter(request, response);
            return;
        }
        if ("POST".equalsIgnoreCase(req.getMethod()) && !isMultipart(req)) {
            if (!isValid(req)) {
                // Usually an expired session: send people back to log in rather than show an error.
                if (req.getSession(false) == null || req.getSession(false).getAttribute(BaseServlet.USER) == null) {
                    resp.sendRedirect(req.getContextPath() + "/login?expired=1");
                } else {
                    resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Invalid form token.");
                }
                return;
            }
        }
        ensureToken(req.getSession());
        chain.doFilter(request, response);
    }

    static boolean isMultipart(HttpServletRequest req) {
        String type = req.getContentType();
        return type != null && type.toLowerCase().startsWith("multipart/");
    }

    /** Compares in constant time, so response timing reveals nothing about the token. */
    static boolean isValid(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        String expected = session == null ? null : (String) session.getAttribute(TOKEN);
        String sent = req.getParameter(FIELD);
        return expected != null && sent != null && MessageDigest.isEqual(
                expected.getBytes(StandardCharsets.UTF_8), sent.getBytes(StandardCharsets.UTF_8));
    }

    private static void ensureToken(HttpSession session) {
        if (session.getAttribute(TOKEN) == null) {
            byte[] bytes = new byte[32];
            RANDOM.nextBytes(bytes);
            session.setAttribute(TOKEN, Base64.getUrlEncoder().withoutPadding().encodeToString(bytes));
        }
    }
}
