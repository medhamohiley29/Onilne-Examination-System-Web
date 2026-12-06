<!doctype html>
<html lang="en">
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title><c:out value="${active.title}"/> - Exam</title>
    <link rel="stylesheet" href="${ctx}/assets/css/app.css">
    <script src="${ctx}/assets/js/app.js" defer></script>
</head>
<body>
<div class="exam-page">
    <header class="exam-top">
        <strong><c:out value="${active.title}"/> [<c:out value="${active.examId}"/>]</strong>
        <div class="timer-box"><ui:icon name="clock"/> <span id="timer" data-remaining="${active.remainingSeconds}" role="timer" aria-label="Time remaining">--:--</span></div>
    </header>
    <form id="exam-form" class="exam-body" method="post" action="${ctx}/student/exam" data-results="${ctx}/student/results">
        <input type="hidden" name="_csrf" value="${csrf}">
        <input type="hidden" name="action" value="nav">
        <input type="hidden" name="q" value="${index}">

        <section class="card">
            <div class="question-no">Question ${index + 1} of ${last + 1} (${question.marks} mark${question.marks == 1 ? '' : 's'})</div>
            <div class="question-text"><c:out value="${question.questionText}"/></div>

            <label class="option"><input type="radio" name="answer" value="A" ${saved == 'A' ? 'checked' : ''}><span>A) <c:out value="${question.optionA}"/></span></label>
            <label class="option"><input type="radio" name="answer" value="B" ${saved == 'B' ? 'checked' : ''}><span>B) <c:out value="${question.optionB}"/></span></label>
            <label class="option"><input type="radio" name="answer" value="C" ${saved == 'C' ? 'checked' : ''}><span>C) <c:out value="${question.optionC}"/></span></label>
            <label class="option"><input type="radio" name="answer" value="D" ${saved == 'D' ? 'checked' : ''}><span>D) <c:out value="${question.optionD}"/></span></label>

            <div class="exam-nav">
                <div>
                    <c:if test="${index > 0}"><button class="btn btn-secondary" type="submit" name="go" value="prev">Previous</button></c:if>
                    <c:if test="${index < last}"><button class="btn btn-secondary" type="submit" name="go" value="next">Next</button></c:if>
                </div>
                <button id="submit-exam" class="btn" type="submit" name="go" value="submit">Finish &amp; Submit Exam</button>
            </div>
        </section>

        <aside class="card">
            <div class="label">Questions</div>
            <div class="palette">
                <c:forEach var="answer" items="${active.answers}" varStatus="s">
                    <button type="submit" name="go" value="${s.index}" class="${not empty answer ? 'answered' : ''} ${s.index == index ? 'current' : ''}">${s.count}</button>
                </c:forEach>
            </div>
            <p class="hint">Green means answered. Answers are saved as you pick them.</p>
        </aside>
    </form>
</div>
</body>
</html>
