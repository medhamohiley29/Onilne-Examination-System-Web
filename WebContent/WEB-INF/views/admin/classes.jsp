<%@ include file="/WEB-INF/views/common/top.jspf" %>
<div class="page-head"><div><h1>Classes &amp; Courses</h1><p>Create classes, then choose which faculty member teaches each subject to each class.</p></div></div>

<section class="split split-even">
    <div class="card">
        <div class="card-head"><h2 class="card-title"><ui:icon name="grid"/> New Class</h2></div>
        <form class="form" method="post" action="${ctx}/admin/classes">
            <input type="hidden" name="_csrf" value="${csrf}">
            <input type="hidden" name="action" value="createClass">
            <div class="form-grid">
                <div class="field"><label for="name">Class Name</label><input id="name" name="name" required maxlength="40" placeholder="e.g. CSE-C"></div>
                <div class="field"><label for="semester">Semester</label><input id="semester" name="semester" required maxlength="10" placeholder="e.g. 5"></div>
                <div class="field span-2"><label for="department">Department</label><input id="department" name="department" required maxlength="80" placeholder="e.g. Computer Science &amp; Engineering"></div>
            </div>
            <div><button class="btn" type="submit">Create Class</button></div>
        </form>
    </div>
    <div class="card">
        <div class="card-head"><h2 class="card-title"><ui:icon name="book"/> Assign a Course</h2></div>
        <c:choose>
            <c:when test="${empty classes or empty facultyList}"><div class="empty">Create at least one class and one faculty account first.</div></c:when>
            <c:otherwise>
                <form class="form" method="post" action="${ctx}/admin/classes">
                    <input type="hidden" name="_csrf" value="${csrf}">
                    <input type="hidden" name="action" value="assign">
                    <div class="field"><label for="facultyId">Faculty</label>
                        <select id="facultyId" name="facultyId" required>
                            <c:forEach var="f" items="${facultyList}"><option value="${f.userId}"><c:out value="${f.fullName}"/> (<c:out value="${f.department}"/>)</option></c:forEach>
                        </select></div>
                    <div class="form-grid">
                        <div class="field"><label for="subject">Subject</label>
                            <select id="subject" name="subject" required><c:forEach var="s" items="${subjects}"><option><c:out value="${s}"/></option></c:forEach></select></div>
                        <div class="field"><label for="classId">Class</label>
                            <select id="classId" name="classId" required><c:forEach var="c" items="${classes}"><option value="${c.classId}"><c:out value="${c.label}"/></option></c:forEach></select></div>
                    </div>
                    <div><button class="btn" type="submit">Assign Course</button></div>
                </form>
            </c:otherwise>
        </c:choose>
    </div>
</section>

<section class="card">
    <div class="card-head"><h2 class="card-title"><ui:icon name="grid"/> Classes</h2></div>
    <c:choose>
        <c:when test="${empty classes}"><div class="empty">No classes yet.</div></c:when>
        <c:otherwise>
            <div class="table-wrap">
                <table>
                    <thead><tr><th>Class</th><th>Department</th><th>Semester</th><th>Students</th><th>Action</th></tr></thead>
                    <tbody>
                        <c:forEach var="c" items="${classes}">
                            <tr>
                                <td><span class="class-badge"><c:out value="${c.name}"/></span></td>
                                <td class="wrap"><c:out value="${c.department}"/></td>
                                <td><c:out value="${c.semester}"/></td>
                                <td>${c.studentCount}</td>
                                <td><form method="post" action="${ctx}/admin/classes">
                                    <input type="hidden" name="_csrf" value="${csrf}"><input type="hidden" name="action" value="deleteClass">
                                    <input type="hidden" name="classId" value="${c.classId}">
                                    <button class="btn btn-danger btn-small" type="submit" data-confirm="Delete this class and its courses? Its students will be left without a class.">Delete</button>
                                </form></td>
                            </tr>
                        </c:forEach>
                    </tbody>
                </table>
            </div>
        </c:otherwise>
    </c:choose>
</section>

<section class="card">
    <div class="card-head"><h2 class="card-title"><ui:icon name="book"/> Courses</h2></div>
    <c:choose>
        <c:when test="${empty assignments}"><div class="empty">No courses assigned yet.</div></c:when>
        <c:otherwise>
            <div class="table-wrap">
                <table>
                    <thead><tr><th>Class</th><th>Subject</th><th>Faculty</th><th>Students</th><th>Action</th></tr></thead>
                    <tbody>
                        <c:forEach var="a" items="${assignments}">
                            <tr>
                                <td><span class="class-badge"><c:out value="${a.className}"/></span></td>
                                <td><c:out value="${a.subject}"/></td>
                                <td class="wrap"><c:out value="${a.facultyName}"/></td>
                                <td>${a.studentCount}</td>
                                <td><form method="post" action="${ctx}/admin/classes">
                                    <input type="hidden" name="_csrf" value="${csrf}"><input type="hidden" name="action" value="unassign">
                                    <input type="hidden" name="assignmentId" value="${a.assignmentId}">
                                    <button class="btn btn-secondary btn-small" type="submit" data-confirm="Remove this course from the faculty member?">Remove</button>
                                </form></td>
                            </tr>
                        </c:forEach>
                    </tbody>
                </table>
            </div>
        </c:otherwise>
    </c:choose>
</section>
<%@ include file="/WEB-INF/views/common/bottom.jspf" %>
