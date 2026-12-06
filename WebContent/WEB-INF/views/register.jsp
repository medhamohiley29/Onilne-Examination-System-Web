<!doctype html>
<html lang="en">
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Register - Online Examination System</title>
    <link rel="stylesheet" href="${ctx}/assets/css/app.css">
</head>
<body class="auth-page">
<div class="auth-title">Online Examination</div>
<div class="auth-photo">
    <form class="glass wide" method="post" action="${ctx}/register">
        <h1>New Student Registration</h1>
        <input type="hidden" name="_csrf" value="${csrf}">
        <c:if test="${not empty error}"><div class="flash flash-err" role="alert"><c:out value="${error}"/></div></c:if>
        <div class="form-grid">
            <div class="field span-2"><label for="fullName">Full Name</label>
                <input id="fullName" name="fullName" required maxlength="100" value="<c:out value='${param.fullName}'/>"></div>
            <div class="field"><label for="rollNo">Roll No</label>
                <input id="rollNo" name="rollNo" required maxlength="30" value="<c:out value='${param.rollNo}'/>"></div>
            <div class="field"><label for="username">Username</label>
                <input id="username" name="username" required minlength="3" maxlength="50" autocomplete="username" value="<c:out value='${param.username}'/>"></div>
            <div class="field"><label for="email">Email</label>
                <input id="email" type="email" name="email" required maxlength="120" value="<c:out value='${param.email}'/>"></div>
            <div class="field"><label for="classId">Class</label>
                <select id="classId" name="classId" ${empty classes ? '' : 'required'}>
                    <option value="">Select your class</option>
                    <c:forEach var="c" items="${classes}">
                        <option value="${c.classId}" ${param.classId == c.classId ? 'selected' : ''}><c:out value="${c.label}"/></option>
                    </c:forEach>
                </select></div>
            <div class="field"><label for="password">Password</label>
                <input id="password" type="password" name="password" required minlength="6" autocomplete="new-password"></div>
            <div class="field"><label for="confirm">Confirm Password</label>
                <input id="confirm" type="password" name="confirm" required minlength="6" autocomplete="new-password"></div>
        </div>
        <button class="btn btn-signin serif-btn" type="submit">Register</button>
        <a class="auth-link" href="${ctx}/login">Back to Login</a>
    </form>
</div>
</body>
</html>
