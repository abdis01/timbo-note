# Timbo AI Worker

A tiny Cloudflare Worker that proxies AI requests to Groq. The Groq API key is
stored as an encrypted Cloudflare secret and never appears in the app or repo.

## Deploy from the Cloudflare dashboard

1. Open <https://dash.cloudflare.com> → **Workers & Pages** → **timbo-ai**.
2. Click **Edit code**, replace everything with the contents of `worker.js`, and **Deploy**.
3. Go to **Settings** → **Variables and Secrets** → **Add**.
4. Name: `GROQ_API_KEY`, value: your `gsk_...` key, then **Encrypt** and save.
5. Open the Worker URL; it should return `Timbo AI proxy is running`.

## Deploy with Wrangler (optional)

```bash
cd worker
npx wrangler deploy
npx wrangler secret put GROQ_API_KEY
```

## Endpoint

The Android app calls `POST /v1/chat/completions`. The Worker forwards the request
to `https://api.groq.com/openai/v1/chat/completions` with the secret key attached.
