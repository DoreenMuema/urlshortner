import { useState } from "react";
import { shortenUrl, getUrlMetadata } from "./api";
import "./App.css";

function App() {
  const [longUrl, setLongUrl] = useState("");
  const [shortenError, setShortenError] = useState(null);
  const [history, setHistory] = useState([]);

  const [lookupCode, setLookupCode] = useState("");
  const [lookupResult, setLookupResult] = useState(null);
  const [lookupError, setLookupError] = useState(null);

  async function handleShorten(e) {
    e.preventDefault();
    setShortenError(null);
    try {
      const result = await shortenUrl(longUrl);
      setHistory((prev) => [result, ...prev]);
      setLongUrl("");
    } catch (err) {
      setShortenError(err.message);
    }
  }

  async function handleLookup(e) {
    e.preventDefault();
    setLookupError(null);
    setLookupResult(null);
    try {
      const result = await getUrlMetadata(lookupCode.trim());
      setLookupResult(result);
    } catch (err) {
      setLookupError(err.message);
    }
  }

  return (
    <div className="app">
      <h1>URL Shortener</h1>

      <section className="card">
        <h2>Shorten a URL</h2>
        <form onSubmit={handleShorten}>
          <input
            type="text"
            placeholder="https://example.com/some/long/path"
            value={longUrl}
            onChange={(e) => setLongUrl(e.target.value)}
          />
          <button type="submit">Shorten</button>
        </form>
        {shortenError && <p className="error">{shortenError}</p>}
      </section>

      {history.length > 0 && (
        <section className="card">
          <h2>Your shortened links</h2>
          <ul className="history">
            {history.map((item) => (
              <li key={item.shortCode}>
                <a href={item.shortUrl} target="_blank" rel="noreferrer">
                  {item.shortUrl}
                </a>
                <span className="longUrl"> → {item.longUrl}</span>
              </li>
            ))}
          </ul>
        </section>
      )}

      <section className="card">
        <h2>Look up a short code</h2>
        <form onSubmit={handleLookup}>
          <input
            type="text"
            placeholder="e.g. ZgHHtQ"
            value={lookupCode}
            onChange={(e) => setLookupCode(e.target.value)}
          />
          <button type="submit">Look up</button>
        </form>
        {lookupError && <p className="error">{lookupError}</p>}
        {lookupResult && (
          <div className="lookupResult">
            <p>
              <strong>Short URL:</strong>{" "}
              <a href={lookupResult.shortUrl} target="_blank" rel="noreferrer">
                {lookupResult.shortUrl}
              </a>
            </p>
            <p><strong>Long URL:</strong> {lookupResult.longUrl}</p>
            <p><strong>Created at:</strong> {lookupResult.createdAt}</p>
          </div>
        )}
      </section>
    </div>
  );
}

export default App;
