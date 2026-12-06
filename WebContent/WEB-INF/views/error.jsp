<c:set var="status" value="${requestScope['jakarta.servlet.error.status_code']}"/>
<!doctype html>
<html lang="en">
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Error - Online Examination System</title>
    <link rel="stylesheet" href="${ctx}/assets/css/app.css">
</head>
<body>
<div class="error-page">
    <div>
        <h1><c:out value="${status}"/></h1>
        <p>
            <c:choose>
                <c:when test="${status == 403}">You don't have permission to do that.</c:when>
                <c:when test="${status == 404}">That page doesn't exist.</c:when>
                <c:when test="${status == 405}">That action isn't available here.</c:when>
                <c:otherwise>Something went wrong on the server. The database may be unavailable. Please try again.</c:otherwise>
            </c:choose>
        </p>
        <a class="btn" href="${ctx}/">Go to the home page</a>
    </div>
</div>
</body>
</html>
