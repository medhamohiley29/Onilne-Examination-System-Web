package oes.web;

import java.io.IOException;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import oes.model.User;

/** The site root: sends people to their dashboard, or to the login page. */
@WebServlet("")
public class HomeServlet extends BaseServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        User user = currentUser(req);
        redirect(req, resp, user == null ? "/login" : dashboardPath(user));
    }
}
