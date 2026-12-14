import { useEffect, useRef, useState } from "react";

export default function TelegramLogin({ username, onAuth, disabled }) {
  const host = useRef(null);
  const callback = useRef(onAuth);
  const disabledRef = useRef(disabled);
  const [failed, setFailed] = useState(false);
  const [loading, setLoading] = useState(true);
  const [attempt, setAttempt] = useState(0);
  callback.current = onAuth;
  disabledRef.current = disabled;

  useEffect(() => {
    const target = host.current;
    if (!target || !username) return;
    setFailed(false);
    setLoading(true);
    const timer = setTimeout(() => setFailed(true), 15000);
    const name = `sanatoriumTelegram_${Math.random().toString(36).slice(2)}`;
    window[name] = (user) => {
      if (disabledRef.current) return;
      const signedData = Object.fromEntries(
        Object.entries(user).map(([key, value]) => [key, String(value)]),
      );
      callback.current(signedData);
    };
    const script = document.createElement("script");
    script.src = "https://telegram.org/js/telegram-widget.js?22";
    script.async = true;
    script.dataset.telegramLogin = username;
    script.dataset.size = "large";
    script.dataset.radius = "12";
    script.dataset.userpic = "false";
    script.dataset.onauth = `${name}(user)`;
    script.onload = () => {
      const frame = target.querySelector("iframe");
      if (!frame) {
        clearTimeout(timer);
        setFailed(true);
        return;
      }
      frame.title = "Войти через Telegram";
      frame.addEventListener(
        "load",
        () => {
          clearTimeout(timer);
          setLoading(false);
        },
        { once: true },
      );
    };
    script.onerror = () => {
      clearTimeout(timer);
      setFailed(true);
    };
    target.replaceChildren(script);
    return () => {
      delete window[name];
      clearTimeout(timer);
      target.replaceChildren();
    };
  }, [username, attempt]);

  if (failed) {
    return (
      <div className="widget-error" role="alert">
        <p>
          Не удалось загрузить кнопку Telegram. Проверьте соединение и
          попробуйте ещё раз.
        </p>
        <button
          className="text-button"
          onClick={() => {
            setFailed(false);
            setAttempt((value) => value + 1);
          }}
        >
          Повторить загрузку
        </button>
      </div>
    );
  }

  return (
    <div
      className={`telegram-widget ${disabled ? "is-disabled" : ""}`}
      aria-busy={disabled || loading}
    >
      <div ref={host} className="telegram-widget-host" />
      {(disabled || loading) && (
        <div className="widget-busy">
          <span className="spinner" />{" "}
          {disabled ? "Проверяем вход…" : "Загружаем Telegram…"}
        </div>
      )}
    </div>
  );
}
