document.getElementById("dothis").addEventListener("click",()=>{
    fetch("http://localhost:8080/multiple", {
        method: "POST",
        body: new URLSearchParams({
            'data' : document.getElementById("data").value
        })
    });
})