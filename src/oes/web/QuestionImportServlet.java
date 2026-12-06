package oes.web;

import java.io.IOException;
import java.io.InputStream;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;

import oes.exception.ValidationException;
import oes.service.QuestionImportService;
import oes.util.SheetReader;

/**
 * Excel upload on the Question Bank page. The file is checked first; if any row has a problem
 * nothing is saved and the problem rows are listed, otherwise every question is added at once.
 */
@WebServlet("/faculty/questions/import")
@MultipartConfig(maxFileSize = QuestionImportService.MAX_FILE_BYTES, maxRequestSize = QuestionImportService.MAX_FILE_BYTES + 8192)
public class QuestionImportServlet extends BaseServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException, ServletException {
        String examId = "";
        try {
            Part file = req.getPart("file");
            // Multipart forms skip CsrfFilter (their fields only exist after parsing), so check here.
            if (!CsrfFilter.isValid(req)) {
                resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Invalid form token.");
                return;
            }
            examId = param(req, "examId");
            Services.EXAMS.requireAuthor(currentUser(req), examId);
            if (file == null || file.getSize() == 0) {
                throw new ValidationException("Choose an Excel file first.");
            }
            byte[] data;
            try (InputStream in = file.getInputStream()) {
                data = SheetReader.readAll(in, QuestionImportService.MAX_FILE_BYTES);
            }
            QuestionImportService.Result result = Services.IMPORTER.parse(data, file.getSubmittedFileName());
            if (!result.isOk()) {
                flashError(req, "Nothing was imported. Please fix these and upload again:\n- "
                        + String.join("\n- ", result.getErrors()));
            } else {
                int added = Services.EXAMS.importQuestions(currentUser(req), examId, result.getQuestions());
                flashSuccess(req, added + (added == 1 ? " question" : " questions") + " imported from "
                        + file.getSubmittedFileName() + (result.isHeaderSkipped() ? " (the heading row was skipped)." : "."));
            }
        } catch (IllegalStateException tooLarge) {
            flashError(req, "That file is larger than 5 MB.");
        } catch (ValidationException ex) {
            flashError(req, ex.getMessage());
        }
        redirect(req, resp, "/faculty/questions" + (examId.isEmpty() ? "" : "?exam=" + encode(examId)));
    }
}
