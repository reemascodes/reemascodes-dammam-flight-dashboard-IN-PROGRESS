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
        rowsHTML += `
                <tr>
                    <td>${flight.flightNumber}</td>
                    <td>${flight.airline}</td>
                    <td>${flight.originCode}</td>
                    <td>${flight.destinationName} (${dest})</td>
                    <td>${localTime}</td>
                    <td>${flight.delay} min</td>
                    <td>${flight.status}</td>
                    <td>${flight.gate || "-"}</td>
                </tr>
            `;
    }tableBody.innerHTML = rowsHTML;
    drawBars("airline-bars" , data.perline, "");
     drawBars("destination-bars" , destinationCounts, "dest");
    })
    .catch(error => console.error('Error fetching user:', error));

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