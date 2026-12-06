package oes.web;

import java.io.IOException;
import java.util.Optional;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/** Serves the logged-in user's own picture, or the default avatar if they have none. */
@WebServlet("/photo")
public class PhotoServlet extends BaseServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Optional<byte[]> photo = Services.PHOTOS.find(currentUser(req).getUserId());
        if (!photo.isPresent()) {
            redirect(req, resp, "/assets/img/avatar.svg");
            return;
        }
        resp.setContentType("image/png");
        resp.setContentLength(photo.get().length);
        resp.getOutputStream().write(photo.get());
    }
}
