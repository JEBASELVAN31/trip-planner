const backendBase = localStorage.getItem('backendBase') || 'http://localhost:8080';

const tripForm = document.getElementById('trip-form');
const tripList = document.getElementById('trip-list');
const locationOut = document.getElementById('location-out');
const weatherOut = document.getElementById('weather-out');
const placesOut = document.getElementById('places-out');

async function fetchJSON(url, options) {
  const res = await fetch(url, options);
  if (!res.ok) throw new Error(`Request failed: ${res.status}`);
  return res.json();
}

async function loadTrips() {
  const trips = await fetchJSON(`${backendBase}/api/trips`);
  tripList.innerHTML = '';
  trips.forEach(trip => {
    const li = document.createElement('li');
    li.innerHTML = `<strong>${trip.title}</strong> — ${trip.destination}<br/>${trip.startDate} → ${trip.endDate}`;
    tripList.appendChild(li);
  });
}

tripForm.addEventListener('submit', async (e) => {
  e.preventDefault();
  const payload = {
    title: document.getElementById('title').value,
    destination: document.getElementById('destination').value,
    startDate: document.getElementById('start').value,
    endDate: document.getElementById('end').value,
    notes: document.getElementById('notes').value,
  };
  await fetchJSON(`${backendBase}/api/trips`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(payload)
  });
  await loadTrips();
});

document.getElementById('locate').addEventListener('click', async () => {
  const q = document.getElementById('destination').value;
  if (!q) return;
  try {
    const data = await fetchJSON(`${backendBase}/api/geocode?q=${encodeURIComponent(q)}`);
    locationOut.textContent = JSON.stringify(data, null, 2);
    if (Array.isArray(data) && data.length) {
      const first = data[0];
      const lat = first.lat || (first.geometry && first.geometry.lat);
      const lon = first.lon || (first.geometry && first.geometry.lng);
      locationOut.dataset.lat = lat;
      locationOut.dataset.lon = lon;
    }
  } catch (e) {
    locationOut.textContent = e.message;
  }
});

document.getElementById('weather').addEventListener('click', async () => {
  const lat = locationOut.dataset.lat;
  const lon = locationOut.dataset.lon;
  if (!lat || !lon) { weatherOut.textContent = 'Run location lookup first.'; return; }
  try {
    const data = await fetchJSON(`${backendBase}/api/weather?lat=${lat}&lon=${lon}`);
    weatherOut.textContent = JSON.stringify(data, null, 2);
  } catch (e) {
    weatherOut.textContent = e.message;
  }
});

document.getElementById('places').addEventListener('click', async () => {
  const lat = locationOut.dataset.lat;
  const lon = locationOut.dataset.lon;
  if (!lat || !lon) { placesOut.textContent = 'Run location lookup first.'; return; }
  try {
    const data = await fetchJSON(`${backendBase}/api/places?lat=${lat}&lon=${lon}&radius=2000`);
    placesOut.textContent = JSON.stringify(data, null, 2);
  } catch (e) {
    placesOut.textContent = e.message;
  }
});

loadTrips().catch(() => {});


