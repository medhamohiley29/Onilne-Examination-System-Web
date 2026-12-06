<%@ include file="/WEB-INF/views/common/top.jspf" %>
<div class="page-head"><div><h1>Course Management</h1><p>The subjects you teach, in each class, with the number of students.</p></div></div>
<c:if test="${not empty error}"><div class="flash flash-err" role="alert"><c:out value="${error}"/></div></c:if>

<section class="grid-3">
    <div class="stat accent-blue"><span class="stat-chip"><ui:icon name="book"/></span>
        <div><span class="stat-label">Courses</span><span class="stat-value">${fn:length(courses)}</span></div></div>
    <div class="stat accent-green"><span class="stat-chip"><ui:icon name="grid"/></span>
        <div><span class="stat-label">Classes</span><span class="stat-value">${classCount}</span></div></div>
    <div class="stat accent-purple"><span class="stat-chip"><ui:icon name="users"/></span>
        <div><span class="stat-label">Students</span><span class="stat-value">${studentCount}</span></div></div>
</section>

<section class="card">
    <div class="card-head"><h2 class="card-title"><ui:icon name="book"/> My Courses</h2></div>
    <c:choose>
        <c:when test="${empty courses}"><div class="empty">You haven't been assigned any courses yet. The administrator assigns subjects and classes.</div></c:when>
        <c:otherwise>
            <div class="course-cards">
                <c:forEach var="c" items="${courses}">
                    <article class="course-card ${c.classId == rosterClass.classId ? 'selected' : ''}">
                        <div class="course-top">
                            <span class="class-badge"><c:out value="${c.className}"/></span>
                            <span class="hint">Semester <c:out value="${c.semester}"/></span>
                        </div>
                        <h3><c:out value="${c.subject}"/></h3>
                        <p class="hint"><c:out value="${c.department}"/></p>
                        <div class="course-count"><ui:icon name="users"/><strong>${c.studentCount}</strong> student${c.studentCount == 1 ? '' : 's'}</div>
                        <a class="btn btn-secondary btn-small" href="${ctx}/faculty/courses?class=${c.classId}">View Students</a>
                    </article>
                </c:forEach>
            </div>
        </c:otherwise>
    </c:choose>
</section>

<c:if test="${not empty rosterClass}">
    <section class="card">
        <div class="card-head">
            <h2 class="card-title"><ui:icon name="users"/> Students in <c:out value="${rosterClass.name}"/></h2>
            <a href="${ctx}/faculty/courses">Close</a>
        </div>
        <c:choose>
            <c:when test="${empty roster}"><div class="empty">No students are in this class yet.</div></c:when>
            <c:otherwise>
                <div class="table-wrap">
                    <table>
                        <thead><tr><th>#</th><th>Roll No</th><th>Name</th><th>Username</th><th>Email</th></tr></thead>
                        <tbody>
                            <c:forEach var="s" items="${roster}" varStatus="i">
                                <tr><td>${i.count}</td><td><c:out value="${s.rollNo}"/></td><td class="wrap"><c:out value="${s.fullName}"/></td>
                                    <td><c:out value="${s.username}"/></td><td class="wrap"><c:out value="${s.email}"/></td></tr>
                            </c:forEach>
                        </tbody>
                    </table>
                </div>
            </c:otherwise>
        </c:choose>
    </section>
</c:if>
<%@ include file="/WEB-INF/views/common/bottom.jspf" %>
