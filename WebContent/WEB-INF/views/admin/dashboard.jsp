<%@ include file="/WEB-INF/views/common/top.jspf" %>
<section class="banner">
    <h1>Welcome back, <c:out value="${me.fullName}"/>!</h1>
    <p>Manage classes, courses and accounts, and keep an eye on results across the institution.</p>
    <%@ include file="/WEB-INF/views/common/banner.jspf" %>
</section>

<c:if test="${unplacedCount > 0}">
    <div class="flash flash-warn flash-row">
        <span>${unplacedCount} student${unplacedCount == 1 ? ' is' : 's are'} not in a class yet, so their teachers can't see them.</span>
        <a class="btn btn-small" href="${ctx}/admin/students">Assign classes</a>
    </div>
</c:if>

<section class="grid-4">
    <div class="stat accent-blue"><span class="stat-chip"><ui:icon name="user"/></span>
        <div><span class="stat-label">Students</span><span class="stat-value">${studentCount}</span></div></div>
    <div class="stat accent-purple"><span class="stat-chip"><ui:icon name="users"/></span>
        <div><span class="stat-label">Faculty</span><span class="stat-value">${facultyCount}</span></div></div>
    <div class="stat accent-green"><span class="stat-chip"><ui:icon name="grid"/></span>
        <div><span class="stat-label">Classes</span><span class="stat-value">${classCount}</span></div></div>
    <div class="stat accent-amber"><span class="stat-chip"><ui:icon name="book"/></span>
        <div><span class="stat-label">Courses</span><span class="stat-value">${courseCount}</span></div></div>
</section>

<section class="grid-4">
    <div class="stat accent-blue"><span class="stat-chip"><ui:icon name="doc"/></span>
        <div><span class="stat-label">Exams</span><span class="stat-value">${examCount}</span></div></div>
    <div class="stat accent-purple"><span class="stat-chip"><ui:icon name="chart"/></span>
        <div><span class="stat-label">Attempts</span><span class="stat-value">${overall.attempts}</span></div></div>
    <div class="stat accent-green"><span class="stat-chip"><ui:icon name="check"/></span>
        <div><span class="stat-label">Avg. Score</span><span class="stat-value"><c:out value="${overall.averageLabel}"/></span></div></div>
    <div class="stat accent-amber"><span class="stat-chip"><ui:icon name="cap"/></span>
        <div><span class="stat-label">Pass Rate</span><span class="stat-value"><c:out value="${overall.passRateLabel}"/></span></div></div>
</section>

<section class="card">
    <div class="card-head">
        <h2 class="card-title"><ui:icon name="users"/> Class Overview</h2>
        <a class="link-arrow" href="${ctx}/admin/classes">Manage Classes <ui:icon name="arrowRight"/></a>
    </div>
    <c:choose>
        <c:when test="${empty classReports}"><div class="empty">No classes yet. Create one under Classes &amp; Courses.</div></c:when>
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

<section class="card">
    <div class="card-head"><h2 class="card-title"><ui:icon name="bolt"/> Quick Actions</h2></div>
    <div class="grid-3">
        <a class="tile accent-blue" href="${ctx}/admin/classes"><span class="tile-chip"><ui:icon name="book"/></span>
            <span class="tile-text"><strong>Classes &amp; Courses</strong><span>Create classes, assign teachers</span></span><ui:icon name="chevronRight"/></a>
        <a class="tile accent-green" href="${ctx}/admin/faculty"><span class="tile-chip"><ui:icon name="users"/></span>
            <span class="tile-text"><strong>Faculty Accounts</strong><span>Add teaching staff</span></span><ui:icon name="chevronRight"/></a>
        <a class="tile accent-purple" href="${ctx}/reports"><span class="tile-chip"><ui:icon name="chart"/></span>
            <span class="tile-text"><strong>Reports</strong><span>Results for every exam</span></span><ui:icon name="chevronRight"/></a>
    </div>
</section>
<%@ include file="/WEB-INF/views/common/bottom.jspf" %>
