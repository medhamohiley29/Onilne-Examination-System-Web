<%@ include file="/WEB-INF/views/common/top.jspf" %>
<div class="page-head"><div><h1>Exam Management</h1><p>Create examinations and manage the ones you have published.</p></div></div>

<section class="card">
    <div class="card-head"><h2 class="card-title"><ui:icon name="doc"/> Create New Examination</h2></div>
    <form class="form" method="post" action="${ctx}/faculty/exams">
        <input type="hidden" name="_csrf" value="${csrf}">
        <input type="hidden" name="action" value="create">
        <div class="form-grid">
            <div class="field span-2"><label for="title">Exam Title</label>
                <input id="title" name="title" required maxlength="150"></div>
            <div class="field span-2"><label for="subject">Subject / Course</label>
                <select id="subject" name="subject" required>
                    <c:forEach var="s" items="${subjects}"><option><c:out value="${s}"/></option></c:forEach>
                </select></div>
            <div class="field"><label for="duration">Duration (Minutes)</label>
                <input id="duration" type="number" name="duration" required min="${minDuration}" max="${maxDuration}" step="5" value="60"></div>
            <div class="field"><label for="totalMarks">Total Marks</label>
                <input id="totalMarks" type="number" name="totalMarks" required min="${minMarks}" max="${maxMarks}" value="100"></div>
        </div>
        <div><button class="btn" type="submit">Publish Exam</button></div>
    </form>
</section>

<section class="card">
    <div class="card-head"><h2 class="card-title"><ui:icon name="calendar"/> Configured Examinations</h2></div>
    <c:choose>
        <c:when test="${empty exams}"><div class="empty">No exams yet. Create your first one above.</div></c:when>
        <c:otherwise>
            <div class="table-wrap">
                <table>
                    <thead><tr><th>Exam ID</th><th>Title</th><th>Subject</th><th>Duration</th><th>Total Marks</th><th>Questions</th><th>Status</th><th>Actions</th></tr></thead>
                    <tbody>
                        <c:forEach var="exam" items="${exams}">
                            <tr>
                                <td><c:out value="${exam.examId}"/></td>
                                <td class="wrap"><c:out value="${exam.title}"/></td>
                                <td><c:out value="${exam.subject}"/></td>
                                <td>${exam.durationMinutes} min</td>
                                <td>${exam.totalMarks}</td>
                                <td>${fn:length(exam.questions)}</td>
                                <td><span class="tag ${exam.status == 'ACTIVE' ? 'tag-ok' : 'tag-plain'}"><c:out value="${exam.status}"/></span></td>
                                <td>
                                    <div class="row-actions">
                                        <a class="btn btn-secondary btn-small" href="${ctx}/faculty/questions?exam=<c:out value='${exam.examId}'/>">Questions</a>
                                        <form method="post" action="${ctx}/faculty/exams">
                                            <input type="hidden" name="_csrf" value="${csrf}">
                                            <input type="hidden" name="action" value="delete">
                                            <input type="hidden" name="examId" value="<c:out value='${exam.examId}'/>">
                                            <button class="btn btn-danger btn-small" type="submit" data-confirm="Delete this exam and its questions? This cannot be undone.">Delete</button>
                                        </form>
                                    </div>
                                </td>
                            </tr>
                        </c:forEach>
                    </tbody>
                </table>
            </div>
        </c:otherwise>
    </c:choose>
</section>
<%@ include file="/WEB-INF/views/common/bottom.jspf" %>
