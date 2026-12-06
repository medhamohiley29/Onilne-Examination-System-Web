<%@ include file="/WEB-INF/views/common/top.jspf" %>
<div class="page-head">
    <div><h1>Reports</h1><p>
        <c:choose><c:when test="${me.role == 'ADMIN'}">Results across every exam and class.</c:when>
        <c:otherwise>Results for your exams and the classes you teach.</c:otherwise></c:choose></p></div>
    <form method="get" action="${ctx}/reports" class="field">
        <label for="exam-pick" class="label">Exam</label>
        <select id="exam-pick" name="exam" data-autosubmit>
            <option value="">Choose an exam&hellip;</option>
            <c:forEach var="e" items="${exams}">
                <option value="<c:out value='${e.examId}'/>" ${e.examId == selected.examId ? 'selected' : ''}><c:out value="${e.examId}"/> - <c:out value="${e.title}"/></option>
            </c:forEach>
        </select>
        <noscript><button class="btn btn-small" type="submit">Open</button></noscript>
    </form>
</div>
<c:if test="${not empty error}"><div class="flash flash-err" role="alert"><c:out value="${error}"/></div></c:if>

<section class="grid-4">
    <div class="stat accent-blue"><span class="stat-chip"><ui:icon name="doc"/></span>
        <div><span class="stat-label">Exams</span><span class="stat-value">${fn:length(exams)}</span></div></div>
    <div class="stat accent-purple"><span class="stat-chip"><ui:icon name="users"/></span>
        <div><span class="stat-label">Attempts</span><span class="stat-value">${overall.attempts}</span></div></div>
    <div class="stat accent-green"><span class="stat-chip"><ui:icon name="chart"/></span>
        <div><span class="stat-label">Average Score</span><span class="stat-value"><c:out value="${overall.averageLabel}"/></span></div></div>
    <div class="stat accent-amber"><span class="stat-chip"><ui:icon name="check"/></span>
        <div><span class="stat-label">Pass Rate</span><span class="stat-value"><c:out value="${overall.passRateLabel}"/></span></div></div>
</section>

<c:if test="${not empty selected}">
    <section class="split">
        <div class="card">
            <div class="card-head">
                <h2 class="card-title"><ui:icon name="chart"/> <c:out value="${selected.examId}"/> &mdash; <c:out value="${selected.title}"/></h2>
                <a class="btn btn-secondary btn-small" href="${ctx}/reports/export?exam=<c:out value='${selected.examId}'/>"><ui:icon name="save"/> Download CSV</a>
            </div>
            <dl class="kv kv-4">
                <div><dt>Attempts</dt><dd>${selected.attempts} (${selected.students} student${selected.students == 1 ? '' : 's'})</dd></div>
                <div><dt>Average</dt><dd><c:out value="${selected.averageLabel}"/></dd></div>
                <div><dt>Highest / Lowest</dt><dd><c:out value="${selected.highestLabel}"/> / <c:out value="${selected.lowestLabel}"/></dd></div>
                <div><dt>Passed / Failed</dt><dd>${selected.passed} / ${selected.failed} (<c:out value="${selected.passRateLabel}"/>)</dd></div>
            </dl>
        </div>
        <div class="card">
            <div class="card-head"><h2 class="card-title"><ui:icon name="chart"/> Score Distribution</h2></div>
            <div class="bars">
                <c:forEach var="count" items="${selected.bands}" varStatus="b">
                    <div class="bar-row">
                        <span class="bar-label"><c:out value="${bandLabels[b.index]}"/></span>
                        <svg class="bar band-${b.index}" viewBox="0 0 100 10" preserveAspectRatio="none" aria-hidden="true">
                            <rect x="0" y="0" height="10" rx="1.500" width="${count * 100 / selected.bandMax}"/>
                        </svg>
                        <span class="bar-count">${count}</span>
                    </div>
                </c:forEach>
            </div>
        </div>
    </section>

    <section class="card">
        <div class="card-head"><h2 class="card-title"><ui:icon name="users"/> Student Attempts</h2></div>
        <c:choose>
            <c:when test="${empty attempts}"><div class="empty">Nobody has taken this exam yet.</div></c:when>
            <c:otherwise>
                <div class="table-wrap">
                    <table>
                        <thead><tr><th>#</th><th>Student</th><th>Roll No</th><th>Class</th><th>Score</th><th>Percentage</th><th>Result</th><th>Submitted</th></tr></thead>
                        <tbody>
                            <c:forEach var="a" items="${attempts}" varStatus="i">
                                <tr>
                                    <td>${i.count}</td>
                                    <td class="wrap"><c:out value="${a.studentName}"/></td>
                                    <td><c:out value="${a.rollNo}"/></td>
                                    <td><c:out value="${empty a.className ? '-' : a.className}"/></td>
                                    <td>${a.score} / ${a.totalMarks}</td>
                                    <td><c:out value="${a.percentageLabel}"/></td>
                                    <td><span class="tag ${a.passed ? 'tag-ok' : 'tag-bad'}"><c:out value="${a.result}"/></span></td>
                                    <td><c:out value="${a.dateTimeLabel}"/><c:if test="${a.autoSubmitted}"><br><span class="hint">time ran out</span></c:if></td>
                                </tr>
                            </c:forEach>
                        </tbody>
                    </table>
                </div>
            </c:otherwise>
        </c:choose>
    </section>
</c:if>

<section class="card">
    <div class="card-head"><h2 class="card-title"><ui:icon name="doc"/> Exam Performance</h2></div>
    <c:choose>
        <c:when test="${empty exams}"><div class="empty">No exams yet.</div></c:when>
        <c:otherwise>
            <div class="table-wrap">
                <table>
                    <thead><tr><th>Exam ID</th><th>Title</th><th>Subject</th><th>Attempts</th><th>Average</th><th>Highest</th><th>Lowest</th><th>Pass Rate</th><th>Action</th></tr></thead>
                    <tbody>
                        <c:forEach var="e" items="${exams}">
                            <tr>
                                <td><c:out value="${e.examId}"/></td>
                                <td class="wrap"><c:out value="${e.title}"/></td>
                                <td><c:out value="${e.subject}"/></td>
                                <td>${e.attempts}</td>
                                <td><c:out value="${e.averageLabel}"/></td>
                                <td><c:out value="${e.highestLabel}"/></td>
                                <td><c:out value="${e.lowestLabel}"/></td>
                                <td><c:out value="${e.passRateLabel}"/></td>
                                <td><a class="btn btn-secondary btn-small" href="${ctx}/reports?exam=<c:out value='${e.examId}'/>">View</a></td>
                            </tr>
                        </c:forEach>
                    </tbody>
                </table>
            </div>
        </c:otherwise>
    </c:choose>
</section>

<section class="card">
    <div class="card-head"><h2 class="card-title"><ui:icon name="users"/> Class Performance</h2>
        <c:if test="${me.role == 'FACULTY'}"><span class="hint">Only attempts at your exams are counted.</span></c:if></div>
    <c:choose>
        <c:when test="${empty classReports}"><div class="empty">No classes to show.</div></c:when>
        <c:otherwise>
            <div class="table-wrap">
                <table>
                    <thead><tr><th>Class</th><th>Department</th><th>Semester</th><th>Students</th><th>Attempts</th><th>Average</th><th>Pass Rate</th></tr></thead>
                    <tbody>
                        <c:forEach var="cr" items="${classReports}">
                            <tr><td><span class="class-badge"><c:out value="${cr.className}"/></span></td><td class="wrap"><c:out value="${cr.department}"/></td>
                                <td><c:out value="${cr.semester}"/></td><td>${cr.students}</td><td>${cr.attempts}</td>
                                <td><c:out value="${cr.averageLabel}"/></td><td><c:out value="${cr.passRateLabel}"/></td></tr>
                        </c:forEach>
                    </tbody>
                </table>
            </div>
        </c:otherwise>
    </c:choose>
</section>
<%@ include file="/WEB-INF/views/common/bottom.jspf" %>
