import { useState } from "react";
import { shortenUrl } from "../api/urls";
import { saveRecentLink } from "../utils/recentLinks";
import { SHORT_LINK_PREFIX } from "../config";
import ResultCard from "./ResultCard";
import "./ShortenForm.css";

function ShortenForm({ onCreated }) {
    const [loading, setLoading] = useState(false);
    const [error, setError] = useState("");
    const [longUrl, setLongUrl] = useState("");
    const [result, setResult] = useState(null);
    const [alias, setAlias] = useState("");
    const [expiresAt, setExpiresAt] = useState("");

    async function handleSubmit(e) {
        e.preventDefault();

        setError("");
        setResult(null);

        if (expiresAt && new Date(expiresAt) <= new Date()) {
            setError("Expiry date must be in the future.");
            return;
        }

        setLoading(true);

        try {
            const data = await shortenUrl(longUrl, alias.trim(), expiresAt);
            setResult(data);
            saveRecentLink(data);
            onCreated?.();
        } catch (err) {
            setError(err.message || "Something went wrong.");
        } finally {
            setLoading(false);
        }
    }

    return (
        <>
            <section className="shorten-card">
                <h2>Create a short link</h2>

                <form onSubmit={handleSubmit} className="shorten-form">
                    <div className="field">
                        <label htmlFor="longUrl">Destination URL *</label>
                        <input
                            id="longUrl"
                            className="input"
                            type="url"
                            placeholder="https://docs.example.com/guide"
                            value={longUrl}
                            onChange={(e) => setLongUrl(e.target.value)}
                            maxLength={5000}
                            required
                        />
                        <span className="field__hint">
                            Must start with http:// or https:// (max 5,000 characters)
                        </span>
                    </div>

                    <div className="field">
                        <label htmlFor="alias">Custom alias (optional)</label>
                        <div className="alias-row">
                            <span>{SHORT_LINK_PREFIX}</span>
                            <input
                                id="alias"
                                className="input"
                                type="text"
                                placeholder="v2-docs"
                                value={alias}
                                onChange={(e) => setAlias(e.target.value)}
                                pattern="[A-Za-z0-9_\-]{3,20}"
                                title="3-20 letters, numbers, - or _"
                            />
                        </div>
                        <span className="field__hint">
                            3–20 letters, numbers, - or _
                        </span>
                    </div>

                    <div className="field">
                        <label htmlFor="expiresAt">Expires at (optional)</label>
                        <input
                            id="expiresAt"
                            className="input"
                            type="datetime-local"
                            value={expiresAt}
                            onChange={(e) => setExpiresAt(e.target.value)}
                        />
                        <span className="field__hint">Future date &amp; time only</span>
                    </div>

                    <div className="shorten-form__footer">
                        <span className="field__hint">Rate limit: 10 links / min</span>
                        <button className="btn" type="submit" disabled={loading}>
                            {loading ? "Shortening..." : "Shorten URL"}
                        </button>
                    </div>
                </form>
            </section>

            {error && <p className="error">{error}</p>}

            {result && <ResultCard result={result} />}
        </>
    );
}

export default ShortenForm;