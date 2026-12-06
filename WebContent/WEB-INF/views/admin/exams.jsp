<%@ include file="/WEB-INF/views/common/top.jspf" %>
<div class="page-head"><div><h1>All Exams</h1><p>Every exam in the system. Faculty create exams and write their questions; you can review and remove them.</p></div></div>
<section class="card">
    <div class="card-head"><h2 class="card-title"><ui:icon name="doc"/> ${fn:length(exams)} Exam${fn:length(exams) == 1 ? '' : 's'}</h2></div>
    <c:choose>
        <c:when test="${empty exams}"><div class="empty">No exams yet.</div></c:when>
        <c:otherwise>
            <div class="table-wrap">
                <table>
                    <thead><tr><th>Exam ID</th><th>Title</th><th>Subject</th><th>Created By</th><th>Questions</th><th>Attempts</th><th>Status</th><th>Actions</th></tr></thead>
                    <tbody>
                        <c:forEach var="e" items="${exams}">
                            <tr>
                                <td><c:out value="${e.examId}"/></td>
                                <td class="wrap"><c:out value="${e.title}"/></td>
                                <td><c:out value="${e.subject}"/></td>
                                <td class="wrap"><c:out value="${empty creators[e.createdByFacultyId] ? '-' : creators[e.createdByFacultyId]}"/></td>
                                <td>${fn:length(e.questions)}</td>
                                <td>${empty attemptCounts[e.examId] ? 0 : attemptCounts[e.examId]}</td>
                                <td><span class="tag ${e.status == 'ACTIVE' ? 'tag-ok' : 'tag-plain'}"><c:out value="${e.status}"/></span></td>
                                <td><div class="row-actions">
                                    <a class="btn btn-secondary btn-small" href="${ctx}/reports?exam=<c:out value='${e.examId}'/>">Report</a>
                                    <form method="post" action="${ctx}/admin/exams">
                                        <input type="hidden" name="_csrf" value="${csrf}">
                                        <input type="hidden" name="examId" value="<c:out value='${e.examId}'/>">
                                        <button class="btn btn-danger btn-small" type="submit" data-confirm="Delete this exam and its questions? Students' past results are kept.">Delete</button>
                                    </form>
                                </div></td>
                            </tr>
                        </c:forEach>
                    </tbody>
                </table>
            </div>
        </c:otherwise>
    </c:choose>
</section>
<%@ include file="/WEB-INF/views/common/bottom.jspf" %>
