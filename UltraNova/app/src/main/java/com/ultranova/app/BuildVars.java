package com.ultranova.app;

/** Приложение работает через прокси UltraNova, ключ базы подставляет сервер. Доступ ограничивают правила базы. Секретные ключи сюда не добавляйте. */
public final class BuildVars {
    public static final String SUPABASE_URL = "https://ultranova.nova-nv.top/api";
    public static final String SUPABASE_PUBLISHABLE_KEY = "public";
    private BuildVars() {}
}
