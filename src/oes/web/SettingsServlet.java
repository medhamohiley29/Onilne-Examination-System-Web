package oes.web;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;

import oes.exception.DuplicateUserException;
import oes.exception.InvalidCredentialsException;
import oes.exception.ValidationException;
import oes.model.Role;
import oes.model.User;

/** Settings tabs (?tab=profile|security|notifications|appearance) for profile, password and photo. */
@WebServlet("/settings")
@MultipartConfig(maxFileSize = SettingsServlet.MAX_PHOTO_BYTES, maxRequestSize = SettingsServlet.MAX_PHOTO_BYTES + 4096)
public class SettingsServlet extends BaseServlet {

    private static final long serialVersionUID = 1L;
    static final long MAX_PHOTO_BYTES = 2L * 1024 * 1024;
    private static final List<String> TABS = Arrays.asList("profile", "security", "notifications", "appearance");

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String tab = param(req, "tab");
        req.setAttribute("tab", TABS.contains(tab) ? tab : "profile");
        render(req, resp, "settings", "Settings", "settings");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException, ServletException {
        if (CsrfFilter.isMultipart(req)) {
            savePhoto(req, resp);
            return;
        }
        switch (param(req, "action")) {
            case "password":
                changePassword(req);
                redirect(req, resp, "/settings?tab=security");
                break;
            case "profile":
                saveProfile(req);
                redirect(req, resp, "/settings?tab=profile");
                break;
            default:
                redirect(req, resp, "/settings");
                break;
        }
    }

    private void saveProfile(HttpServletRequest req) {
        User user = currentUser(req);
        try {
            User updated = user.getRole() == Role.STUDENT
                    ? Services.AUTH.updateStudentProfile(user, param(req, "fullName"), param(req, "rollNo"),
                            param(req, "email"), param(req, "phone"), param(req, "department"), param(req, "semester"))
                    : Services.AUTH.updateStaffProfile(user, param(req, "fullName"), param(req, "email"),
                            param(req, "department"));
            req.getSession().setAttribute(USER, updated);   // the session keeps its own copy of the user
            flashSuccess(req, "Profile saved.");
        } catch (ValidationException | DuplicateUserException | InvalidCredentialsException ex) {
            flashError(req, ex.getMessage());
        }
    }

    private void changePassword(HttpServletRequest req) {
        try {
            Services.AUTH.changePassword(currentUser(req), req.getParameter("current"),
                    req.getParameter("newPassword"), req.getParameter("confirm"));
            flashSuccess(req, "Your password has been changed. Use the new password the next time you log in.");
        } catch (ValidationException | InvalidCredentialsException ex) {
            flashError(req, ex.getMessage());
        }
    }

    /**
     * Multipart forms skip CsrfFilter because their fields can only be read here, after parsing.
     * Only this photo action can run from a multipart request, and only with a valid token.
     */
    private void savePhoto(HttpServletRequest req, HttpServletResponse resp) throws IOException, ServletException {
        try {
            Part part = req.getPart("photo");
            if (!CsrfFilter.isValid(req)) {
                resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Invalid form token.");
                return;
            }
            if (part == null || part.getSize() == 0) {
                flashError(req, "Choose a picture first.");
            } else {
                Services.PHOTOS.saveUpload(currentUser(req).getUserId(), part.getInputStream().readAllBytes());
                flashSuccess(req, "Profile picture updated.");
            }
        } catch (IllegalStateException tooLarge) {
            flashError(req, "That image is larger than 2 MB. Please choose a smaller one.");
        } catch (ValidationException ex) {
            flashError(req, ex.getMessage());
        }
        redirect(req, resp, "/settings?tab=profile");
    }
}
