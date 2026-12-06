<%@ include file="/WEB-INF/views/common/top.jspf" %>
<section class="banner">
    <h1>Welcome back, <c:out value="${me.fullName}"/>!</h1>
    <p>Review active examination schedules, start scheduled tests, or check previous grades.</p>
    <%@ include file="/WEB-INF/views/common/banner.jspf" %>
</section>

<section class="grid-3">
    <div class="stat accent-blue"><span class="stat-chip"><ui:icon name="doc"/></span>
        <div><span class="stat-label">Active Exams</span><span class="stat-value">${availableCount}</span></div></div>
    <div class="stat accent-green"><span class="stat-chip"><ui:icon name="check"/></span>
        <div><span class="stat-label">Completed</span><span class="stat-value">${completedCount}</span></div></div>
    <div class="stat accent-purple"><span class="stat-chip"><ui:icon name="chart"/></span>
        <div><span class="stat-label">Avg. Score</span>
            <span class="stat-value"><c:choose><c:when test="${empty average}">&mdash;</c:when><c:otherwise><c:out value="${average}"/></c:otherwise></c:choose></span></div></div>
</section>

<section class="card">
    <div class="card-head">
        <h2 class="card-title"><ui:icon name="calendar"/> Upcoming Exams</h2>
        <a class="link-arrow" href="${ctx}/student/exams">View All <ui:icon name="arrowRight"/></a>
    </div>
    <div class="rows">
        <c:forEach var="exam" items="${upcoming}">
            <div class="row">
                <span class="row-chip"><ui:icon name="doc"/></span>
                <div class="row-text">
                    <strong><c:out value="${exam.title}"/></strong>
                    <span><c:out value="${exam.subject}"/> &middot; ${exam.durationMinutes} min &middot; ${fn:length(exam.questions)} question${fn:length(exam.questions) == 1 ? '' : 's'}</span>
                </div>
                <a class="btn" href="${ctx}/student/exam?start=<c:out value='${exam.examId}'/>">View Exam</a>
            </div>
        </c:forEach>
        <c:if test="${empty upcoming}"><div class="empty">No exams are available right now. Please check back later.</div></c:if>
    </div>
</section>

<section class="card">
    <div class="card-head"><h2 class="card-title"><ui:icon name="bolt"/> Quick Actions</h2></div>
    <div class="grid-3">
        <a class="tile accent-blue" href="${ctx}/student/exams"><span class="tile-chip"><ui:icon name="doc"/></span>
            <span class="tile-text"><strong>Attempt Exam</strong><span>Start your scheduled tests</span></span><ui:icon name="chevronRight"/></a>
        <a class="tile accent-green" href="${ctx}/student/results"><span class="tile-chip"><ui:icon name="chart"/></span>
            <span class="tile-text"><strong>My Results</strong><span>View your performance</span></span><ui:icon name="chevronRight"/></a>
        <a class="tile accent-purple" href="${ctx}/profile"><span class="tile-chip"><ui:icon name="user"/></span>
            <span class="tile-text"><strong>My Profile</strong><span>Update your information</span></span><ui:icon name="chevronRight"/></a>
    </div>
</section>
<%@ include file="/WEB-INF/views/common/bottom.jspf" %>
