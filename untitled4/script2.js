// CORS for browser + file:// pages
exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
exchange.getResponseHeaders().set("Access-Control-Allow-Headers", "Content-Type,Authorization");
exchange.getResponseHeaders().set("Access-Control-Allow-Methods", "GET,POST,PUT,DELETE,OPTIONS");

// Reply to preflight quickly
if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
    exchange.sendResponseHeaders(204, -1);
    return;
}

const API = "http://localhost:8080";

const form = document.getElementById("studentForm");
const actionSel = document.getElementById("action");
const idEl = document.getElementById("id");
const nameEl = document.getElementById("name");
const emailEl = document.getElementById("email");
const dobEl = document.getElementById("dob");
const editFields = document.getElementById("editFields");
const statusEl = document.getElementById("status");

function setMode() {
  const mode = actionSel.value;
  // Show fields only for add/edit
  editFields.style.display = (mode === "delete") ? "none" : "block";
  // Required rules: only "add" needs all fields
  nameEl.required  = (mode === "add");
  emailEl.required = (mode === "add");
  dobEl.required   = (mode === "add");
}
actionSel.addEventListener("change", setMode);
setMode();

form.addEventListener("submit", async (e) => {
  e.preventDefault();
  statusEl.textContent = "";

  const mode = actionSel.value;
  const id = (idEl.value || "").trim();
  if (!/^\d+$/.test(id)) {
    statusEl.textContent = "ID must be a whole number.";
    return;
  }

  try {
    let res, text;
    if (mode === "add") {
      const body = new URLSearchParams({
        id,
        name: (nameEl.value || "").trim(),
        email: (emailEl.value || "").trim(),
        dateofbirth: dobEl.value || ""
      });
      res = await fetch(API + "/", {
        method: "POST",
        headers: { "Content-Type": "application/x-www-form-urlencoded" },
        body
      });
      text = await res.text();

    } else if (mode === "edit") {
      const body = new URLSearchParams();
      const n = (nameEl.value || "").trim();
      const em = (emailEl.value || "").trim();
      const d = dobEl.value || "";
      if (n)  body.append("name", n);
      if (em) body.append("email", em);
      if (d)  body.append("dateofbirth", d);

      res = await fetch(API + "/?id=" + encodeURIComponent(id), {
        method: "PUT",
        headers: { "Content-Type": "application/x-www-form-urlencoded" },
        body
      });
      text = await res.text();

    } else { // delete
      res = await fetch(API + "/del?id=" + encodeURIComponent(id), { method: "DELETE" });
      text = await res.text();
    }

    statusEl.textContent = (res.ok ? "✅ " : "❌ ") + (text || res.status);
  } catch (err) {
    statusEl.textContent = "❌ Network error: " + err.message;
  }
});
