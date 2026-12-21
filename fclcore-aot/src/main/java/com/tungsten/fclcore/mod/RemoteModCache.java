package com.tungsten.fclcore.mod;
import java.lang.reflect.Type;
import java.util.concurrent.Callable;
import java.util.concurrent.ConcurrentHashMap;

public final class RemoteModCache {
    public static final RemoteModCache INSTANCE = new RemoteModCache();
    public static final long TTL_PERMANENT = 0L;
    public static final long TTL_DETAIL = 24L * 60L * 60L * 1000L;
    public static final long TTL_VERSIONS = 10L * 60L * 1000L;
    public static final long TTL_CATEGORIES = 7L * 24L * 60L * 60L * 1000L;

    private static final ConcurrentHashMap<String, Object> CACHE = new ConcurrentHashMap<>();

    @SuppressWarnings("unchecked")
    public <T> T getOrFetch(String key, long ttlMillis, Type type, Callable<T> fetcher) throws Exception {
        Object cached = CACHE.get(key);
        if (cached != null) return (T) cached;
        T result = fetcher.call();
        if (result != null) CACHE.put(key, result);
        return result;
    }

    public void clear() {
        CACHE.clear();
    }
}
