export class ApiError extends Error {
  constructor(status, problem) {
    super(problem?.detail || "Не удалось выполнить запрос");
    this.status = status;
    this.code = problem?.code;
  }
}

export async function api(path, { token, body, signal } = {}) {
  const headers = { Accept: "application/json" };
  // The free ngrok warning can replace even API responses with HTML/text.
  if (/\.ngrok(?:-free)?\.(?:app|dev|io)$/i.test(window.location.hostname)) {
    headers["ngrok-skip-browser-warning"] = "true";
  }
  if (token) headers.Authorization = `Bearer ${token}`;
  if (body !== undefined) headers["Content-Type"] = "application/json";
  let response;
  try {
    response = await fetch(path, {
      method: body === undefined ? "GET" : "POST",
      headers,
      body: body === undefined ? undefined : JSON.stringify(body),
      credentials: "same-origin",
      cache: "no-store",
      signal,
    });
  } catch (error) {
    if (error.name === "AbortError") throw error;
    throw new Error(
      "Не удаётся связаться с сервером. Проверьте соединение и попробуйте ещё раз.",
    );
  }
  const data = await response.json().catch(() => null);
  if (!response.ok) throw new ApiError(response.status, data);
  if (!data) throw new Error("Сервер временно недоступен. Попробуйте ещё раз.");
  return data;
}

const storageKey = "sanatorium.session";
let memorySession = null;

export function readSession() {
  try {
    const saved = sessionStorage.getItem(storageKey);
    if (saved) return JSON.parse(saved);
  } catch {
    /* Memory session remains usable when browser storage is disabled. */
  }
  return memorySession;
}

export function writeSession(data) {
  memorySession = {
    token: data.accessToken,
    expiresAt: Date.now() + data.expiresIn * 1000,
  };
  try {
    sessionStorage.setItem(storageKey, JSON.stringify(memorySession));
  } catch {
    /* Use memory. */
  }
  return memorySession;
}

export function clearSession() {
  memorySession = null;
  try {
    sessionStorage.removeItem(storageKey);
  } catch {
    /* Nothing to remove. */
  }
}
