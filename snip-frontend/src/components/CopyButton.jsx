import React, { useState } from 'react'

function CopyButton({ text }) {
    const [copied, setCopied] = useState(false);
    async function handleCopy() {
        try {
            await navigator.clipboard.writeText(text);
            setCopied(true);
            setTimeout(() => setCopied(false), 2000);
        } catch {
            window.prompt('Copy this link:', text);
        }
    }
    return (
        <button type="button" onClick={handleCopy}>
            {copied ? 'Copied!' : 'Copy'}
        </button>
    )
}

export default CopyButton