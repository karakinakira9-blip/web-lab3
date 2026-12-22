package app;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;

@WebServlet("/controller")
public class ControllerServlet extends HttpServlet {
    static final String HISTORY = "history";
    static HistoryBean history(HttpServletRequest request) {
        HttpSession session = request.getSession();
        synchronized (session) {
            HistoryBean bean = (HistoryBean) session.getAttribute(HISTORY);
            if (bean == null) {
                bean = new HistoryBean();
                session.setAttribute(HISTORY, bean);
            }
            return bean;
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        response.setHeader("Cache-Control", "no-store");
        response.setCharacterEncoding("UTF-8");
        HistoryBean bean = history(request);
        boolean hasX = request.getParameter("x") != null;
        boolean hasY = request.getParameter("y") != null;
        boolean hasR = request.getParameter("r") != null;
        if (hasX && hasY && hasR) {
            request.getRequestDispatcher("/internal/check").forward(request, response);
        } else {
            if (hasX || hasY || hasR) {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                request.setAttribute("error", "Необходимо передать X, Y и R.");
            } else if ("clear".equals(request.getParameter("action"))) {
                bean.clear();
                response.sendRedirect(request.getContextPath()+"/controller");
                return;
            }
            request.getRequestDispatcher("/WEB-INF/views/index.jsp").forward(request, response);
        }
    }
}
