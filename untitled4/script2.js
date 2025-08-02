document.getElementById("dothis").addEventListener("click",()=>{
    fetch("http://localhost:8080", {
        method: "POST",
        body: new URLSearchParams({
            'data' : document.getElementById("data").value
        })
    });
})