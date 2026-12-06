<%@ include file="/WEB-INF/views/common/top.jspf" %>
<section class="banner">
    <h1>Welcome back, <c:out value="${me.fullName}"/>!</h1>
    <p>Your courses, examinations and student results in one place.</p>
    <%@ include file="/WEB-INF/views/common/banner.jspf" %>
</section>

<section class="grid-3">
    <div class="stat accent-blue"><span class="stat-chip"><ui:icon name="doc"/></span>
        <div><span class="stat-label">Active Exams</span><span class="stat-value">${activeCount}</span></div></div>
    <div class="stat accent-green"><span class="stat-chip"><ui:icon name="book"/></span>
        <div><span class="stat-label">Questions in Pool</span><span class="stat-value">${questionCount}</span></div></div>
    <div class="stat accent-purple"><span class="stat-chip"><ui:icon name="cap"/></span>
        <div><span class="stat-label">My Courses</span><span class="stat-value">${courseCount}</span></div></div>
</section>

<section class="card">
    <div class="card-head">
        <h2 class="card-title"><ui:icon name="calendar"/> Recent Exams</h2>
        <a class="link-arrow" href="${ctx}/faculty/exams">Manage All <ui:icon name="arrowRight"/></a>
    </div>
    <div class="rows">
        <c:forEach var="exam" items="${recent}">
            <div class="row">
                <span class="row-chip"><ui:icon name="doc"/></span>
                <div class="row-text">
                    <strong><c:out value="${exam.examId}"/> &mdash; <c:out value="${exam.title}"/></strong>
                    <span><c:out value="${exam.subject}"/> &middot; ${exam.durationMinutes} min &middot; ${fn:length(exam.questions)} question${fn:length(exam.questions) == 1 ? '' : 's'} &middot; ${exam.totalMarks} marks</span>
                </div>
                <div class="row-actions">
                    <span class="tag ${exam.status == 'ACTIVE' ? 'tag-ok' : 'tag-plain'}"><c:out value="${exam.status}"/></span>
                    <a class="btn" href="${ctx}/faculty/questions?exam=<c:out value='${exam.examId}'/>">Add Questions</a>
                </div>
            </div>
        </c:forEach>
        <c:if test="${empty recent}"><div class="empty">You haven't created any exams yet. Use Create Exam below to add one.</div></c:if>
    </div>
</section>

<section class="card">
    <div class="card-head"><h2 class="card-title"><ui:icon name="bolt"/> Quick Actions</h2></div>
    <div class="grid-3">
        <a class="tile accent-blue" href="${ctx}/faculty/exams"><span class="tile-chip"><ui:icon name="doc"/></span>
            <span class="tile-text"><strong>Create Exam</strong><span>Publish a new examination</span></span><ui:icon name="chevronRight"/></a>
        <a class="tile accent-green" href="${ctx}/faculty/questions"><span class="tile-chip"><ui:icon name="image"/></span>
            <span class="tile-text"><strong>Question Bank</strong><span>Type or upload from Excel</span></span><ui:icon name="chevronRight"/></a>
        <a class="tile accent-purple" href="${ctx}/reports"><span class="tile-chip"><ui:icon name="chart"/></span>
            <span class="tile-text"><strong>Reports</strong><span>See how students did</span></span><ui:icon name="chevronRight"/></a>
    </div>
</section>
<%@ include file="/WEB-INF/views/common/bottom.jspf" %>
