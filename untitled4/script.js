document.getElementById("dothis").addEventListener("click",()=>{
    id = document.getElementById("id").value;
    name = document.getElementById("name").value;
    email = document.getElementById("email").value;
    dob = document.getElementById("dob").value;
    fetch("http://localhost:8080", {
        method: "POST",
        body: new URLSearchParams({
            'id': id,
            'name': name,
            'email': email,
            'dateofbirth' : dob
        })
    });
})