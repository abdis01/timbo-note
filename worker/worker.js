export default {
  async fetch(request, env) {
    if (!env.GROQ_API_KEY) {
      return new Response("Missing GROQ_API_KEY secret", { status: 500 });
    }

    const url = new URL(request.url);

    if (url.pathname === "/") {
      return new Response("Timbo AI proxy is running", { status: 200 });
    }

    // Only allow the one endpoint the app needs, so this does not become an
    // open relay for the whole provider API.
    if (url.pathname !== "/v1/chat/completions") {
      return new Response("Not found", { status: 404 });
    }
    if (request.method !== "POST") {
      return new Response("Method not allowed", { status: 405 });
    }

    const groqUrl = `https://api.groq.com/openai${url.pathname}${url.search}`;
    const headers = new Headers(request.headers);
    headers.set("Authorization", `Bearer ${env.GROQ_API_KEY}`);
    headers.set("Host", "api.groq.com");

    const groqRequest = new Request(groqUrl, {
      method: request.method,
      headers,
      body: request.method === "GET" || request.method === "HEAD" ? undefined : request.body,
    });

    return fetch(groqRequest);
  },
};
