<%@ include file="/WEB-INF/views/common/top.jspf" %>
<div class="page-head"><div><h1>Faculty Accounts</h1><p>Create and view faculty logins.</p></div></div>
<c:if test="${not empty error}"><div class="flash flash-err" role="alert"><c:out value="${error}"/></div></c:if>

<section class="card">
    <div class="card-head"><h2 class="card-title"><ui:icon name="users"/> Create Faculty Account</h2></div>
    <form class="form" method="post" action="${ctx}/admin/faculty">
        <input type="hidden" name="_csrf" value="${csrf}">
        <div class="form-grid">
            <div class="field"><label for="fullName">Full Name</label>
                <input id="fullName" name="fullName" required maxlength="100" value="<c:out value='${param.fullName}'/>"></div>
            <div class="field"><label for="email">Email</label>
                <input id="email" type="email" name="email" required maxlength="120" value="<c:out value='${param.email}'/>"></div>
            <div class="field"><label for="department">Department</label>
                <input id="department" name="department" required maxlength="60" value="<c:out value='${param.department}'/>"></div>
            <div class="field"><label for="username">Username</label>
                <input id="username" name="username" required minlength="3" maxlength="50" autocomplete="off" value="<c:out value='${param.username}'/>"></div>
            <div class="field"><label for="password">Temporary Password</label>
                <input id="password" type="password" name="password" required minlength="6" autocomplete="new-password"></div>
        </div>
        <div><button class="btn" type="submit">Create Account</button></div>
    </form>
</section>

<section class="card">
    <div class="card-head"><h2 class="card-title"><ui:icon name="doc"/> Existing Faculty</h2></div>
    <c:choose>
        <c:when test="${empty facultyList}"><div class="empty">No faculty accounts yet.</div></c:when>
        <c:otherwise>
            <div class="table-wrap">
                <table>
                    <thead><tr><th>Name</th><th>Username</th><th>Email</th><th>Department</th></tr></thead>
                    <tbody>
                        <c:forEach var="f" items="${facultyList}">
                            <tr>
                                <td class="wrap"><c:out value="${f.fullName}"/></td>
                                <td><c:out value="${f.username}"/></td>
                                <td class="wrap"><c:out value="${f.email}"/></td>
                                <td class="wrap"><c:out value="${f.department}"/></td>
                            </tr>
                        </c:forEach>
                    </tbody>
                </table>
            </div>
        </c:otherwise>
    </c:choose>
</section>
<%@ include file="/WEB-INF/views/common/bottom.jspf" %>
