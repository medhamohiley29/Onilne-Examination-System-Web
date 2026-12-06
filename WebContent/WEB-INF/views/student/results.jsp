<%@ include file="/WEB-INF/views/common/top.jspf" %>
<div class="page-head">
    <div><h1>My Results</h1><p>View your examination performance and history</p></div>
    <form method="get" action="${ctx}/student/results" class="field">
        <label for="exam-filter" class="label">Show</label>
        <select id="exam-filter" name="exam" data-autosubmit>
            <option value="">All Exams</option>
            <c:forEach var="title" items="${titles}">
                <option value="<c:out value='${title}'/>" ${title == chosen ? 'selected' : ''}><c:out value="${title}"/></option>
            </c:forEach>
        </select>
        <noscript><button class="btn btn-small" type="submit">Apply</button></noscript>
    </form>
</div>

<c:if test="${not empty detail}">
    <section class="card">
        <div class="card-head">
            <h2 class="card-title"><ui:icon name="info"/> Attempt <c:out value="${detail.displayId}"/></h2>
            <a href="${ctx}/student/results">Close</a>
        </div>
        <dl class="kv">
            <div><dt>Exam</dt><dd><c:out value="${detail.examTitle}"/> (<c:out value="${empty detail.examId ? 'exam since removed' : detail.examId}"/>)</dd></div>
            <div><dt>Submitted</dt><dd><c:out value="${detail.dateTimeLabel}"/><c:if test="${detail.autoSubmitted}"> (submitted automatically)</c:if></dd></div>
            <div><dt>Score</dt><dd>${detail.score} / ${detail.totalMarks}</dd></div>
            <div><dt>Percentage</dt><dd><c:out value="${detail.percentageLabel}"/></dd></div>
            <div><dt>Result</dt><dd><span class="tag ${detail.passed ? 'tag-ok' : 'tag-bad'}"><c:out value="${detail.result}"/></span> <span class="hint">Pass mark is 40%.</span></dd></div>
        </dl>
    </section>
</c:if>

<section class="grid-3">
    <div class="stat accent-blue"><span class="stat-chip"><ui:icon name="chart"/></span>
        <div><span class="stat-label">Total Exams</span><span class="stat-value">${totalCount}</span></div></div>
    <div class="stat accent-green"><span class="stat-chip"><ui:icon name="check"/></span>
        <div><span class="stat-label">Passed</span><span class="stat-value">${passedCount}</span></div></div>
    <div class="stat accent-red"><span class="stat-chip"><ui:icon name="x"/></span>
        <div><span class="stat-label">Failed</span><span class="stat-value">${failedCount}</span></div></div>
</section>

<section class="card">
    <div class="card-head"><h2 class="card-title"><ui:icon name="doc"/> Exam Results</h2></div>
    <c:choose>
        <c:when test="${empty attempts}"><div class="empty">You haven't submitted any exams yet. Your results will appear here.</div></c:when>
        <c:otherwise>
            <div class="table-wrap">
                <table>
                    <thead><tr><th>#</th><th>Attempt ID</th><th>Exam ID</th><th>Exam Title</th><th>Score</th><th>Total</th><th>Percentage</th><th>Grade</th><th>Attempt Date</th><th>Action</th></tr></thead>
                    <tbody>
                        <c:forEach var="a" items="${attempts}" varStatus="s">
                            <tr>
                                <td>${s.count}</td>
                                <td><c:out value="${a.displayId}"/></td>
                                <td><c:out value="${empty a.examId ? '-' : a.examId}"/></td>
                                <td class="wrap"><c:out value="${a.examTitle}"/></td>
                                <td>${a.score}</td>
                                <td>${a.totalMarks}</td>
                                <td><c:out value="${a.percentageLabel}"/></td>
                                <td><span class="tag ${a.passed ? 'tag-ok' : 'tag-bad'}"><c:out value="${a.result}"/></span></td>
                                <td><c:out value="${a.dateLabel}"/></td>
                                <td><a class="btn btn-secondary btn-small" href="${ctx}/student/results?id=${a.attemptId}">View Details</a></td>
                            </tr>
                        </c:forEach>
                    </tbody>
                </table>
            </div>
        </c:otherwise>
    </c:choose>
</section>
<%@ include file="/WEB-INF/views/common/bottom.jspf" %>
