const BASE_URL = "http://localhost:8080";

async function parseResponse(response) {
  const body = await response.json().catch(() => null);
  if (!response.ok) {
    const message = body?.message || `Request failed with status ${response.status}`;
    throw new Error(message);
  }
  return body;
}

export async function shortenUrl(url) {
  const response = await fetch(`${BASE_URL}/api/shorten`, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify({ url }),
  });
  return parseResponse(response);
}

export async function getUrlMetadata(shortCode) {
  const response = await fetch(`${BASE_URL}/api/urls/${encodeURIComponent(shortCode)}`);
  return parseResponse(response);
}
