const usersCount = document.querySelector("#usersCount");
const API_URL = "http://localhost:8081/mif_resas_war_exploded";

setInterval(async () => {
    const req = await fetch(API_URL + "/logged_in_users");
    usersCount.textContent = await req.text();
}, 5000);