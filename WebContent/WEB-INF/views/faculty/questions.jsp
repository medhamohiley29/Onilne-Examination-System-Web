<%@ include file="/WEB-INF/views/common/top.jspf" %>
<div class="page-head">
    <div><h1>Question Bank</h1><p>Add multiple-choice questions to your exams.</p></div>
    <c:if test="${not empty exams}">
        <form method="get" action="${ctx}/faculty/questions" class="field">
            <label for="exam" class="label">Target Exam</label>
            <select id="exam" name="exam" data-autosubmit>
                <c:forEach var="e" items="${exams}">
                    <option value="<c:out value='${e.examId}'/>" ${e.examId == selected.examId ? 'selected' : ''}><c:out value="${e.examId}"/> - <c:out value="${e.title}"/></option>
                </c:forEach>
            </select>
            <noscript><button class="btn btn-small" type="submit">Open</button></noscript>
        </form>
    </c:if>
</div>

<c:choose>
<c:when test="${empty selected}">
    <div class="empty">Create an exam first, then add its questions here. <a href="${ctx}/faculty/exams">Go to Exam Management</a></div>
</c:when>
<c:otherwise>
    <section class="card">
        <div class="card-head">
            <h2 class="card-title"><ui:icon name="image"/> Upload Questions from Excel</h2>
            <a class="link-arrow" href="${ctx}/assets/templates/question_template.xlsx" download>Download template <ui:icon name="arrowRight"/></a>
        </div>
        <div class="import-layout">
            <div class="sheet-guide" aria-label="Expected columns">
                <span class="col-a">A<br><small>Question</small></span><span>B<br><small>Option A</small></span><span>C<br><small>Option B</small></span>
                <span>D<br><small>Option C</small></span><span>E<br><small>Option D</small></span><span class="col-f">F<br><small>Correct</small></span><span class="col-g">G<br><small>Marks</small></span>
            </div>
            <ul class="rules">
                <li>One question per row. A heading row at the top is fine; it's skipped.</li>
                <li>Column F: the letter <strong>A-D</strong>, the number 1-4, or the exact text of the right option.</li>
                <li>Column G is optional (1 mark if empty). Save as <strong>.xlsx</strong> (or .csv), up to 5 MB.</li>
                <li>Every row is checked first. If any row has a problem, nothing is added and you're told which rows to fix.</li>
            </ul>
            <form class="import-form" method="post" action="${ctx}/faculty/questions/import" enctype="multipart/form-data">
                <input type="hidden" name="_csrf" value="${csrf}">
                <input type="hidden" name="examId" value="<c:out value='${selected.examId}'/>">
                <input type="file" name="file" required accept=".xlsx,.csv,application/vnd.openxmlformats-officedocument.spreadsheetml.sheet,text/csv" aria-label="Excel file">
                <button class="btn" type="submit"><ui:icon name="save"/> Import to <c:out value="${selected.examId}"/></button>
            </form>
        </div>
    </section>

    <section class="card">
        <div class="card-head"><h2 class="card-title"><ui:icon name="help"/> Add One Question</h2></div>
        <form class="form" method="post" action="${ctx}/faculty/questions">
            <input type="hidden" name="_csrf" value="${csrf}">
            <input type="hidden" name="examId" value="<c:out value='${selected.examId}'/>">
            <div class="field"><label for="question">Question</label>
                <textarea id="question" name="question" required maxlength="5000"></textarea></div>
            <div class="form-grid">
                <div class="field"><label for="optionA">Option A</label><input id="optionA" name="optionA" required maxlength="500"></div>
                <div class="field"><label for="optionB">Option B</label><input id="optionB" name="optionB" required maxlength="500"></div>
                <div class="field"><label for="optionC">Option C</label><input id="optionC" name="optionC" required maxlength="500"></div>
                <div class="field"><label for="optionD">Option D</label><input id="optionD" name="optionD" required maxlength="500"></div>
                <div class="field"><label for="correct">Correct Option</label>
                    <select id="correct" name="correct"><option value="A">Option A</option><option value="B">Option B</option><option value="C">Option C</option><option value="D">Option D</option></select></div>
                <div class="field"><label for="marks">Marks</label><input id="marks" type="number" name="marks" required min="1" max="${maxMarks}" value="1"></div>
            </div>
            <div><button class="btn" type="submit">Add Question</button></div>
        </form>
    </section>

    <section class="card">
        <div class="card-head">
            <h2 class="card-title"><ui:icon name="doc"/> Configured Questions</h2>
            <span class="hint">Marks so far: ${questionMarks} of the ${selected.totalMarks} announced. Scores are calculated from the marks of the questions asked.</span>
        </div>
        <c:choose>
            <c:when test="${empty selected.questions}"><div class="empty">This exam has no questions yet, so students can't start it.</div></c:when>
            <c:otherwise>
                <div class="table-wrap">
                    <table>
                        <thead><tr><th>#</th><th>Question</th><th>A</th><th>B</th><th>C</th><th>D</th><th>Correct</th><th>Marks</th></tr></thead>
                        <tbody>
                            <c:forEach var="q" items="${selected.questions}" varStatus="s">
                                <tr>
                                    <td>${s.count}</td>
                                    <td class="wrap"><c:out value="${q.questionText}"/></td>
                                    <td class="wrap"><c:out value="${q.optionA}"/></td>
                                    <td class="wrap"><c:out value="${q.optionB}"/></td>
                                    <td class="wrap"><c:out value="${q.optionC}"/></td>
                                    <td class="wrap"><c:out value="${q.optionD}"/></td>
                                    <td><c:out value="${q.correctOption}"/></td>
                                    <td>${q.marks}</td>
                                </tr>
                            </c:forEach>
                        </tbody>
                    </table>
                </div>
            </c:otherwise>
        </c:choose>
    </section>
</c:otherwise>
</c:choose>
<%@ include file="/WEB-INF/views/common/bottom.jspf" %>
