<%@ include file="/WEB-INF/views/common/top.jspf" %>
<div class="page-head"><div><h1>Settings</h1><p>Manage your account preferences</p></div></div>

<nav class="tabs" aria-label="Settings sections">
    <a class="${tab == 'profile' ? 'active' : ''}" href="${ctx}/settings?tab=profile"><ui:icon name="user"/> Profile Settings</a>
    <a class="${tab == 'security' ? 'active' : ''}" href="${ctx}/settings?tab=security"><ui:icon name="lock"/> Security</a>
    <a class="${tab == 'notifications' ? 'active' : ''}" href="${ctx}/settings?tab=notifications"><ui:icon name="bell"/> Notifications</a>
    <a class="${tab == 'appearance' ? 'active' : ''}" href="${ctx}/settings?tab=appearance"><ui:icon name="palette"/> Appearance</a>
</nav>

<c:choose>
<c:when test="${tab == 'profile'}">
    <section class="split">
        <div class="card">
            <div class="card-head"><h2 class="card-title"><ui:icon name="user"/> Personal Information</h2></div>
            <form class="form" method="post" action="${ctx}/settings">
                <input type="hidden" name="_csrf" value="${csrf}">
                <input type="hidden" name="action" value="profile">
                <div class="field"><label for="fullName">Full Name</label>
                    <input id="fullName" name="fullName" required maxlength="100" value="<c:out value='${me.fullName}'/>"></div>
                <c:if test="${me.role == 'STUDENT'}">
                    <div class="field"><label for="rollNo">Roll Number</label>
                        <input id="rollNo" name="rollNo" required maxlength="30" value="<c:out value='${me.rollNo}'/>"></div>
                </c:if>
                <div class="field"><label for="email">Email Address</label>
                    <input id="email" type="email" name="email" required maxlength="120" value="<c:out value='${me.email}'/>"></div>
                <c:if test="${me.role == 'STUDENT'}">
                    <div class="field"><label for="phone">Phone Number</label>
                        <input id="phone" name="phone" type="tel" maxlength="16" value="<c:out value='${me.phone}'/>"></div>
                    <div class="field"><label for="department">Department</label>
                        <input id="department" name="department" maxlength="80" value="<c:out value='${me.department}'/>"></div>
                    <div class="field"><label for="semester">Semester</label>
                        <input id="semester" name="semester" maxlength="10" value="<c:out value='${me.semester}'/>"></div>
                </c:if>
                <c:if test="${me.role == 'FACULTY'}">
                    <div class="field"><label for="department">Department</label>
                        <input id="department" name="department" required maxlength="60" value="<c:out value='${me.department}'/>"></div>
                </c:if>
                <div class="btn-row">
                    <button class="btn" type="submit"><ui:icon name="save"/> Update Profile</button>
                    <a class="btn btn-secondary" href="${ctx}/settings?tab=profile">Reset</a>
                </div>
            </form>
        </div>
        <div class="stack">
            <div class="card center">
                <div class="card-head"><h2 class="card-title"><ui:icon name="user"/> Profile Picture</h2></div>
                <img class="avatar-large" src="${ctx}/photo" alt="Your profile picture">
                <form method="post" action="${ctx}/settings" enctype="multipart/form-data">
                    <input type="hidden" name="_csrf" value="${csrf}">
                    <label class="btn file-button"><ui:icon name="image"/> Change Photo
                        <input type="file" name="photo" accept=".jpg,.jpeg,.png,image/jpeg,image/png" data-max-bytes="2097152">
                    </label>
                    <noscript><button class="btn btn-secondary" type="submit">Upload</button></noscript>
                </form>
                <p class="hint">JPG, PNG (Max 2 MB)</p>
            </div>
            <div class="card">
                <div class="card-head"><h2 class="card-title"><ui:icon name="info"/> Account Information</h2></div>
                <dl class="kv">
                    <div><dt>Account Type</dt><dd><c:out value="${me.role}"/></dd></div>
                    <c:if test="${me.role == 'STUDENT'}"><div><dt>Roll Number</dt><dd><c:out value="${me.rollNo}"/></dd></div></c:if>
                    <div><dt>Username</dt><dd><c:out value="${me.username}"/></dd></div>
                    <div><dt>Status</dt><dd><span class="tag tag-ok">Active</span></dd></div>
                </dl>
            </div>
        </div>
    </section>
</c:when>
<c:when test="${tab == 'security'}">
    <section class="split">
        <div class="card">
            <div class="card-head"><h2 class="card-title"><ui:icon name="lock"/> Change Password</h2></div>
            <form class="form" method="post" action="${ctx}/settings">
                <input type="hidden" name="_csrf" value="${csrf}">
                <input type="hidden" name="action" value="password">
                <div class="field"><label for="current">Current Password</label>
                    <input id="current" type="password" name="current" required autocomplete="current-password"></div>
                <div class="field"><label for="newPassword">New Password</label>
                    <input id="newPassword" type="password" name="newPassword" required minlength="6" autocomplete="new-password"></div>
                <div class="field"><label for="confirm">Confirm New Password</label>
                    <input id="confirm" type="password" name="confirm" required minlength="6" autocomplete="new-password"></div>
                <p class="hint">Use at least 6 characters. You will use the new password the next time you log in.</p>
                <div class="btn-row">
                    <button class="btn" type="submit"><ui:icon name="lock"/> Update Password</button>
                    <button class="btn btn-secondary" type="reset">Clear</button>
                </div>
            </form>
        </div>
    </section>
</c:when>
<c:when test="${tab == 'notifications'}">
    <div class="notice"><ui:icon name="bell"/> Notification preferences are not available yet.</div>
</c:when>
<c:otherwise>
    <div class="notice"><ui:icon name="palette"/> Theme options are not available yet.</div>
</c:otherwise>
</c:choose>
<%@ include file="/WEB-INF/views/common/bottom.jspf" %>
