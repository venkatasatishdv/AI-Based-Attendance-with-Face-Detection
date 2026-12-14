const body = document.getElementById("recordsBody");
const total = document.getElementById("totalRecords");
const todayCount = document.getElementById("todayRecords");
const info = document.getElementById("dashboardMessage");

async function loadRecords() {
    info.textContent = "Loading...";
    body.replaceChildren();
    try {
        const response = await fetch("api/attendance", { cache: "no-store" });
        if (!response.ok) throw new Error("Could not load attendance records.");
        const data = await response.json();
        const records = data.records || [];
        const today = new Date().toLocaleDateString("en-CA");
        total.textContent = records.length;
        todayCount.textContent = records.filter(r => r.date === today).length;

        if (!records.length) {
            const row = body.insertRow();
            const cell = row.insertCell();
            cell.colSpan = 5;
            cell.textContent = "No attendance records found.";
        } else {
            records.slice().reverse().forEach(record => {
                const row = body.insertRow();
                [record.studentId, record.studentName, record.date,
                 record.time, record.status].forEach(value => {
                    row.insertCell().textContent = value;
                });
            });
        }
        info.textContent = "";
    } catch (error) {
        info.textContent = error.message;
        info.className = "message error";
        total.textContent = "—";
        todayCount.textContent = "—";
    }
}

document.getElementById("refresh").addEventListener("click", loadRecords);
loadRecords();
