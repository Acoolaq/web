package servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.AreaChecker;
import model.PointResult;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class AreaCheckServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setContentType("text/html; charset=UTF-8");

        try {
            String[] xParams = req.getParameterValues("x");
            String yParam = req.getParameter("y");
            String rParam = req.getParameter("r");

            if (xParams == null || xParams.length == 0 || yParam == null || rParam == null) {
                throw new IllegalArgumentException("Не переданы обязательные параметры X, Y, R.");
            }

            double y = Double.parseDouble(yParam.trim().replace(',', '.'));
            double r = Double.parseDouble(rParam.trim().replace(',', '.'));
            boolean fromGraph = "true".equals(req.getParameter("fromGraph"));

            List<PointResult> batchResults = new ArrayList<>();

            for (String xRaw : xParams) {
                long start = System.nanoTime();
                double x = Double.parseDouble(xRaw.trim().replace(',', '.'));

                if (!fromGraph) {
                    AreaChecker.validateFormParams(x, y, r);
                } else {
                    AreaChecker.validateR(r);
                    if (y < -6.0 || y > 6.0 || x < -6.0 || x > 6.0) {
                        throw new IllegalArgumentException("Координаты точки выходят за пределы графика.");
                    }
                }

                boolean hit = AreaChecker.checkHit(x, y, r);
                long elapsedNanos = System.nanoTime() - start;
                batchResults.add(new PointResult(x, y, r, hit, AreaChecker.nowFormatted(), elapsedNanos));
            }

            HttpSession session = req.getSession(true);
            @SuppressWarnings("unchecked")
            List<PointResult> sessionResults = (List<PointResult>) session.getAttribute("results");
            if (sessionResults == null) {
                sessionResults = new ArrayList<>();
                session.setAttribute("results", sessionResults);
            }
            sessionResults.addAll(batchResults);

            renderResultPage(req, resp, batchResults);

        } catch (NumberFormatException e) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            renderErrorPage(req, resp, "Параметры X, Y и R должны быть корректными числами.");
        } catch (IllegalArgumentException e) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            renderErrorPage(req, resp, e.getMessage());
        }
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED, "Разрешен только метод POST.");
    }

    private void renderResultPage(HttpServletRequest req, HttpServletResponse resp, List<PointResult> results) throws IOException {
        try (PrintWriter out = resp.getWriter()) {
            out.println("<!DOCTYPE html>");
            out.println("<html lang='ru'>");
            out.println("<head>");
            out.println("    <meta charset='UTF-8'>");
            out.println("    <title>Результат проверки</title>");
            out.println("    <link rel='stylesheet' href='" + req.getContextPath() + "/css/style.css'>");
            out.println("</head>");
            out.println("<body>");
            out.println("    <table class='table' border='1' style='height: auto;'>");
            out.println("        <tr><td class='header-table'><header>");
            out.println("            <h1>Лабораторная работа №3 — Результат</h1>");
            out.println("            <p>Гаврилов Кирилл P3231  Вариант: 45671</p>");
            out.println("        </header></td></tr>");
            out.println("        <tr><td style='padding: 20px; text-align: center;'>");
            out.println("            <h3>Результаты текущей проверки:</h3>");
            out.println("            <table id='results'>");
            out.println("                <thead><tr><th>X</th><th>Y</th><th>R</th><th>Результат</th><th>Дата и время</th><th>Время выполнения</th></tr></thead>");
            out.println("                <tbody>");
            for (PointResult res : results) {
                out.printf(Locale.US,
                        "                <tr><td>%.2f</td><td>%.2f</td><td>%.2f</td><td style='font-weight:bold; color:%s;'>%s</td><td>%s</td><td>%d нс</td></tr>%n",
                        res.getX(), res.getY(), res.getR(),
                        res.isHit() ? "#16a34a" : "#dc2626",
                        res.isHit() ? "Попадание" : "Промах",
                        res.getCurrentTime(), res.getExecutionTimeNanos());
            }
            out.println("                </tbody>");
            out.println("            </table>");
            out.println("            <form method='POST' action='" + req.getContextPath() + "/controller' style='margin-top: 16px;'>");
            out.println("                <button type='submit'>Вернуться к форме</button>");
            out.println("            </form>");
            out.println("        </td></tr>");
            out.println("    </table>");
            out.println("</body>");
            out.println("</html>");
        }
    }

    private void renderErrorPage(HttpServletRequest req, HttpServletResponse resp, String message) throws IOException {
        try (PrintWriter out = resp.getWriter()) {
            out.println("<!DOCTYPE html>");
            out.println("<html lang='ru'>");
            out.println("<head>");
            out.println("    <meta charset='UTF-8'>");
            out.println("    <title>Ошибка запроса</title>");
            out.println("    <link rel='stylesheet' href='" + req.getContextPath() + "/css/style.css'>");
            out.println("</head>");
            out.println("<body>");
            out.println("<div class='container'>");
            out.println("    <h2>Ошибка валидации</h2>");
            out.println("    <p class='error-msg'>" + escapeHtml(message) + "</p>");
            out.println("    <form method='POST' action='" + req.getContextPath() + "/controller' class='back-form'>");
            out.println("        <button type='submit'>Вернуться к форме</button>");
            out.println("    </form>");
            out.println("</div>");
            out.println("</body>");
            out.println("</html>");
        }
    }

    private String escapeHtml(String s) {
        return s == null ? "" : s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
