<%@ include file="/WEB-INF/views/common/top.jspf" %>
<div class="page-head"><div><h1>Available Examinations</h1><p>Choose an exam to see its details and begin.</p></div></div>
<c:choose>
    <c:when test="${empty exams}"><div class="empty">No examinations are currently available. Please check back later.</div></c:when>
    <c:otherwise>
        <div class="exam-cards">
            <c:forEach var="exam" items="${exams}">
                <article class="exam-card">
                    <div class="exam-card-top"><span><c:out value="${exam.subject}"/></span><span><c:out value="${exam.examId}"/></span></div>
                    <h2><c:out value="${exam.title}"/></h2>
                    <dl class="facts">
                        <div><dt>Duration</dt><dd>${exam.durationMinutes} Minutes</dd></div>
                        <div><dt>Questions</dt><dd>${fn:length(exam.questions)}</dd></div>
                    </dl>
                    <a class="btn" href="${ctx}/student/exam?start=<c:out value='${exam.examId}'/>">Start Quiz</a>
                </article>
            </c:forEach>
        </div>
    </c:otherwise>
</c:choose>
<%@ include file="/WEB-INF/views/common/bottom.jspf" %>
