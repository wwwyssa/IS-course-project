import { useEffect, useRef, useState } from "react";
import {
  api,
  ApiError,
  clearSession,
  readSession,
  writeSession,
} from "./api.js";
import TelegramLogin from "./TelegramLogin.jsx";

function Paw({ className = "", ...props }) {
  return (
    <svg
      className={className}
      viewBox="0 0 64 64"
      fill="currentColor"
      aria-hidden="true"
      {...props}
    >
      <ellipse cx="18" cy="22" rx="6" ry="8" transform="rotate(-24 18 22)" />
      <ellipse cx="33" cy="17" rx="6" ry="8" />
      <ellipse cx="47" cy="24" rx="6" ry="8" transform="rotate(24 47 24)" />
      <path d="M15 44c0-8 9-17 17-17s17 10 17 18c0 11-12 5-17 5s-17 5-17-6Z" />
    </svg>
  );
}

function Arrow({ className = "" }) {
  return (
    <svg
      className={className}
      viewBox="0 0 24 24"
      fill="none"
      stroke="currentColor"
      strokeWidth="1.7"
      aria-hidden="true"
    >
      <path
        d="M4 12h15m-6-6 6 6-6 6"
        strokeLinecap="round"
        strokeLinejoin="round"
      />
    </svg>
  );
}

function Shield() {
  return (
    <svg
      viewBox="0 0 24 24"
      fill="none"
      stroke="currentColor"
      strokeWidth="1.6"
      aria-hidden="true"
    >
      <path
        d="m12 3 7 3v6c0 4-7 8-7 8s-7-4-7-8V6l7-3Z"
        strokeLinejoin="round"
      />
      <path d="m9 11 2 2 4-4" strokeLinecap="round" strokeLinejoin="round" />
    </svg>
  );
}

function CareIllustration() {
  return (
    <div className="care-illustration" aria-hidden="true">
      <span className="illustration-orbit orbit-one" />
      <span className="illustration-orbit orbit-two" />
      <div className="illustration-arch">
        <svg viewBox="0 0 360 260" className="pets-art" fill="none">
          <ellipse
            cx="182"
            cy="235"
            rx="132"
            ry="13"
            fill="#bdceb7"
            opacity=".55"
          />
          <path
            d="M68 217c-18-15-23-44-11-62 7-10 18-7 17 4-1 18 7 28 20 29"
            stroke="#9b6b42"
            strokeWidth="15"
            strokeLinecap="round"
          />
          <path
            d="M92 232V140c0-36 19-64 50-64s52 28 52 64v92"
            fill="#c79562"
          />
          <path
            d="m101 87-9-50c0-9 5-13 12-6l27 34M158 65l24-34c7-8 13-4 12 6l-7 52"
            fill="#c79562"
          />
          <path d="m105 70-4-28 17 23m49 1 17-23-4 28" fill="#deb89a" />
          <path
            d="M117 231v-51c0-17 11-28 25-28s27 12 27 28v51"
            fill="#ebd8b8"
          />
          <path
            d="M114 110h4m49 0h4"
            stroke="#3c493c"
            strokeWidth="5"
            strokeLinecap="round"
          />
          <path d="m136 124 6 5 6-5" fill="#805746" />
          <path
            d="M142 129v8m0-1c-6 7-12 3-13 1m13-1c6 7 12 3 13 1"
            stroke="#805746"
            strokeWidth="2.5"
            strokeLinecap="round"
          />
          <path
            d="M105 128H86m20 9-18 5m88-14h20m-20 9 18 5"
            stroke="#805746"
            strokeWidth="2"
            strokeLinecap="round"
          />
          <path
            d="M183 232v-70c0-36 23-61 54-61s53 25 53 61v70"
            fill="#f4eee0"
          />
          <path
            d="M196 113c-6-16-21-19-28-3-7 17-1 53 12 53 11 0 14-22 16-31m83-19c6-16 21-19 28-3 7 17 1 53-12 53-11 0-14-22-16-31"
            fill="#a16f4a"
          />
          <path
            d="M212 140h3m45 0h3"
            stroke="#3c493c"
            strokeWidth="5"
            strokeLinecap="round"
          />
          <ellipse cx="238" cy="157" rx="10" ry="7" fill="#4c5141" />
          <path
            d="M238 163v7m0 0c-6 8-13 4-14 1m14-1c6 8 13 4 14 1"
            stroke="#4c5141"
            strokeWidth="2.5"
            strokeLinecap="round"
          />
          <path
            d="M205 189h66"
            stroke="#517363"
            strokeWidth="10"
            strokeLinecap="round"
          />
          <circle cx="238" cy="194" r="9" fill="#dfb66e" />
          <path
            d="M220 232v-24m37 24v-24"
            stroke="#d7cebb"
            strokeWidth="3"
            strokeLinecap="round"
          />
          <path
            d="M51 230c4-26 5-44-9-58m9 42c-21-4-25-14-26-24m25 11c15-9 18-17 16-26m241 55c-2-29 1-47 15-63m-14 46c20-5 25-15 25-26m-24 13c-15-8-17-16-15-25"
            stroke="#728d66"
            strokeWidth="5"
            strokeLinecap="round"
          />
        </svg>
      </div>
      <div className="care-note">
        <span className="care-note-dot" />
        <span>Забота в каждой детали</span>
        <Paw />
      </div>
      <span className="little-star star-one">✦</span>
      <span className="little-star star-two">✧</span>
    </div>
  );
}

function navigate(path) {
  if (window.location.pathname !== path)
    window.history.replaceState(null, "", path);
}

function friendlyError(error) {
  if (error instanceof ApiError) {
    if (error.status === 401)
      return "Подтверждение Telegram устарело или недействительно. Войдите через Telegram ещё раз.";
    if (error.status === 409)
      return "Этот email или телефон уже используется. Укажите другие контакты или войдите через связанный Telegram-аккаунт.";
    if (error.status === 400)
      return "Проверьте email и телефон. Не удалось сохранить введённые данные.";
    if (error.status === 503)
      return "Вход через Telegram временно недоступен. Попробуйте немного позже.";
    return "Не удалось завершить вход. Попробуйте ещё раз.";
  }
  return error.message || "Не удалось выполнить запрос. Попробуйте ещё раз.";
}

export default function App() {
  const [config, setConfig] = useState(null);
  const [configError, setConfigError] = useState(false);
  const [mode, setMode] = useState("login");
  const [proof, setProof] = useState(null);
  const [proofExpired, setProofExpired] = useState(false);
  const [email, setEmail] = useState("");
  const [phone, setPhone] = useState("");
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState("");
  const [user, setUser] = useState(null);
  const [session, setSession] = useState(null);
  const [restoring, setRestoring] = useState(true);
  const pending = useRef(false);
  const emailField = useRef(null);
  const heading = useRef(null);
  const proofRef = useRef(null);
  proofRef.current = proof;

  async function loadConfig(signal) {
    setConfigError(false);
    try {
      setConfig(await api("/api/auth/config", { signal }));
    } catch (failure) {
      if (failure.name !== "AbortError") setConfigError(true);
    }
  }

  useEffect(() => {
    const controller = new AbortController();
    loadConfig(controller.signal);
    const saved = readSession();
    if (
      !saved?.token ||
      !Number.isFinite(saved.expiresAt) ||
      saved.expiresAt <= Date.now()
    ) {
      clearSession();
      navigate("/");
      setRestoring(false);
      return () => controller.abort();
    }
    api("/api/auth/me", { token: saved.token, signal: controller.signal })
      .then((profile) => {
        setUser(profile);
        setSession(saved);
        navigate("/success");
      })
      .catch((failure) => {
        if (failure.name === "AbortError") return;
        clearSession();
        navigate("/");
        setError(
          failure instanceof ApiError && failure.status === 401
            ? "Сессия завершена. Войдите через Telegram ещё раз."
            : friendlyError(failure),
        );
      })
      .finally(() => {
        if (!controller.signal.aborted) setRestoring(false);
      });
    return () => controller.abort();
  }, []);

  useEffect(() => {
    if (!proof) return;
    emailField.current?.focus();
    const validUntil =
      Number(proof.auth_date) * 1000 +
      (config?.telegramMaxAgeSeconds || 300) * 1000;
    const timer = setTimeout(
      () => setProofExpired(true),
      Math.max(0, validUntil - Date.now()),
    );
    return () => clearTimeout(timer);
  }, [proof, config]);

  useEffect(() => {
    if (!session) return;
    const timer = setTimeout(
      () => {
        clearSession();
        setSession(null);
        setUser(null);
        navigate("/");
        setError("Сессия завершена. Войдите через Telegram ещё раз.");
      },
      Math.max(0, session.expiresAt - Date.now()),
    );
    return () => clearTimeout(timer);
  }, [session]);

  useEffect(() => {
    document.title = user
      ? "Вход выполнен — Тихие лапы"
      : "Тихие лапы — вход в личный кабинет";
    if (user) heading.current?.focus();
  }, [user]);

  async function authenticate(signedData, contacts) {
    if (pending.current) return;
    pending.current = true;
    setBusy(true);
    setError("");
    try {
      const data = await api("/api/auth/telegram", {
        body: { telegram: signedData, ...contacts },
      });
      const saved = writeSession(data);
      setUser(data.user);
      setSession(saved);
      setProof(null);
      setEmail("");
      setPhone("");
      navigate("/success");
    } catch (failure) {
      if (
        failure instanceof ApiError &&
        failure.status === 409 &&
        failure.code === "registration_required"
      ) {
        setProof(signedData);
        setProofExpired(false);
        setMode("register");
      } else {
        setError(friendlyError(failure));
        if (
          failure instanceof ApiError &&
          failure.status === 401 &&
          proofRef.current
        )
          setProofExpired(true);
      }
    } finally {
      pending.current = false;
      setBusy(false);
    }
  }

  function reconnect() {
    setProof(null);
    setProofExpired(false);
    setError("");
  }
  function logout() {
    clearSession();
    setUser(null);
    setSession(null);
    setProof(null);
    setError("");
    setMode("login");
    navigate("/");
  }

  return (
    <div className="app-shell">
      <header className="site-header">
        <a className="brand" href="/" aria-label="Тихие лапы — главная">
          <span className="brand-symbol">
            <Paw />
          </span>
          <span>
            тихие лапы
            <span className="brand-caption">САНАТОРИЙ ДЛЯ ЖИВОТНЫХ</span>
          </span>
        </a>
        <span className="header-note">
          <span className="status-dot" /> Место, где о них заботятся
        </span>
      </header>

      <main className={user ? "success-layout" : "auth-layout"}>
        {!user && (
          <section className="welcome-panel" aria-labelledby="welcome-title">
            <span className="eyebrow">
              <span /> БЛИЖЕ, ДАЖЕ КОГДА ВЫ НЕ РЯДОМ
            </span>
            <h1 id="welcome-title">
              Маленькие лапы.
              <br />
              Большая <em>забота.</em>
            </h1>
            <p className="welcome-description">
              Личное пространство для вас и вашего питомца.
              <br className="desktop-break" /> Чтобы быть спокойнее за тех, кого
              любите.
            </p>
            <CareIllustration />
            <div className="welcome-footer">
              <span className="heart-mark">♡</span>
              <p>
                Здесь каждый питомец —<br />
                <strong>часть нашей большой семьи.</strong>
              </p>
            </div>
          </section>
        )}

        <section
          className={`auth-card ${user ? "success-card" : ""}`}
          aria-label={user ? "Успешный вход" : "Вход и регистрация"}
        >
          {restoring ? (
            <div className="restore-state" role="status">
              <span className="spinner" />
              <p>Открываем ваш личный кабинет…</p>
            </div>
          ) : user ? (
            <>
              <div className="success-icon">
                <svg
                  viewBox="0 0 32 32"
                  fill="none"
                  stroke="currentColor"
                  strokeWidth="2.5"
                  aria-hidden="true"
                >
                  <path
                    d="m8 16 6 6 11-12"
                    strokeLinecap="round"
                    strokeLinejoin="round"
                  />
                </svg>
              </div>
              <span className="eyebrow success-eyebrow">ВЫ ДОМА</span>
              <h1 ref={heading} tabIndex="-1">
                Вход выполнен
              </h1>
              <p className="success-greeting">
                Рады видеть вас, <strong>{user.fullName}</strong>.
              </p>
              <p className="success-description">
                Вы успешно вошли через Telegram.
                <br />
                Ваш аккаунт готов к работе.
              </p>
              <div className="identity-card">
                <span className="avatar">
                  {user.fullName?.trim().slice(0, 1).toLocaleUpperCase("ru") ||
                    "✓"}
                </span>
                <div>
                  <strong>{user.fullName}</strong>
                  <span>{user.email}</span>
                </div>
                <span
                  className="identity-check"
                  aria-label="Аккаунт подтверждён"
                >
                  ✓
                </span>
              </div>
              <button
                type="button"
                className="secondary-button logout-button"
                onClick={logout}
              >
                Выйти из аккаунта
                <Arrow />
              </button>
              <div className="success-bottom">
                <Paw />
                <span>Спасибо, что доверяете нам заботу.</span>
              </div>
            </>
          ) : (
            <>
              <div className="card-topline">
                <span className="small-paw">
                  <Paw />
                </span>
                <span>ВАШ ЛИЧНЫЙ КАБИНЕТ</span>
              </div>
              <div
                className="auth-tabs"
                role="tablist"
                aria-label="Выберите вход или регистрацию"
              >
                <button
                  type="button"
                  role="tab"
                  aria-selected={mode === "login"}
                  disabled={busy}
                  className={mode === "login" ? "active" : ""}
                  onClick={() => {
                    setMode("login");
                    reconnect();
                  }}
                >
                  Войти
                </button>
                <button
                  type="button"
                  role="tab"
                  aria-selected={mode === "register"}
                  disabled={busy}
                  className={mode === "register" ? "active" : ""}
                  onClick={() => {
                    setMode("register");
                    setError("");
                  }}
                >
                  Создать аккаунт
                </button>
              </div>
              <h2>
                {proof
                  ? "Давайте познакомимся"
                  : mode === "login"
                    ? "С возвращением!"
                    : "Рады знакомству!"}
              </h2>
              <p className="card-description">
                {proof
                  ? "Telegram уже подтверждён. Осталось добавить контакты, чтобы мы могли быть на связи."
                  : mode === "login"
                    ? "Войдите через Telegram, чтобы продолжить заботиться о своём питомце."
                    : "Подтвердите аккаунт Telegram. Затем мы попросим ваши контактные данные."}
              </p>

              {error && (
                <div className="error-message" role="alert">
                  <span aria-hidden="true">!</span>
                  <p>{error}</p>
                </div>
              )}

              {proof ? (
                <>
                  <div className="telegram-confirmed">
                    <span className="confirmed-icon">✓</span>
                    <div>
                      <strong>Telegram подтверждён</strong>
                      <span>
                        {[proof.first_name, proof.last_name]
                          .filter(Boolean)
                          .join(" ")}
                      </span>
                    </div>
                  </div>
                  {proofExpired ? (
                    <div className="expired-panel" role="alert">
                      <p>
                        Время подтверждения истекло. Подтвердите Telegram ещё
                        раз — введённые контакты сохранятся.
                      </p>
                      <button className="primary-button" onClick={reconnect}>
                        Подтвердить снова
                        <Arrow />
                      </button>
                    </div>
                  ) : (
                    <form
                      onSubmit={(event) => {
                        event.preventDefault();
                        if (!busy)
                          authenticate(proof, {
                            email: email.trim(),
                            phone: phone.trim(),
                          });
                      }}
                    >
                      <label className="field-label" htmlFor="email">
                        Электронная почта
                      </label>
                      <input
                        ref={emailField}
                        id="email"
                        name="email"
                        type="email"
                        autoComplete="email"
                        required
                        maxLength="255"
                        placeholder="you@example.ru"
                        value={email}
                        onChange={(event) => setEmail(event.target.value)}
                        disabled={busy}
                      />
                      <label className="field-label" htmlFor="phone">
                        Номер телефона
                      </label>
                      <input
                        id="phone"
                        name="phone"
                        type="tel"
                        autoComplete="tel"
                        required
                        maxLength="50"
                        pattern=".*\S.*"
                        placeholder="+7 999 123-45-67"
                        value={phone}
                        onChange={(event) => setPhone(event.target.value)}
                        disabled={busy}
                      />
                      <p className="field-hint">
                        Контакты нужны персоналу для связи с вами.
                      </p>
                      <button
                        className="primary-button"
                        type="submit"
                        disabled={busy}
                      >
                        {busy ? (
                          <>
                            <span className="spinner" /> Создаём аккаунт…
                          </>
                        ) : (
                          <>
                            Создать аккаунт
                            <Arrow />
                          </>
                        )}
                      </button>
                    </form>
                  )}
                  {!busy && !proofExpired && (
                    <button
                      className="text-button change-account"
                      onClick={reconnect}
                    >
                      Выбрать другой Telegram-аккаунт
                    </button>
                  )}
                </>
              ) : (
                <div className="telegram-section">
                  {configError ? (
                    <div className="widget-error" role="alert">
                      <p>
                        Не удалось загрузить вход. Проверьте соединение и
                        попробуйте ещё раз.
                      </p>
                      <button
                        className="secondary-button"
                        onClick={() => loadConfig()}
                      >
                        Повторить
                        <Arrow />
                      </button>
                    </div>
                  ) : !config ? (
                    <div className="widget-loading" role="status">
                      <span className="spinner" /> Загружаем Telegram…
                    </div>
                  ) : !config.telegramConfigured ? (
                    <div className="widget-error" role="alert">
                      <p>
                        Вход через Telegram временно недоступен. Пожалуйста,
                        попробуйте позже.
                      </p>
                      <button
                        className="text-button"
                        onClick={() => loadConfig()}
                      >
                        Проверить ещё раз
                      </button>
                    </div>
                  ) : (
                    <TelegramLogin
                      username={config.telegramBotUsername}
                      disabled={busy}
                      onAuth={(signedData) => authenticate(signedData)}
                    />
                  )}
                  <p className="telegram-caption">
                    Подтвердите вход в Telegram.
                    <br />
                    Придумывать и запоминать пароль не нужно.
                  </p>
                </div>
              )}

              <div className="trust-note">
                <Shield />
                <p>
                  Ваши данные под защитой.
                  <br />
                  Доступ к информации о питомце есть только у вас и персонала
                  санатория.
                </p>
              </div>
              <p className="card-bottom-note">
                {proof
                  ? "Последний шаг — и мы познакомимся поближе."
                  : mode === "login"
                    ? "Впервые у нас? Выберите «Создать аккаунт»."
                    : "Уже знакомы? Переключитесь на вкладку «Войти»."}
              </p>
            </>
          )}
        </section>
      </main>

      <footer className="site-footer">
        <span>© {new Date().getFullYear()} Тихие лапы</span>
        <span>
          С заботой о питомцах и их людях{" "}
          <span className="footer-heart">♡</span>
        </span>
      </footer>
    </div>
  );
}
