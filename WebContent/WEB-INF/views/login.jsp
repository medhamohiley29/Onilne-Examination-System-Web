<!doctype html>
<html lang="en">
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Login - Online Examination System</title>
    <link rel="stylesheet" href="${ctx}/assets/css/app.css">
</head>
<body class="auth-page">
<div class="auth-title">Online Examination</div>
<div class="auth-photo">
    <form class="glass" method="post" action="${ctx}/login">
        <h1>Login</h1>
        <input type="hidden" name="_csrf" value="${csrf}">
        <c:if test="${applicationScope.demoMode}">
            <div class="flash flash-warn">Demo mode: the database is unavailable, so nothing will be saved.</div>
        </c:if>
        <c:if test="${not empty flashSuccess}"><div class="flash flash-ok" role="status"><c:out value="${flashSuccess}"/></div></c:if>
        <c:if test="${not empty error}"><div class="flash flash-err" role="alert"><c:out value="${error}"/></div></c:if>
        <c:if test="${not empty param.forgot}">
            <div class="flash flash-warn">Please ask the administrator to reset your password.</div>
        </c:if>

        <label class="input">
            <ui:icon name="users"/>
            <select name="role" required aria-label="Select role">
                <option value="" ${empty role ? 'selected' : ''}>Select Role</option>
                <option value="STUDENT" ${role == 'STUDENT' ? 'selected' : ''}>Student</option>
                <option value="FACULTY" ${role == 'FACULTY' ? 'selected' : ''}>Faculty</option>
                <option value="ADMIN" ${role == 'ADMIN' ? 'selected' : ''}>Admin</option>
            </select>
        </label>
        <label class="input">
            <ui:icon name="user"/>
            <input type="text" name="username" placeholder="Username" aria-label="Username" required maxlength="50"
                   autocomplete="username" value="<c:out value='${username}'/>">
        </label>
        <label class="input">
            <ui:icon name="lock"/>
            <input type="password" name="password" placeholder="Password" aria-label="Password" required
                   autocomplete="current-password">
        </label>
        <label class="check"><input type="checkbox" name="remember" ${remember ? 'checked' : ''}> Remember me</label>

        <button class="btn btn-signin serif-btn" type="submit">Sign-In</button>
        <a class="btn btn-outline serif-btn" href="${ctx}/login?forgot=1">Forgot Password?</a>
        <a class="auth-link" href="${ctx}/register">New student? Register here</a>
    </form>
</div>
</body>
</html>
