package app;

import javax.servlet.DispatcherType;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.*;

@WebServlet("/internal/check")
public class AreaCheckServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        if (request.getDispatcherType() != DispatcherType.FORWARD) {
            response.sendError(404);
            return;
        }
        try {
            for (String name : new String[]{"x", "y"}) {
                String[] values = request.getParameterValues(name);
                if (values == null || values.length != 1) {
                    throw new IllegalArgumentException("Передайте по одному X, Y и R");
                }
            }
            BigDecimal x = InputValidator.decimal(request.getParameter("x"));
            BigDecimal y = InputValidator.decimal(request.getParameter("y"));
            String[] raw = request.getParameterValues("r");
            if (raw == null || raw.length == 0 || raw.length > 5) {
                throw new IllegalArgumentException("R");
            }
            Set<BigDecimal> radii = new LinkedHashSet<>();
            for (String value : raw) {
                BigDecimal r = InputValidator.decimal(value).stripTrailingZeros();
                InputValidator.validate(x, y, r, "graph".equals(request.getParameter("source")));
                radii.add(r);
            }
            List<CheckResult> batch = new ArrayList<>();
            for (BigDecimal r : radii) {
                long checkStart = System.nanoTime();
                batch.add(new CheckResult(x, y, r, AreaChecker.isHit(x, y, r), System.nanoTime() - checkStart));
            }
            ControllerServlet.history(request).addAll(batch);
            request.setAttribute("batch", batch);
            request.setAttribute("result", batch.get(0));
            request.getRequestDispatcher("/WEB-INF/views/result.jsp").forward(request, response);
        } catch (IllegalArgumentException ex) {
            response.setStatus(400);
            request.setAttribute("error", "Проверьте значения X, Y и R.");
            request.getRequestDispatcher("/WEB-INF/views/index.jsp").forward(request, response);
        }
    }
}
