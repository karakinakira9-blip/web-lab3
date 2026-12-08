package app;
import javax.servlet.DispatcherType;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.math.BigDecimal;

@WebServlet("/internal/check")
public class AreaCheckServlet extends HttpServlet {
    @Override protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        if (request.getDispatcherType() != DispatcherType.FORWARD) { response.sendError(404); return; }
        long start = System.nanoTime();
        try {
            for (String name : new String[]{"x","y","r"}) {
                String[] values = request.getParameterValues(name);
                if (values == null || values.length != 1) throw new IllegalArgumentException("Передайте по одному X, Y и R");
            }
            BigDecimal x = InputValidator.decimal(request.getParameter("x"));
            BigDecimal y = InputValidator.decimal(request.getParameter("y"));
            BigDecimal r = InputValidator.decimal(request.getParameter("r"));
            InputValidator.validate(x,y,r,"graph".equals(request.getParameter("source")));
            boolean hit = AreaChecker.isHit(x,y,r);
            CheckResult result = new CheckResult(x,y,r,hit,System.nanoTime()-start);
            ControllerServlet.history(request).add(result);
            request.setAttribute("result",result);
            request.getRequestDispatcher("/WEB-INF/views/result.jsp").forward(request,response);
        } catch (IllegalArgumentException ex) {
            response.setStatus(400);
            request.setAttribute("error", "Проверьте значения X, Y и R.");
            request.getRequestDispatcher("/WEB-INF/views/index.jsp").forward(request,response);
        }
    }
}
