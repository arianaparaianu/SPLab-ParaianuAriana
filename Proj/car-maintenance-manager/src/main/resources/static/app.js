
const API = "/api";

const state = {
    page: "dashboard",
    cars: [],
    maintenance: [],
    fuel: [],
    reminders: [],
    dashboard: null,
    tree: null,
    form: null
};

const $ = id => document.getElementById(id);

const pages = {
    dashboard: ["Dashboard", "Overview of your vehicles and expenses"],
    cars: ["My Cars", "Manage your personal garage"],
    maintenance: ["Maintenance", "Service history and vehicle repairs"],
    fuel: ["Fuel Records", "Fuel expenses and consumption statistics"],
    reminders: ["Reminders", "Important vehicle deadlines"],
    tree: ["Car Tree", "Hierarchical vehicle and maintenance structure"]
};

const money = value => new Intl.NumberFormat("en-US", {
    minimumFractionDigits: 2,
    maximumFractionDigits: 2
}).format(Number(value || 0)) + " RON";

const number = value => new Intl.NumberFormat("en-US", {
    maximumFractionDigits: 2
}).format(Number(value || 0));

const consumption = value =>
    value == null ? "N/A" : Number(value).toFixed(2) + " L/100 km";

const escapeHtml = value => String(value ?? "").replace(
    /[&<>"']/g,
    char => ({
        "&": "&amp;",
        "<": "&lt;",
        ">": "&gt;",
        '"': "&quot;",
        "'": "&#39;"
    })[char]
);

const pretty = value => String(value || "")
    .toLowerCase()
    .replaceAll("_", " ")
    .replace(/\b\w/g, char => char.toUpperCase());

const today = () => {
    const date = new Date();
    const offset = date.getTimezoneOffset() * 60000;
    return new Date(date.getTime() - offset).toISOString().slice(0, 10);
};

const carName = car => car
    ? `${car.brand} ${car.model} (${car.registrationNumber})`
    : "Unknown vehicle";

async function request(path, method = "GET", body = null) {
    const options = { method };

    if (body !== null) {
        options.headers = {
            "Content-Type": "application/json"
        };

        options.body = JSON.stringify(body);
    }

    const response = await fetch(API + path, options);

    if (!response.ok) {
        let message = `Request failed (${response.status})`;

        try {
            const error = await response.json();
            message = error.message || error.detail || error.error || message;
        } catch {
        }

        throw new Error(message);
    }

    if (response.status === 204) {
        return null;
    }

    const text = await response.text();

    return text ? JSON.parse(text) : null;
}

function toast(message, type = "success") {
    const element = document.createElement("div");

    element.className = `toast ${type}`;

    element.textContent =
        (type === "success" ? "✓ " : "⚠ ") + message;

    $("toast-container").appendChild(element);

    setTimeout(() => element.remove(), 4000);
}

function setConnection(online) {
    $("connection-status").textContent =
        online ? "System Online" : "Connection Error";

    const dot = document.querySelector(".status-dot");

    dot.classList.toggle("online", online);
    dot.classList.toggle("offline", !online);
}

function emptyState(title, message, icon = "📋") {
    return `
        <div class="empty-state">
            <div class="empty-icon">${icon}</div>
            <h3>${escapeHtml(title)}</h3>
            <p>${escapeHtml(message)}</p>
        </div>
    `;
}

function emptyTable(columns, message) {
    return `
        <tr>
            <td colspan="${columns}">
                ${emptyState("No records found", message)}
            </td>
        </tr>
    `;
}

function badge(value) {
    const type = String(value || "").toLowerCase()
        .replaceAll("_", "-")
        .replace(/[^a-z-]/g, "");

    return `
        <span class="badge ${type}">
            ${escapeHtml(pretty(value))}
        </span>
    `;
}

function actionButton(label, action, id, style = "secondary") {
    return `
        <button class="btn btn-${style} btn-small"
                data-action="${action}"
                data-id="${Number(id)}">
            ${label}
        </button>
    `;
}

async function loadData() {
    try {
        const [cars, maintenance, fuel, reminders, dashboard] =
            await Promise.all([
                request("/cars"),
                request("/maintenance"),
                request("/fuel"),
                request("/reminders"),
                request("/dashboard")
            ]);

        state.cars = cars;
        state.maintenance = maintenance;
        state.fuel = fuel;
        state.reminders = reminders;
        state.dashboard = dashboard;

        setConnection(true);
        populateFilters();

        await renderPage();

    } catch (error) {
        setConnection(false);
        toast(error.message, "error");
    }
}

function populateFilters() {
    const filters = [
        "maintenance-car-filter",
        "fuel-car-filter",
        "reminder-car-filter",
        "tree-car-filter"
    ];

    filters.forEach(id => {
        const select = $(id);
        const previous = select.value;

        select.innerHTML = `
            <option value="">All Vehicles</option>
            ${state.cars.map(car => `
                <option value="${car.id}">
                    ${escapeHtml(carName(car))}
                </option>
            `).join("")}
        `;

        if (state.cars.some(car => String(car.id) === previous)) {
            select.value = previous;
        }
    });
}

async function navigate(page) {
    if (!pages[page]) {
        return;
    }

    state.page = page;

    document.querySelectorAll(".page").forEach(element => {
        element.classList.toggle(
            "active",
            element.id === `page-${page}`
        );
    });

    document.querySelectorAll(".nav-link").forEach(element => {
        element.classList.toggle(
            "active",
            element.dataset.page === page
        );
    });

    $("page-title").textContent = pages[page][0];
    $("page-subtitle").textContent = pages[page][1];

    $("sidebar").classList.remove("open");

    window.scrollTo({ top: 0, behavior: "smooth" });

    try {
        await renderPage();
    } catch (error) {
        toast(error.message, "error");
    }
}

async function renderPage() {
    switch (state.page) {
        case "dashboard":
            renderDashboard();
            break;
        case "cars":
            renderCars();
            break;
        case "maintenance":
            renderMaintenance();
            break;
        case "fuel":
            await renderFuel();
            break;
        case "reminders":
            renderReminders();
            break;
        case "tree":
            await renderTree();
            break;
    }
}

function renderDashboard() {
    const data = state.dashboard;

    if (!data) {
        return;
    }

    $("stat-cars").textContent = data.totalCars;
    $("stat-expenses").textContent = money(data.totalExpenses);

    $("stat-consumption").textContent =
        consumption(data.averageConsumption);

    $("stat-reminders").textContent = data.activeReminders;

    $("stat-reminder-details").textContent =
        `${data.dueSoonReminders} due soon · ${data.overdueReminders} overdue`;

    renderMonthlyChart(data.monthlyExpenses || []);
    renderExpenseBreakdown(data);

    const vehicles = data.carSummaries || [];

    $("dashboard-vehicles").innerHTML = vehicles.length
        ? vehicles.map(car => `
            <div class="vehicle-row">
                <div class="vehicle-icon">🚘</div>

                <div class="vehicle-info">
                    <h4>
                        ${escapeHtml(car.brand)}
                        ${escapeHtml(car.model)}
                    </h4>

                    <p>
                        ${escapeHtml(car.registrationNumber)}
                        · ${car.manufacturingYear}
                        · ${escapeHtml(car.fuelType)}
                        · ${number(car.mileage)} km
                    </p>
                </div>

                <div class="vehicle-cost">
                    ${money(car.totalExpenses)}
                </div>

                ${actionButton("View Tree", "view-tree", car.carId)}
            </div>
        `).join("")
        : emptyState(
            "Your garage is empty",
            "Add your first vehicle to get started.",
            "🚘"
        );

    const reminders = state.reminders
        .filter(reminder => !reminder.completed)
        .sort((a, b) => String(a.dueDate).localeCompare(String(b.dueDate)))
        .slice(0, 5);

    $("dashboard-reminders").innerHTML = reminders.length
        ? reminders.map(reminder => `
            <div class="reminder-row">
                <div class="vehicle-icon">🔔</div>

                <div class="reminder-info">
                    <h4>${escapeHtml(reminder.title)}</h4>

                    <p>
                        ${escapeHtml(carName(reminder.car))}
                        · ${escapeHtml(reminder.dueDate)}
                    </p>
                </div>

                ${badge(reminder.status)}
            </div>
        `).join("")
        : emptyState(
            "No active reminders",
            "You are all caught up.",
            "🔔"
        );
}

function renderMonthlyChart(months) {
    const maximum = Math.max(
        ...months.map(month => Number(month.totalCost)),
        1
    );

    $("monthly-chart").innerHTML = months.map(month => {
        const value = Number(month.totalCost || 0);
        const height = value / maximum * 100;

        const date = new Date(`${month.month}-01T12:00:00`);

        const label = date.toLocaleDateString("en-US", {
            month: "short"
        });

        return `
            <div class="chart-column">
                <span class="chart-value">
                    ${number(value)}
                </span>

                <div class="chart-bar-area">
                    <div class="chart-bar"
                         style="height:${height}%"
                         title="${money(value)}">
                    </div>
                </div>

                <span class="chart-label">
                    ${escapeHtml(label)}
                </span>
            </div>
        `;
    }).join("");
}

function renderExpenseBreakdown(data) {
    const categories = [
        {
            name: "Services",
            value: Number(data.totalServiceCost || 0),
            color: "#3b82f6"
        },
        {
            name: "Repairs",
            value: Number(data.totalRepairCost || 0),
            color: "#fbbf24"
        },
        {
            name: "Fuel",
            value: Number(data.totalFuelCost || 0),
            color: "#a78bfa"
        }
    ];

    const total = categories.reduce(
        (sum, category) => sum + category.value,
        0
    );

    let position = 0;

    const segments = categories.map(category => {
        const start = position;

        position += total
            ? category.value / total * 100
            : 0;

        return `${category.color} ${start}% ${position}%`;
    });

    $("expense-donut").style.background = total
        ? `conic-gradient(${segments.join(",")})`
        : "#263449";

    $("donut-total").textContent = money(total);

    $("expense-legend").innerHTML = categories.map(category => `
        <div class="legend-item">
            <span class="legend-dot"
                  style="background:${category.color}">
            </span>

            <span>${category.name}</span>

            <strong>${money(category.value)}</strong>
        </div>
    `).join("");
}

function renderCars() {
    const query = $("car-search").value.toLowerCase().trim();

    const cars = state.cars.filter(car =>
        carName(car).toLowerCase().includes(query)
        || String(car.fuelType).toLowerCase().includes(query)
    );

    $("cars-grid").innerHTML = cars.length
        ? cars.map(car => {
            const summary = state.dashboard?.carSummaries
                ?.find(item => item.carId === car.id);

            return `
                <article class="car-card">

                    <div class="car-visual">🚘</div>

                    <div class="car-card-header">
                        <div>
                            <h3>
                                ${escapeHtml(car.brand)}
                                ${escapeHtml(car.model)}
                            </h3>

                            <p>${car.manufacturingYear}</p>
                        </div>

                        <span class="registration-plate">
                            ${escapeHtml(car.registrationNumber)}
                        </span>
                    </div>

                    <div class="car-details">
                        ${detail("Fuel Type", car.fuelType)}
                        ${detail("Mileage", number(car.mileage) + " km")}
                        ${detail("Color", car.color || "N/A")}
                        ${detail("VIN", car.vin || "N/A")}
                        ${detail("Total Expenses", money(summary?.totalExpenses))}
                        ${detail("Consumption", consumption(summary?.averageConsumption))}
                    </div>

                    <div class="car-actions">
                        ${actionButton("Edit", "edit-car", car.id)}
                        ${actionButton("Tree", "view-tree", car.id)}
                        ${actionButton("Delete", "delete-car", car.id, "danger")}
                    </div>

                </article>
            `;
        }).join("")
        : emptyState(
            "No vehicles found",
            "Add a vehicle or change your search.",
            "🚘"
        );
}

function detail(label, value) {
    return `
        <div class="detail-row">
            <span>${escapeHtml(label)}</span>
            <strong>${escapeHtml(value)}</strong>
        </div>
    `;
}

function matchesCar(record, filter) {
    return !filter || String(record.car?.id) === filter;
}

function renderMaintenance() {
    const carFilter = $("maintenance-car-filter").value;
    const typeFilter = $("maintenance-type-filter").value;

    const records = state.maintenance
        .filter(record => matchesCar(record, carFilter))
        .filter(record => !typeFilter || record.type === typeFilter)
        .sort((a, b) => String(b.date).localeCompare(String(a.date)));

    $("maintenance-table").innerHTML = records.length
        ? records.map(record => `
            <tr>
                <td>${escapeHtml(carName(record.car))}</td>

                <td>
                    <strong>${escapeHtml(record.title)}</strong>
                </td>

                <td>${badge(record.type)}</td>
                <td>${escapeHtml(record.date)}</td>
                <td>${number(record.mileage)} km</td>
                <td>${escapeHtml(record.workshop || "—")}</td>

                <td class="text-green">
                    ${money(record.cost)}
                </td>

                <td>
                    <div class="table-actions">
                        ${actionButton("Edit", "edit-maintenance", record.id)}
                        ${actionButton("Delete", "delete-maintenance", record.id, "danger")}
                    </div>
                </td>
            </tr>
        `).join("")
        : emptyTable(8, "Add your first maintenance record.");
}

async function renderFuel() {
    const filter = $("fuel-car-filter").value;

    const records = state.fuel
        .filter(record => matchesCar(record, filter))
        .sort((a, b) => String(b.date).localeCompare(String(a.date)));

    const totalCost = records.reduce(
        (sum, record) => sum + Number(record.totalCost || 0),
        0
    );

    const totalLiters = records.reduce(
        (sum, record) => sum + Number(record.liters || 0),
        0
    );

    $("fuel-total-cost").textContent = money(totalCost);

    $("fuel-total-liters").textContent =
        number(totalLiters) + " L";

    $("fuel-average-consumption").textContent = consumption(
        state.dashboard?.averageConsumption
    );

    $("fuel-table").innerHTML = records.length
        ? records.map(record => `
            <tr>
                <td>${escapeHtml(carName(record.car))}</td>
                <td>${escapeHtml(record.date)}</td>
                <td>${number(record.liters)} L</td>
                <td>${money(record.pricePerLiter)}</td>

                <td class="text-green">
                    ${money(record.totalCost)}
                </td>

                <td>${number(record.mileage)} km</td>

                <td>
                    <span class="badge ${record.fullTank ? "completed" : ""}">
                        ${record.fullTank ? "Yes" : "No"}
                    </span>
                </td>

                <td>${escapeHtml(record.gasStation || "—")}</td>

                <td>
                    <div class="table-actions">
                        ${actionButton("Edit", "edit-fuel", record.id)}
                        ${actionButton("Delete", "delete-fuel", record.id, "danger")}
                    </div>
                </td>
            </tr>
        `).join("")
        : emptyTable(9, "Add your first refueling record.");

    if (filter) {
        const summary = await request(`/fuel/car/${filter}/summary`);

        if ($("fuel-car-filter").value === filter) {
            $("fuel-average-consumption").textContent =
                consumption(summary.averageConsumption);
        }
    }
}

function renderReminders() {
    const carFilter = $("reminder-car-filter").value;
    const statusFilter = $("reminder-status-filter").value;

    const reminders = state.reminders
        .filter(reminder => matchesCar(reminder, carFilter))
        .filter(reminder =>
            !statusFilter || reminder.status === statusFilter
        )
        .sort((a, b) => String(a.dueDate).localeCompare(String(b.dueDate)));

    $("reminders-grid").innerHTML = reminders.length
        ? reminders.map(reminder => `
            <article class="reminder-card ${
            String(reminder.status || "")
                .toLowerCase()
                .replaceAll("_", "-")
                .replace(/[^a-z-]/g, "")
        }">

                <div class="reminder-card-header">
                    <span class="badge">
                        ${escapeHtml(pretty(reminder.type))}
                    </span>

                    ${badge(reminder.status)}
                </div>

                <h3>${escapeHtml(reminder.title)}</h3>

                <p>${escapeHtml(carName(reminder.car))}</p>

                <div class="reminder-details">
                    ${detail("Due Date", reminder.dueDate)}
                    ${detail(
            "Due Mileage",
            reminder.dueMileage == null
                ? "N/A"
                : number(reminder.dueMileage) + " km"
        )}

                    <p>${escapeHtml(reminder.description || "")}</p>
                </div>

                <div class="reminder-actions">
                    ${
            reminder.completed
                ? actionButton(
                    "Reopen",
                    "reopen-reminder",
                    reminder.id
                )
                : actionButton(
                    "Complete",
                    "complete-reminder",
                    reminder.id,
                    "success"
                )
        }

                    ${actionButton("Edit", "edit-reminder", reminder.id)}
                    ${actionButton("Delete", "delete-reminder", reminder.id, "danger")}
                </div>

            </article>
        `).join("")
        : emptyState(
            "No reminders found",
            "Create a reminder or change your filters.",
            "🔔"
        );
}

async function renderTree() {
    const filter = $("tree-car-filter").value;

    const path = filter
        ? `/tree/car/${filter}`
        : "/tree";

    const tree = await request(path);

    if ($("tree-car-filter").value !== filter) {
        return;
    }

    state.tree = tree;

    $("tree-total-cost").textContent = money(tree.totalCost);
    $("tree-record-count").textContent = tree.recordCount;
    $("tree-children-count").textContent = tree.children?.length || 0;

    $("tree-container").innerHTML = renderTreeNode(tree, 0);
}

function renderTreeNode(node, depth) {
    const icons = {
        ROOT: "🌳",
        CAR: "🚘",
        CATEGORY: "📁",
        SERVICE: "🔧",
        REPAIR: "🛠️",
        FUEL: "⛽",
        REMINDER: "🔔"
    };

    const children = node.children || [];

    const content = `
        <span class="tree-icon">
            ${icons[node.type] || "📄"}
        </span>

        <span class="tree-node-name">
            ${escapeHtml(node.name)}
        </span>

        <span class="tree-node-type">
            ${escapeHtml(node.type)}
        </span>

        <span class="tree-node-count">
            ${node.recordCount} records
        </span>

        <span class="tree-node-cost">
            ${money(node.totalCost)}
        </span>
    `;

    if (children.length) {
        return `
            <details class="tree-node" ${depth < 3 ? "open" : ""}>
                <summary>${content}</summary>

                <div class="tree-children">
                    ${children.map(child =>
            renderTreeNode(child, depth + 1)
        ).join("")}
                </div>
            </details>
        `;
    }

    return `
        <div class="tree-node tree-leaf">
            ${content}
        </div>
    `;
}

function inputField(
    name,
    label,
    value = "",
    type = "text",
    required = false,
    attributes = ""
) {
    return `
        <div class="form-group">
            <label for="field-${name}">
                ${label}${required ? " *" : ""}
            </label>

            <input id="field-${name}"
                   name="${name}"
                   type="${type}"
                   value="${escapeHtml(value)}"
                   ${required ? "required" : ""}
                   ${attributes}>
        </div>
    `;
}

function selectField(name, label, options, value = "") {
    return `
        <div class="form-group">
            <label for="field-${name}">${label} *</label>

            <select id="field-${name}"
                    name="${name}"
                    required>

                <option value="">Select ${label}</option>

                ${options.map(option => `
                    <option value="${escapeHtml(option.value)}"
                        ${String(option.value) === String(value)
        ? "selected"
        : ""}>
                        ${escapeHtml(option.label)}
                    </option>
                `).join("")}

            </select>
        </div>
    `;
}

function textareaField(name, label, value = "") {
    return `
        <div class="form-group full-width">
            <label for="field-${name}">${label}</label>

            <textarea id="field-${name}"
                      name="${name}"
                      rows="3">${escapeHtml(value)}</textarea>
        </div>
    `;
}

function checkboxField(name, label, checked = false) {
    return `
        <div class="form-group full-width">
            <label class="checkbox-group">
                <input type="checkbox"
                       name="${name}"
                       ${checked ? "checked" : ""}>

                ${label}
            </label>
        </div>
    `;
}

function vehicleField(value = "") {
    return selectField(
        "carId",
        "Vehicle",
        state.cars.map(car => ({
            value: car.id,
            label: carName(car)
        })),
        value
    );
}

function typeOptions(values) {
    return values.map(value => ({
        value,
        label: pretty(value)
    }));
}

function openForm(kind, id = null) {
    if (kind !== "car" && !state.cars.length) {
        toast("Add a vehicle first.", "warning");
        openForm("car");
        return;
    }

    const collections = {
        car: state.cars,
        maintenance: state.maintenance,
        fuel: state.fuel,
        reminder: state.reminders
    };

    const record = id !== null
        ? collections[kind].find(item => item.id === id)
        : null;

    if (id !== null && !record) {
        toast("Record not found.", "error");
        return;
    }

    const item = record || {};

    const names = {
        car: "Vehicle",
        maintenance: "Maintenance Record",
        fuel: "Refueling",
        reminder: "Reminder"
    };

    let fields = "";

    const defaultCar = {
        maintenance: $("maintenance-car-filter").value,
        fuel: $("fuel-car-filter").value,
        reminder: $("reminder-car-filter").value
    }[kind] || "";

    if (kind !== "car" && !record) {
        fields += vehicleField(defaultCar);
    }

    switch (kind) {
        case "car":
            fields += inputField(
                "brand", "Brand", item.brand, "text", true
            );

            fields += inputField(
                "model", "Model", item.model, "text", true
            );

            fields += inputField(
                "manufacturingYear",
                "Manufacturing Year",
                item.manufacturingYear || new Date().getFullYear(),
                "number",
                true,
                'min="1886" step="1"'
            );

            fields += inputField(
                "registrationNumber",
                "Registration Number",
                item.registrationNumber,
                "text",
                true
            );

            fields += inputField(
                "fuelType",
                "Fuel Type",
                item.fuelType,
                "text",
                true,
                'placeholder="Diesel, Petrol, Hybrid..."'
            );

            fields += inputField(
                "mileage",
                "Mileage (km)",
                item.mileage ?? 0,
                "number",
                true,
                'min="0" step="1"'
            );

            fields += inputField(
                "color", "Color", item.color
            );

            fields += inputField(
                "vin", "VIN", item.vin
            );

            break;

        case "maintenance":
            fields += selectField(
                "type",
                "Record Type",
                typeOptions(["SERVICE", "REPAIR"]),
                item.type || "SERVICE"
            );

            fields += inputField(
                "title", "Title", item.title, "text", true
            );

            fields += inputField(
                "date",
                "Date",
                item.date || today(),
                "date",
                true
            );

            fields += inputField(
                "cost",
                "Cost (RON)",
                item.cost ?? "",
                "number",
                true,
                'min="0" step="0.01"'
            );

            fields += inputField(
                "mileage",
                "Mileage (km)",
                item.mileage ?? "",
                "number",
                true,
                'min="0" step="1"'
            );

            fields += inputField(
                "workshop", "Workshop", item.workshop
            );

            fields += textareaField(
                "description", "Description", item.description
            );

            break;

        case "fuel":
            fields += inputField(
                "date",
                "Date",
                item.date || today(),
                "date",
                true
            );

            fields += inputField(
                "liters",
                "Liters",
                item.liters ?? "",
                "number",
                true,
                'min="0.001" step="0.001"'
            );

            fields += inputField(
                "pricePerLiter",
                "Price per Liter (RON)",
                item.pricePerLiter ?? "",
                "number",
                true,
                'min="0.01" step="0.01"'
            );

            fields += inputField(
                "mileage",
                "Mileage (km)",
                item.mileage ?? "",
                "number",
                true,
                'min="0" step="1"'
            );

            fields += inputField(
                "gasStation", "Gas Station", item.gasStation
            );

            fields += checkboxField(
                "fullTank",
                "Full Tank",
                item.fullTank ?? true
            );

            fields += textareaField(
                "notes", "Notes", item.notes
            );

            break;

        case "reminder": {
            const types = [
                "INSURANCE",
                "TECHNICAL_INSPECTION",
                "OTHER"
            ];

            if (item.type && !types.includes(item.type)) {
                types.push(item.type);
            }

            fields += selectField(
                "type",
                "Reminder Type",
                typeOptions(types),
                item.type || "OTHER"
            );

            fields += inputField(
                "title", "Title", item.title, "text", true
            );

            fields += inputField(
                "dueDate",
                "Due Date",
                item.dueDate || today(),
                "date",
                true
            );

            fields += inputField(
                "dueMileage",
                "Due Mileage (km)",
                item.dueMileage ?? "",
                "number",
                false,
                'min="0" step="1"'
            );

            fields += textareaField(
                "description", "Description", item.description
            );

            break;
        }
    }

    state.form = { kind, id };

    $("modal-title").textContent =
        `${record ? "Edit" : "Add"} ${names[kind]}`;

    $("modal-fields").innerHTML = fields;

    $("form-error").hidden = true;

    $("modal-submit").textContent = "Save";
    $("modal-submit").disabled = false;

    if (!$("form-modal").open) {
        $("form-modal").showModal();
    }

    const carSelect = $("field-carId");

    if (carSelect && $("field-mileage")) {
        const updateMileage = () => {
            const car = state.cars.find(
                item => String(item.id) === carSelect.value
            );

            if (car) {
                $("field-mileage").value = car.mileage;
            }
        };

        carSelect.addEventListener("change", updateMileage);

        if (carSelect.value) {
            updateMileage();
        }
    }
}

function closeForm() {
    $("form-modal").close();
    state.form = null;
}

async function submitForm(event) {
    event.preventDefault();

    if (!state.form) {
        return;
    }

    const { kind, id } = state.form;

    const formData = new FormData(event.target);

    const data = Object.fromEntries(formData.entries());

    const numericFields = [
        "manufacturingYear",
        "mileage",
        "cost",
        "liters",
        "pricePerLiter",
        "dueMileage"
    ];

    numericFields.forEach(field => {
        if (field in data) {
            data[field] = data[field] === ""
                ? null
                : Number(data[field]);
        }
    });

    if (kind === "fuel") {
        data.fullTank = formData.has("fullTank");
    }

    if (kind === "reminder" && id === null) {
        data.completed = false;
    }

    const carId = data.carId;

    delete data.carId;

    const endpoints = {
        car: "/cars",
        maintenance: "/maintenance",
        fuel: "/fuel",
        reminder: "/reminders"
    };

    let path = endpoints[kind];

    if (id !== null) {
        path += `/${id}`;
    } else if (kind !== "car") {
        path += `/car/${carId}`;
    }

    $("modal-submit").disabled = true;
    $("modal-submit").textContent = "Saving...";
    $("form-error").hidden = true;

    try {
        await request(
            path,
            id !== null ? "PUT" : "POST",
            data
        );

        closeForm();

        toast(
            id !== null
                ? "Record updated successfully."
                : "Record added successfully."
        );

        await loadData();

    } catch (error) {
        $("form-error").textContent = error.message;
        $("form-error").hidden = false;

    } finally {
        $("modal-submit").disabled = false;
        $("modal-submit").textContent = "Save";
    }
}

async function deleteRecord(kind, id) {
    const endpoints = {
        car: "/cars",
        maintenance: "/maintenance",
        fuel: "/fuel",
        reminder: "/reminders"
    };

    const message = kind === "car"
        ? "Delete this vehicle and all its maintenance, fuel and reminder records?"
        : "Are you sure you want to delete this record?";

    if (!window.confirm(message)) {
        return;
    }

    try {
        await request(`${endpoints[kind]}/${id}`, "DELETE");

        toast("Record deleted successfully.");

        await loadData();

    } catch (error) {
        toast(error.message, "error");
    }
}

async function changeReminderStatus(id, action) {
    try {
        await request(`/reminders/${id}/${action}`, "PATCH");

        toast(
            action === "complete"
                ? "Reminder completed."
                : "Reminder reopened."
        );

        await loadData();

    } catch (error) {
        toast(error.message, "error");
    }
}

async function handleAction(action, id) {
    if (action === "view-tree") {
        $("tree-car-filter").value = String(id);

        await navigate("tree");

        return;
    }

    if (action === "complete-reminder") {
        await changeReminderStatus(id, "complete");
        return;
    }

    if (action === "reopen-reminder") {
        await changeReminderStatus(id, "reopen");
        return;
    }

    const [operation, kind] = action.split("-");

    if (operation === "add") {
        openForm(kind);
    }

    if (operation === "edit") {
        openForm(kind, id);
    }

    if (operation === "delete") {
        await deleteRecord(kind, id);
    }
}

function bindEvents() {
    document.addEventListener("click", async event => {
        const navigation = event.target.closest("[data-page]");

        if (navigation) {
            await navigate(navigation.dataset.page);
            return;
        }

        const link = event.target.closest("[data-go]");

        if (link) {
            await navigate(link.dataset.go);
            return;
        }

        const button = event.target.closest("[data-action]");

        if (button) {
            try {
                await handleAction(
                    button.dataset.action,
                    button.dataset.id
                        ? Number(button.dataset.id)
                        : null
                );
            } catch (error) {
                toast(error.message, "error");
            }
        }
    });

    $("car-search").addEventListener("input", renderCars);

    $("maintenance-car-filter")
        .addEventListener("change", renderMaintenance);

    $("maintenance-type-filter")
        .addEventListener("change", renderMaintenance);

    $("fuel-car-filter").addEventListener("change", async () => {
        try {
            await renderFuel();
        } catch (error) {
            toast(error.message, "error");
        }
    });

    $("reminder-car-filter")
        .addEventListener("change", renderReminders);

    $("reminder-status-filter")
        .addEventListener("change", renderReminders);

    $("tree-car-filter").addEventListener("change", async () => {
        try {
            await renderTree();
        } catch (error) {
            toast(error.message, "error");
        }
    });

    $("expand-tree").addEventListener("click", () => {
        document.querySelectorAll("#tree-container details")
            .forEach(element => element.open = true);
    });

    $("collapse-tree").addEventListener("click", () => {
        document.querySelectorAll("#tree-container details")
            .forEach(element => element.open = false);
    });

    $("modal-close").addEventListener("click", closeForm);

    $("modal-cancel").addEventListener("click", closeForm);

    $("entity-form").addEventListener("submit", submitForm);

    $("form-modal").addEventListener("close", () => {
        state.form = null;
    });

    $("form-modal").addEventListener("click", event => {
        if (event.target === $("form-modal")) {
            closeForm();
        }
    });

    $("menu-toggle").addEventListener("click", () => {
        $("sidebar").classList.toggle("open");
    });

    $("refresh-button").addEventListener("click", loadData);
}

document.addEventListener("DOMContentLoaded", async () => {
    $("current-date").textContent =
        new Date().toLocaleDateString("en-GB", {
            weekday: "long",
            day: "numeric",
            month: "long",
            year: "numeric"
        });

    bindEvents();

    await loadData();
});
