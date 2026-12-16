
const API = "http://localhost:8080/api";

// SAFE HTML
function escapeHTML(value) {
    return String(value ?? "").replace(/[&<>"']/g, char => ({
        "&": "&amp;",
        "<": "&lt;",
        ">": "&gt;",
        '"': "&quot;",
        "'": "&#39;"
    }[char]));
}

// TODAY'S DATE
function getTodayDate() {
    const date = new Date();
    const year = date.getFullYear();
    const month = String(date.getMonth() + 1).padStart(2, "0");
    const day = String(date.getDate()).padStart(2, "0");

    return `${year}-${month}-${day}`;
}

// SHOW EMPLOYEE FORM
function showEmployeeForm() {
    showSection("employees");

    const form = document.getElementById("employeeForm");

    form.style.display = "block";
    form.scrollIntoView({ behavior: "smooth" });
}

// LOAD EMPLOYEES
async function loadEmployees() {
    try {
        const response = await fetch(API + "/employees");

        if (!response.ok) {
            throw new Error("Unable to load employees");
        }

        const employees = await response.json();

        const table = document.querySelector("#employeesTable tbody");
        const recentTable = document.querySelector("#recentEmployeesTable tbody");

        table.innerHTML = "";
        recentTable.innerHTML = "";

        employees.forEach(emp => {

            const row = document.createElement("tr");

            row.innerHTML = `
                <td>${escapeHTML(emp.id)}</td>
                <td>${escapeHTML(emp.name)}</td>
                <td>${escapeHTML(emp.department)}</td>
                <td>${escapeHTML(emp.status)}</td>
                <td>
                    <button type="button"
                        onclick="editEmployee(this)">Edit</button>

                    <button type="button"
                        onclick="deleteEmployee(this)">Delete</button>
                </td>
            `;

            table.appendChild(row);

            const recentRow = document.createElement("tr");

            recentRow.innerHTML = `
                <td>${escapeHTML(emp.id)}</td>
                <td>${escapeHTML(emp.name)}</td>
                <td>${escapeHTML(emp.department)}</td>
                <td>${escapeHTML(emp.status)}</td>
            `;

            recentTable.appendChild(recentRow);
        });

        await updateDashboard(employees);

    } catch (error) {
        console.error("Employee loading error:", error);
    }
}

// UPDATE COMPLETE DASHBOARD
async function updateDashboard(employees) {

    // EMPLOYEE STATISTICS
    document.getElementById("totalEmployees").innerText =
        employees.length;

    document.getElementById("activeEmployees").innerText =
        employees.filter(emp =>
            String(emp.status).toLowerCase() === "active"
        ).length;

    // DEPARTMENT STATISTICS
    try {
        const response = await fetch(API + "/departments");

        if (!response.ok) throw new Error("Department API error");

        const departments = await response.json();

        document.getElementById("totalDepartments").innerText =
            departments.length;

    } catch (error) {
        console.error("Department Dashboard Error:", error);
    }

    // ATTENDANCE STATISTICS
    try {
        const response = await fetch(API + "/attendance");

        if (!response.ok) throw new Error("Attendance API error");

        const records = await response.json();

        const today = getTodayDate();

        const todayRecords = records.filter(record =>
            String(record.date).slice(0, 10) === today
        );

        document.getElementById("presentCount").innerText =
            todayRecords.filter(record =>
                String(record.status).toLowerCase() === "present"
            ).length;

        document.getElementById("absentCount").innerText =
            todayRecords.filter(record =>
                String(record.status).toLowerCase() === "absent"
            ).length;

    } catch (error) {
        console.error("Attendance Dashboard Error:", error);
    }

    // LEAVE STATISTICS
    try {
        const response = await fetch(API + "/leaves");

        if (!response.ok) throw new Error("Leave API error");

        const leaves = await response.json();

        const today = getTodayDate();

        const pending = leaves.filter(leave =>
            String(leave.status).toLowerCase() === "pending"
        );

        const onLeave = leaves.filter(leave =>
            String(leave.status).toLowerCase() === "approved" &&
            String(leave.from).slice(0, 10) <= today &&
            String(leave.to).slice(0, 10) >= today
        );

        document.getElementById("pendingLeaves").innerText =
            pending.length;

        document.getElementById("onLeave").innerText =
            onLeave.length;

    } catch (error) {
        console.error("Leave Dashboard Error:", error);
    }
}

// ADD EMPLOYEE
document.addEventListener("DOMContentLoaded", function () {

    loadEmployees();

    const employeeForm = document.getElementById("myForm");

    if (employeeForm) {
        employeeForm.addEventListener("submit", async function (event) {

            event.preventDefault();

            const id = document.getElementById("empId").value.trim();
            const name = document.getElementById("empName").value.trim();
            const email = document.getElementById("empEmail").value.trim();
            const phone = document.getElementById("empPhone").value.trim();
            const department = document.getElementById("empDepartment").value.trim();
            const salary = document.getElementById("empSalary").value;
            const date = document.getElementById("empDate").value;

            const data = new URLSearchParams({
                id, name, email, phone, department, salary, date
            });

            try {
                const response = await fetch(API + "/addEmployee", {
                    method: "POST",
                    headers: {
                        "Content-Type": "application/x-www-form-urlencoded"
                    },
                    body: data.toString()
                });

                const result = await response.text();

                if (!response.ok) {
                    alert("Error: " + result);
                    return;
                }

                alert("Employee added successfully!");

                employeeForm.reset();

                document.getElementById("employeeForm").style.display = "none";

                await loadEmployees();

            } catch (error) {
                console.error(error);
                alert("Server connection failed!");
            }
        });
    }
});

// EDIT EMPLOYEE
async function editEmployee(button) {

    const row = button.closest("tr");

    const id = row.cells[0].innerText;
    const oldName = row.cells[1].innerText;
    const oldDepartment = row.cells[2].innerText;

    const name = prompt("Enter Employee Name:", oldName);

    if (name === null || name.trim() === "") return;

    const department = prompt("Enter Department:", oldDepartment);

    if (department === null || department.trim() === "") return;

    const data = new URLSearchParams({
        id,
        name: name.trim(),
        department: department.trim()
    });

    try {
        const response = await fetch(API + "/updateEmployee", {
            method: "POST",
            headers: {
                "Content-Type": "application/x-www-form-urlencoded"
            },
            body: data.toString()
        });

        const result = await response.text();

        if (!response.ok) {
            alert(result);
            return;
        }

        alert("Employee updated successfully!");

        await loadEmployees();

    } catch (error) {
        console.error(error);
        alert("Server connection failed!");
    }
}

// DELETE EMPLOYEE
async function deleteEmployee(button) {

    const row = button.closest("tr");
    const id = row.cells[0].innerText;

    if (!confirm("Delete this employee permanently from MySQL?")) {
        return;
    }

    const data = new URLSearchParams({ id });

    try {
        const response = await fetch(API + "/deleteEmployee", {
            method: "POST",
            headers: {
                "Content-Type": "application/x-www-form-urlencoded"
            },
            body: data.toString()
        });

        const result = await response.text();

        if (!response.ok) {
            alert(result);
            return;
        }

        alert("Employee deleted successfully!");

        await loadEmployees();

    } catch (error) {
        console.error(error);
        alert("Server connection failed!");
    }
}

// SEARCH EMPLOYEE
function searchEmployee() {

    const searchValue = document
        .getElementById("searchInput")
        .value.toLowerCase();

    const rows = document.querySelectorAll(
        "#employeesTable tbody tr"
    );

    rows.forEach(row => {
        row.style.display =
            row.innerText.toLowerCase().includes(searchValue)
                ? ""
                : "none";
    });
}

// LOAD DEPARTMENTS
async function loadDepartments() {
    try {
        const response = await fetch(API + "/departments");

        if (!response.ok) throw new Error("Unable to load departments");

        const departments = await response.json();

        const table = document.querySelector("#departmentTable tbody");

        table.innerHTML = "";

        departments.forEach(dept => {

            const row = document.createElement("tr");

            row.innerHTML = `
                <td>${escapeHTML(dept.id)}</td>
                <td>${escapeHTML(dept.name)}</td>
                <td>${escapeHTML(dept.description)}</td>
                <td>
                    <button onclick="deleteDepartment(${Number(dept.id)})">
                        Delete
                    </button>
                </td>
            `;

            table.appendChild(row);
        });

        document.getElementById("totalDepartments").innerText =
            departments.length;

    } catch (error) {
        console.error("Department Error:", error);
    }
}

// ADD DEPARTMENT
document.addEventListener("DOMContentLoaded", function () {

    const departmentForm = document.getElementById("departmentForm");

    if (departmentForm) {
        departmentForm.addEventListener("submit", async function (event) {

            event.preventDefault();

            const data = new URLSearchParams();

            data.append("id", document.getElementById("departmentId").value);
            data.append("name", document.getElementById("departmentName").value);
            data.append("description", document.getElementById("departmentDescription").value);

            try {
                const response = await fetch(API + "/addDepartment", {
                    method: "POST",
                    headers: {
                        "Content-Type": "application/x-www-form-urlencoded"
                    },
                    body: data
                });

                const message = await response.text();

                alert(message);

                if (response.ok) {
                    departmentForm.reset();
                    await loadDepartments();
                }

            } catch (error) {
                alert("Server connection failed!");
                console.error(error);
            }
        });
    }

    loadDepartments();
});

// DELETE DEPARTMENT
async function deleteDepartment(id) {

    if (!confirm("Are you sure you want to delete this department?")) {
        return;
    }

    const data = new URLSearchParams();
    data.append("id", id);

    try {
        const response = await fetch(API + "/deleteDepartment", {
            method: "POST",
            headers: {
                "Content-Type": "application/x-www-form-urlencoded"
            },
            body: data
        });

        const message = await response.text();
        alert(message);

        if (response.ok) {
            await loadDepartments();
        }

    } catch (error) {
        alert("Server connection failed!");
        console.error(error);
    }
}

// LOAD ATTENDANCE
async function loadAttendance() {
    try {
        const response = await fetch(API + "/attendance");

        if (!response.ok) throw new Error("Attendance loading failed");

        const records = await response.json();

        const table = document.querySelector("#attendanceTable tbody");
        table.innerHTML = "";

        records.forEach(record => {

            const row = document.createElement("tr");

            row.innerHTML = `
                <td>${escapeHTML(record.employeeId)}</td>
                <td>${escapeHTML(record.date)}</td>
                <td>-</td>
                <td>-</td>
                <td>${escapeHTML(record.status)}</td>
            `;

            table.appendChild(row);
        });

        await loadEmployees();

    } catch (error) {
        console.error("Attendance Error:", error);
    }
}

// MARK ATTENDANCE
document.addEventListener("DOMContentLoaded", function () {

    const attendanceForm = document.getElementById("attendanceForm");

    if (attendanceForm) {
        attendanceForm.addEventListener("submit", async function (event) {

            event.preventDefault();

            const data = new URLSearchParams();

            data.append("employeeId",
                document.getElementById("attendanceEmpId").value);

            data.append("date",
                document.getElementById("attendanceDate").value);

            data.append("status",
                document.getElementById("attendanceStatus").value);

            try {
                const response = await fetch(API + "/addAttendance", {
                    method: "POST",
                    headers: {
                        "Content-Type": "application/x-www-form-urlencoded"
                    },
                    body: data
                });

                const message = await response.text();
                alert(message);

                if (response.ok) {
                    attendanceForm.reset();
                    await loadAttendance();
                }

            } catch (error) {
                alert("Server connection failed!");
                console.error(error);
            }
        });
    }

    loadAttendance();
});

// LOAD LEAVES
async function loadLeaves() {
    try {
        const response = await fetch(API + "/leaves");

        if (!response.ok) throw new Error("Leave loading failed");

        const leaves = await response.json();

        const table = document.querySelector("#leaveTable tbody");

        if (!table) return;

        table.innerHTML = "";

        leaves.forEach(leave => {

            const row = document.createElement("tr");

            row.innerHTML = `
                <td>${escapeHTML(leave.employeeId)}</td>
                <td>${escapeHTML(leave.type)}</td>
                <td>${escapeHTML(leave.from)}</td>
                <td>${escapeHTML(leave.to)}</td>
                <td>${escapeHTML(leave.reason)}</td>
                <td>${escapeHTML(leave.status)}</td>
            `;

            table.appendChild(row);
        });

        await updateDashboard(await getEmployeesForDashboard());

    } catch (error) {
        console.error("Leave loading error:", error);
    }
}

// GET EMPLOYEES FOR DASHBOARD
async function getEmployeesForDashboard() {
    try {
        const response = await fetch(API + "/employees");

        if (!response.ok) throw new Error("Employee API error");

        return await response.json();

    } catch (error) {
        console.error(error);
        return [];
    }
}

// APPLY LEAVE
document.addEventListener("DOMContentLoaded", function () {

    const leaveForm = document.getElementById("leaveForm");

    if (leaveForm) {
        leaveForm.addEventListener("submit", async function (event) {

            event.preventDefault();

            const data = new URLSearchParams();

            data.append("employeeId", document.getElementById("leaveEmpId").value);
            data.append("type", document.getElementById("leaveType").value);
            data.append("from", document.getElementById("leaveFrom").value);
            data.append("to", document.getElementById("leaveTo").value);
            data.append("reason", document.getElementById("leaveReason").value);

            try {
                const response = await fetch(API + "/applyLeave", {
                    method: "POST",
                    headers: {
                        "Content-Type": "application/x-www-form-urlencoded"
                    },
                    body: data
                });

                const message = await response.text();
                alert(message);

                if (response.ok) {
                    leaveForm.reset();
                    await loadLeaves();
                }

            } catch (error) {
                alert("Server connection failed!");
                console.error(error);
            }
        });
    }

    loadLeaves();
});

// LOAD PAYROLL
async function loadPayroll() {
    try {
        const response = await fetch(API + "/payroll");

        if (!response.ok) throw new Error("Payroll loading failed");

        const records = await response.json();

        const table = document.querySelector("#payrollTable tbody");

        if (!table) return;

        table.innerHTML = "";

        records.forEach(item => {

            const netSalary = Number(item.netSalary ??
                (Number(item.salary) - Number(item.deductions)));

            const row = document.createElement("tr");

            row.innerHTML = `
                <td>${escapeHTML(item.employeeId)}</td>
                <td>${escapeHTML(item.month)}</td>
                <td>${escapeHTML(item.salary)}</td>
                <td>${escapeHTML(item.deductions)}</td>
                <td>${netSalary}</td>
                <td>${escapeHTML(item.status)}</td>
            `;

            table.appendChild(row);
        });

    } catch (error) {
        console.error("Payroll loading error:", error);
    }
}

// ADD PAYROLL
document.addEventListener("DOMContentLoaded", function () {

    const payrollForm = document.getElementById("payrollForm");

    if (payrollForm) {
        payrollForm.addEventListener("submit", async function (event) {

            event.preventDefault();

            const data = new URLSearchParams();

            data.append("employeeId", document.getElementById("payrollEmpId").value);
            data.append("month", document.getElementById("salaryMonth").value);
            data.append("salary", document.getElementById("basicSalary").value);
            data.append("deductions", document.getElementById("deductions").value);
            data.append("status", document.getElementById("paymentStatus").value);

            try {
                const response = await fetch(API + "/addPayroll", {
                    method: "POST",
                    headers: {
                        "Content-Type": "application/x-www-form-urlencoded"
                    },
                    body: data
                });

                const message = await response.text();
                alert(message);

                if (response.ok) {
                    payrollForm.reset();
                    await loadPayroll();
                }

            } catch (error) {
                alert("Server connection failed!");
                console.error(error);
            }
        });
    }

    loadPayroll();
});

// DOWNLOAD CSV REPORTS
async function downloadReport(type) {

    const endpoints = {
        employees: "/employees",
        attendance: "/attendance",
        leaves: "/leaves",
        payroll: "/payroll"
    };

    const headers = {
        employees: ["ID", "Name", "Department", "Status"],
        attendance: ["ID", "Employee ID", "Date", "Status"],
        leaves: ["ID", "Employee ID", "Leave Type", "From Date", "To Date", "Reason", "Status"],
        payroll: ["ID", "Employee ID", "Month", "Basic Salary", "Deductions", "Net Salary", "Payment Status"]
    };

    try {
        const response = await fetch(API + endpoints[type]);

        if (!response.ok) {
            throw new Error("Could not load report");
        }

        const records = await response.json();

        const rows = records.map(item => {

            if (type === "employees")
                return [item.id, item.name, item.department, item.status];

            if (type === "attendance")
                return [item.id, item.employeeId, item.date, item.status];

            if (type === "leaves")
                return [
                    item.id, item.employeeId, item.type,
                    item.from, item.to, item.reason, item.status
                ];

            if (type === "payroll")
                return [
                    item.id, item.employeeId, item.month,
                    item.salary, item.deductions,
                    item.netSalary ?? (Number(item.salary) - Number(item.deductions)),
                    item.status
                ];
        });

        const escapeCSV = value =>
            `"${String(value ?? "").replace(/"/g, '""')}"`;

        const csv = [
            headers[type],
            ...rows
        ].map(row => row.map(escapeCSV).join(",")).join("\r\n");

        const blob = new Blob(
            ["\uFEFF" + csv],
            { type: "text/csv;charset=utf-8;" }
        );

        const url = URL.createObjectURL(blob);
        const link = document.createElement("a");

        link.href = url;
        link.download = type + "_report.csv";

        document.body.appendChild(link);
        link.click();
        link.remove();

        setTimeout(() => URL.revokeObjectURL(url), 1000);

        alert("Report downloaded successfully!");

    } catch (error) {
        console.error("Report download error:", error);
        alert("Report download failed. Check Employee Server.");
    }
}

// SETTINGS MODULE
document.addEventListener("DOMContentLoaded", function () {

    const settingsForm = document.getElementById("settingsForm");

    const savedSettings = JSON.parse(
        localStorage.getItem("emsSettings") || "{}"
    );

    document.getElementById("companyName").value =
        savedSettings.companyName || "";

    document.getElementById("adminName").value =
        savedSettings.adminName || "";

    document.getElementById("adminEmail").value =
        savedSettings.adminEmail || "";

    if (settingsForm) {
        settingsForm.addEventListener("submit", function (event) {

            event.preventDefault();

            const settings = {
                companyName: document.getElementById("companyName").value,
                adminName: document.getElementById("adminName").value,
                adminEmail: document.getElementById("adminEmail").value
            };

            localStorage.setItem(
                "emsSettings",
                JSON.stringify(settings)
            );

            alert("Settings Saved Successfully!");
        });
    }
});
