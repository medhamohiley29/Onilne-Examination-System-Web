/* Small page behaviours. Everything important is enforced by the server;
   this script only makes pages nicer, and the app still works without most of it. */
(function () {
    "use strict";

    // Buttons and forms that ask before doing something permanent.
    document.addEventListener("click", function (event) {
        var button = event.target.closest("[data-confirm]");
        if (button && !window.confirm(button.getAttribute("data-confirm"))) {
            event.preventDefault();
        }
    });

    // Dropdowns that apply as soon as they change.
    document.querySelectorAll("[data-autosubmit]").forEach(function (select) {
        select.addEventListener("change", function () { select.form.submit(); });
    });

    // Clicking outside the user menu closes it.
    var menu = document.querySelector(".usermenu");
    if (menu) {
        document.addEventListener("click", function (event) {
            if (!menu.contains(event.target)) { menu.removeAttribute("open"); }
        });
    }

    // Photo upload: catch files over the limit before they are sent, and upload on choosing.
    var photo = document.querySelector("[data-max-bytes]");
    if (photo) {
        photo.addEventListener("change", function () {
            var file = photo.files[0];
            if (!file) { return; }
            if (file.size > Number(photo.getAttribute("data-max-bytes"))) {
                window.alert("That image is larger than 2 MB. Please choose a smaller one.");
                photo.value = "";
                return;
            }
            photo.form.submit();
        });
    }

    // Taking an exam.
    var examForm = document.getElementById("exam-form");
    if (!examForm) { return; }

    function field(name) { return examForm.querySelector('[name="' + name + '"]'); }

    // Save each answer as soon as it is picked, so nothing is lost if the tab closes.
    examForm.querySelectorAll('input[name="answer"]').forEach(function (radio) {
        radio.addEventListener("change", function () {
            var body = new URLSearchParams();
            body.set("action", "save");
            body.set("q", field("q").value);
            body.set("answer", radio.value);
            body.set("_csrf", field("_csrf").value);
            // getAttribute, because the hidden field named "action" hides the form's .action property.
            fetch(examForm.getAttribute("action"), {
                method: "POST",
                headers: { "Content-Type": "application/x-www-form-urlencoded" },
                body: body
            }).then(function (response) {
                if (response.status === 409) { window.location = examForm.getAttribute("data-results"); }
            });
            var current = document.querySelector(".palette .current");
            if (current) { current.classList.add("answered"); }
        });
    });

    // Asks with an up-to-date count before submitting.
    var submit = document.getElementById("submit-exam");
    if (submit) {
        submit.addEventListener("click", function (event) {
            var total = document.querySelectorAll(".palette button").length;
            var answered = document.querySelectorAll(".palette .answered").length;
            if (!window.confirm("You have answered " + answered + " of " + total
                    + " questions.\nSubmit now? You cannot change your answers afterwards.")) {
                event.preventDefault();
            }
        });
    }

    // Countdown. The real deadline is on the server; this display can't extend it.
    var timer = document.getElementById("timer");
    var deadline = Date.now() + Number(timer.getAttribute("data-remaining")) * 1000;

    function tick() {
        var left = Math.max(0, Math.round((deadline - Date.now()) / 1000));
        var minutes = Math.floor(left / 60), seconds = left % 60;
        timer.textContent = (minutes < 10 ? "0" : "") + minutes + ":" + (seconds < 10 ? "0" : "") + seconds;
        timer.classList.toggle("low", left <= 60);
        if (left === 0) {
            field("action").value = "timeup";
            examForm.submit();
            return;
        }
        window.setTimeout(tick, 1000);
    }
    tick();
})();
