<%@ include file="/WEB-INF/views/common/top.jspf" %>
<div class="page-head">
    <div><h1>Students</h1><p>Every registered student and their class.</p></div>
    <form method="get" action="${ctx}/admin/students" class="search">
        <input type="search" name="q" value="<c:out value='${param.q}'/>" placeholder="Search name, roll no or class" aria-label="Search students">
        <button class="btn btn-small" type="submit">Search</button>
    </form>
</div>
<c:if test="${not empty error}"><div class="flash flash-err" role="alert"><c:out value="${error}"/></div></c:if>

<section class="card">
    <div class="card-head"><h2 class="card-title"><ui:icon name="user"/> ${fn:length(students)} Student${fn:length(students) == 1 ? '' : 's'}</h2></div>
    <c:choose>
        <c:when test="${empty students}"><div class="empty">No students found.</div></c:when>
        <c:otherwise>
            <div class="table-wrap">
                <table>
                    <thead><tr><th>Roll No</th><th>Name</th><th>Username</th><th>Email</th><th>Class</th></tr></thead>
                    <tbody>
                        <c:forEach var="s" items="${students}">
                            <tr>
                                <td><c:out value="${s.rollNo}"/></td>
                                <td class="wrap"><c:out value="${s.fullName}"/></td>
                                <td><c:out value="${s.username}"/></td>
                                <td class="wrap"><c:out value="${s.email}"/></td>
                                <td>
                                    <form class="inline-form" method="post" action="${ctx}/admin/students">
                                        <input type="hidden" name="_csrf" value="${csrf}">
                                        <input type="hidden" name="studentId" value="${s.userId}">
                                        <input type="hidden" name="q" value="<c:out value='${param.q}'/>">
                                        <select name="classId" aria-label="Class for <c:out value='${s.fullName}'/>">
                                            <option value="0" ${s.classId == 0 ? 'selected' : ''}>No class</option>
                                            <c:forEach var="c" items="${classes}"><option value="${c.classId}" ${c.classId == s.classId ? 'selected' : ''}><c:out value="${c.label}"/></option></c:forEach>
                                        </select>
                                        <button class="btn btn-secondary btn-small" type="submit">Save</button>
                                    </form>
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
