<%@ include file="/WEB-INF/views/common/top.jspf" %>
<div class="page-head"><div><h1><c:out value="${exam.title}"/></h1><p><c:out value="${exam.subject}"/></p></div></div>
<section class="split">
    <div class="card">
        <div class="card-head"><h2 class="card-title"><ui:icon name="info"/> Exam Rules</h2></div>
        <ul class="rules">
            <li>Your ${exam.durationMinutes}-minute timer starts as soon as you begin.</li>
            <li>Your answers are saved as you pick them.</li>
            <li>When time runs out, the exam is submitted automatically with your saved answers.</li>
            <li>Logging out during the exam also submits it.</li>
            <li>You need 40% or more to pass.</li>
        </ul>
    </div>
    <div class="card">
        <dl class="facts">
            <div><dt>Exam ID</dt><dd><c:out value="${exam.examId}"/></dd></div>
            <div><dt>Duration</dt><dd>${exam.durationMinutes} Minutes</dd></div>
            <div><dt>Questions</dt><dd>${fn:length(exam.questions)}</dd></div>
        </dl>
        <br>
        <form method="post" action="${ctx}/student/exam">
            <input type="hidden" name="_csrf" value="${csrf}">
            <input type="hidden" name="action" value="start">
            <input type="hidden" name="examId" value="<c:out value='${exam.examId}'/>">
            <button class="btn btn-block" type="submit">Begin Examination</button>
        </form>
    </div>
</section>
<%@ include file="/WEB-INF/views/common/bottom.jspf" %>
