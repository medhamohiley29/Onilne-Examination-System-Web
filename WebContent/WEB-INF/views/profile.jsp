<%@ include file="/WEB-INF/views/common/top.jspf" %>
<div class="page-head">
    <div><h1>My Profile</h1><p>Your account details</p></div>
    <a class="btn" href="${ctx}/settings"><ui:icon name="gear"/> Edit Profile</a>
</div>
<section class="card profile-card">
    <img class="avatar-large" src="${ctx}/photo" alt="Your profile picture">
    <dl class="kv">
        <div><dt>Full Name</dt><dd><c:out value="${me.fullName}"/></dd></div>
        <div><dt>Username</dt><dd><c:out value="${me.username}"/></dd></div>
        <div><dt>Email</dt><dd><c:out value="${me.email}"/></dd></div>
        <div><dt>Role</dt><dd><c:out value="${me.role}"/></dd></div>
        <c:if test="${me.role == 'STUDENT'}">
            <div><dt>Roll Number</dt><dd><c:out value="${me.rollNo}"/></dd></div>
            <div><dt>Class</dt><dd><c:out value="${empty className ? 'Not assigned yet' : className}"/></dd></div>
            <div><dt>Phone</dt><dd><c:out value="${empty me.phone ? '-' : me.phone}"/></dd></div>
            <div><dt>Department</dt><dd><c:out value="${empty me.department ? '-' : me.department}"/></dd></div>
            <div><dt>Semester</dt><dd><c:out value="${empty me.semester ? '-' : me.semester}"/></dd></div>
        </c:if>
        <c:if test="${me.role == 'FACULTY'}">
            <div><dt>Department</dt><dd><c:out value="${me.department}"/></dd></div>
            <div><dt>Courses</dt><dd>${courseCount} &middot; <a href="${ctx}/faculty/courses">View</a></dd></div>
        </c:if>
    </dl>
</section>
<%@ include file="/WEB-INF/views/common/bottom.jspf" %>
