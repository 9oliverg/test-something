let className = document.getElementById("className");
let classStartTime = document.getElementById("classStartTime");
let classDurationHours = document.getElementById("classDurationHours");
let classDurationMinutes = document.getElementById("classDurationMinutes");
let classStudents = document.getElementById("classStudents");
let classRoom = document.getElementById("classRoom")
let classSubmit = document.getElementById("classSubmit");

classSubmit.addEventListener("click", ()=>{
    classNameVal = className.value;
    classStartTimeVal = classStartTime.value;
    classDurationHoursVal = classDurationHours.value;
    classDurationMinutesVal = classDurationMinutes.value;
    classStudentsVal = classStudents.value;
    classRoom = classRoom.value;
    fetch("http://localhost:8080/classSubmission", {
        method: "POST",
        body: new URLSearchParams({
            'classNameVal': classNameVal,
            'classStartTimeVal' : classStartTimeVal,
            'classDurationHoursVal' : classDurationHoursVal,
            'classDurationMinutesVal' : classDurationMinutesVal,
            'classStudentsVal' : classStudentsVal,
            'classRoom' : classRoom
        })
    });

})