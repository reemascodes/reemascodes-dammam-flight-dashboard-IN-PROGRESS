fetch('/api/dashboard')
    .then(response => response.json())
    .then(data => {
        console.log(data);
        document.getElementById('total').innerText = data.total;
        document.getElementById('delayed').innerText = data.delayed;
        document.getElementById('cancelled').innerText = data.cancelled;
        let tableBody = document.getElementById("departures-body")
        let rowsHTML = "";
        let destinationCounts = {};

        for (let i = 0; i < data.flights.length; i++) {
            let flight = data.flights[i];
            let dest = flight.destinationCode;
            destinationCounts[dest] = (destinationCounts[dest] || 0) + 1;
            let localTime = new Date(flight.scheduled).toLocaleTimeString('en-GB', {
                timeZone: 'Asia/Riyadh',
                hour: '2-digit',
                minute: '2-digit',
                hour12: false
            });
            let statusClass = "ontime";
            let statusText = "On time";
            if (flight.status === "cancelled") {
                statusClass = "cancelled";
                statusText = "Cancelled";
            } else if (flight.delay > 0) {
                statusClass = "delayed";
                statusText = "Delayed";
            }
        rowsHTML += `
                <tr>
                    <td>${flight.flightNumber}</td>
                    <td>${flight.airline}</td>
                    <td>${flight.originCode}</td>
                    <td>${flight.destinationName} (${dest})</td>
                    <td>${localTime}</td>
                    <td>${flight.delay != null ? flight.delay + " min" : "-"}</td>
                    <td><span class="pill ${statusClass}">${statusText}</span></td>
                    <td>${flight.gate || "-"}</td>
                </tr>
                 `;

    }tableBody.innerHTML = rowsHTML;
        drawActivity(data.flights);
     drawBars("destination-bars" , destinationCounts, "dest");
    })
    .catch(error => console.error('Error', error));

function drawBars(boxId, counts, colorClass) {
    let box = document.getElementById(boxId);
    let barsHTML = "";
    let max = 1;
    for (let name in counts) {
        if (counts[name] > max) {
            max = counts[name];
        }
    }
    for (let name in counts) {
        let count = counts[name];
        let percent = (count / max) * 100;

        barsHTML += `
            <div class="bar-row">
                <span class="bar-label">${name}</span>
                <div class="bar-track">
                    <div class="bar-fill ${colorClass}" style="width: ${percent}%"></div>
                </div>
                <span class="bar-count">${count}</span>
            </div>
        `;
    }
    box.innerHTML = barsHTML;
}

function drawActivity(flights) {
    let counts = [];
    for (let h = 0; h < 24; h++) {
        counts.push(0);
    }

    for (let i = 0; i < flights.length; i++) {
        let hour = parseInt(new Date(flights[i].scheduled).toLocaleTimeString('en-GB', {
            timeZone: 'Asia/Riyadh',
            hour: '2-digit',
            hourCycle: 'h23'
        }), 10);
        counts[hour] = counts[hour] + 1;
    }

    let max = 1;
    for (let h = 0; h < 24; h++) {
        if (counts[h] > max) {
            max = counts[h];
        }
    }

    let points = "";
    for (let h = 0; h < 24; h++) {
        let x = (h / 24) * 1000;
        let y = 190 - (counts[h] / max) * 170;
        points += x + "," + y + " ";
    }
    let lastX = (23 / 24) * 1000;
    let area = "0,200 " + points + lastX + ",200";

    document.getElementById("activity-chart").innerHTML = `
        <svg viewBox="0 0 1000 200" preserveAspectRatio="none" class="activitysvg" role="img" aria-label="Departures per hour">
            <polygon points="${area}" fill="#67ff9b" fill-opacity="0.15"/>
            <polyline points="${points}" fill="none" stroke="#67ff9b" stroke-width="3" vector-effect="non-scaling-stroke"/>
        </svg>
    `;
}