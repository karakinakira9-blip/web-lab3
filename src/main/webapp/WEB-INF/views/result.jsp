<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html><html lang="ru"><head><meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1"><title>Результат проверки</title><link rel="stylesheet" href="<%=request.getContextPath()%>/style.css"></head><body>
<table class="page"><tbody><%@ include file="header.jspf" %>
<tr><td id="canvas_cell"><canvas id="plane" width="500" height="500" data-radius="${result.r}" aria-label="Результат на графике"></canvas><p class="hint">Зелёная точка попадает в область, красная не попадает.</p></td>
<td id="form_cell"><h2>Результат проверки</h2><table class="parameters"><tbody><tr><th>X</th><td>${result.x}</td></tr><tr><th>Y</th><td>${result.y}</td></tr><tr><th>R</th><td>${result.r}</td></tr><tr><th>Попадание</th><td class="${result.hit ? 'hit' : 'miss'}">${result.hit ? 'Попадает' : 'Не попадает'}</td></tr></tbody></table><p><a class="back" href="<%=request.getContextPath()%>/controller">Вернуться к форме</a></p></td></tr>
<tr><td colspan="2" id="result_cell"><h2>Результаты проверки</h2><%@ include file="history.jspf" %></td></tr>
</tbody></table><script src="<%=request.getContextPath()%>/script.js"></script></body></html>
