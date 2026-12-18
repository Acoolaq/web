<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List, java.util.Locale, model.PointResult" %>
<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Лабораторная №3</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
    <table class="table" border="1">
        <tr>
            <td colspan="2" class="header-table">
                <header>
                    <h1>Лабораторная работа №3</h1>
                    <p>Гаврилов Кирилл P3231  Вариант: 45671</p>
                </header>
            </td>
        </tr>
        <tr>
            <td class="left-column">
                <div class="canvas-graph">
                    <canvas id="graph" width="600px" height="600px"></canvas>
                </div>
                <form id="graph-form" method="POST" action="${pageContext.request.contextPath}/controller" novalidate>
                    <table class="table-form">
                        <tr>
                            <td><label>Изменения X: </label></td>
                            <td>
                                <div id="x-group" class="checkbox-group">
                                    <% String[] xs = {"-3", "-2", "-1", "0", "1", "2", "3", "4", "5"};
                                        for (String xv : xs) { %>
                                        <label><input type="checkbox" name="x" value="<%= xv %>"> <%= xv %></label>
                                    <% } %>
                                </div>
                                <div id="error-x" class="error-msg"></div>
                            </td>
                        </tr>
                        <tr>
                            <td><label for="input-y">Изменения Y: </label></td>
                            <td>
                                <input type="text" maxlength="10" id="input-y" placeholder="От -3 до 3 (не вкл.)" name="y">
                                <div id="error-y" class="error-msg"></div>
                            </td>
                        </tr>
                        <tr>
                            <td><label for="input-r">Изменения R: </label></td>
                            <td>
                                <input type="text" maxlength="10" id="input-r" placeholder="От 2 до 5 (не вкл.)" name="r" value="3">
                                <div id="error-r" class="error-msg"></div>
                            </td>
                        </tr>
                        <tr>
                            <td colspan="2" class="help-buttons">
                                <button type="submit" id="buttom-submit">Проверить</button>
                            </td>
                        </tr>
                    </table>
                </form>
            </td>
            <td class="right-column">
                <h3>История проверок:</h3>
                <div class="table-wrapper">
                    <table id="results">
                        <thead>
                            <tr>
                                <th>X</th>
                                <th>Y</th>
                                <th>R</th>
                                <th>Результат</th>
                                <th>Дата и время</th>
                                <th>Время выполнения</th>
                            </tr>
                        </thead>
                        <tbody id="results-body">
                        <%
                            @SuppressWarnings("unchecked")
                            List<PointResult> history = (List<PointResult>) session.getAttribute("results");
                            if (history != null && !history.isEmpty()) {
                                for (int i = history.size() - 1; i >= 0; i--) {
                                    PointResult item = history.get(i);
                        %>
                            <tr>
                                <td><%= String.format(Locale.US, "%.2f", item.getX()) %></td>
                                <td><%= String.format(Locale.US, "%.2f", item.getY()) %></td>
                                <td><%= String.format(Locale.US, "%.2f", item.getR()) %></td>
                                <td><%= item.isHit() ? "Попадание" : "Промах" %></td>
                                <td><%= item.getCurrentTime() %></td>
                                <td><%= item.getExecutionTimeNanos() %> нс</td>
                            </tr>
                        <%
                                }
                            }
                        %>
                        </tbody>
                    </table>
                </div>
            </td>
        </tr>
    </table>

    <script>
        window.SAVED_POINTS = [
            <% if (history != null) {
                for (int i = 0; i < history.size(); i++) {
                    PointResult p = history.get(i); %>
            { x: <%= p.getX() %>, y: <%= p.getY() %>, r: <%= p.getR() %>, hit: <%= p.isHit() %> }<%= (i < history.size() - 1) ? "," : "" %>
            <%  }
                } %>
        ];
        window.CONTROLLER_URL = "${pageContext.request.contextPath}/controller";
    </script>
    <script src="${pageContext.request.contextPath}/js/app.js"></script>
</body>
</html>
