<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="ru">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1">
        <title>Лабораторная работа №3</title>
        <link rel="stylesheet" href="<%=request.getContextPath()%>/style.css">
    </head>
    <body>
        <table class="page">
            <tbody>
                <%@ include file="header.jspf" %>
                <tr>
                    <td id="canvas_cell">
                        <canvas id="plane" width="500" height="500" aria-label="Координатная плоскость">
                        </canvas>
                        <p class="hint">Зелёная точка попадает в область, красная не попадает, оранжевая — разные результаты для выбранных R. Выберите R и нажмите на график.</p>
                        <p id="graph_error" role="alert">
                        </p>
                    </td>
                    <td id="form_cell">
                        <form id="point_form" method="get" action="<%=request.getContextPath()%>/controller" novalidate>
                            <table class="form_table">
                                <tbody>
                                    <tr>
                                        <td>
                                            <label for="x_input">X:</label>
                                        </td>
                                        <td>
                                            <select id="x_input" name="x">
                                                <option value="">Выберите X</option>
                                                <% for(int x=-5;x<=3;x++){ %>
                                                    <option value="<%=x%>"><%=x%></option>
                                                <% } %>
                                            </select>
                                            <div class="error" id="x_error"></div>
                                        </td>
                                    </tr>
                                    <tr>
                                        <td>
                                            <label for="y_input">Y (−3 ... 3):</label>
                                        </td>
                                        <td>
                                            <input type="text" id="y_input" name="y" placeholder="например, 1.5" autocomplete="off" maxlength="256">
                                            <div class="error" id="y_error"></div>
                                        </td>
                                    </tr>
                                    <tr>
                                        <td>
                                            R:
                                        </td>
                                        <td>
                                            <div id="r_group" class="toggle_group" role="group" aria-label="Выбор R">
                                                <% for(String r:new String[]{"1","1.5","2","2.5","3"}) { %>
                                                    <button type="button" data-value="<%=r%>" aria-pressed="false"><%=r%></button>
                                                <% } %>
                                            </div>
                                            <div id="r_input" data-selected="${sessionScope.history.selectedR}"></div>
                                            <div class="error" id="r_error"></div>
                                        </td>
                                    </tr>
                                    <tr>
                                        <td colspan="2" class="submit_cell">
                                            <button type="submit" id="submit_btn">Проверить попадание</button>
                                        </td>
                                    </tr>
                                </tbody>
                            </table>
                        </form>
                        <form method="get" action="<%=request.getContextPath()%>/controller">
                            <input type="hidden" name="action" value="clear">
                            <button id="clear_btn" type="submit">Очистить историю</button>
                        </form>
                        <p id="request_status" class="error" role="alert">${requestScope.error}</p>
                    </td>
                </tr>
                <tr>
                    <td colspan="2" id="result_cell">
                        <h2>Результаты проверки</h2>
                        <%@ include file="history.jspf" %>
                    </td>
                </tr>
            </tbody>
        </table>
        <script src="<%=request.getContextPath()%>/script.js">
        </script>
    </body>
</html>
