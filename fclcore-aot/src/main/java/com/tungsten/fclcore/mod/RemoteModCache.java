package com.tungsten.fclcore.mod;

import java.io.IOException;
import java.lang.reflect.Type;
import java.util.concurrent.Callable;
import java.util.concurrent.ConcurrentHashMap;

public final class RemoteModCache {
    public static final RemoteModCache INSTANCE = new RemoteModCache();
    public static final long TTL_PERMANENT = 0L;
    public static final long TTL_DETAIL = 24L * 60L * 60L * 1000L;
    public static final long TTL_VERSIONS = 10L * 60L * 1000L;
    public static final long TTL_CATEGORIES = 7L * 24L * 60L * 60L * 1000L;

    private static final Object NULL_SENTINEL = new Object();
    private static final ConcurrentHashMap<String, Object> CACHE = new ConcurrentHashMap<>();

    public static final class CachedValue<T> {
        public final T value;

        public CachedValue(T value) {
            this.value = value;
        }

        public T getValue() {
            return value;
        }
    }

    @SuppressWarnings("unchecked")
    public static <T> T getOrFetch(String key, long ttlMillis, Type type, Callable<T> fetcher) throws IOException {
        Object cached = CACHE.get(key);
        if (cached != null) {
            return cached == NULL_SENTINEL ? null : (T) cached;
        }
        try {
            T result = fetcher.call();
            CACHE.put(key, result != null ? result : NULL_SENTINEL);
            return result;
        } catch (IOException e) {
            throw e;
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            throw new IOException(e);
        }
    }

    @SuppressWarnings("unchecked")
    public static <T> CachedValue<T> getCached(String key, Type type) {
        Object cached = CACHE.get(key);
        if (cached == null) return null;
        return new CachedValue<>(cached == NULL_SENTINEL ? null : (T) cached);
    }

    public static void putCached(String key, long ttlMillis, Object result, Type type) {
        if (key == null) return;
        CACHE.put(key, result != null ? result : NULL_SENTINEL);
    }

    public static void clear() {
        CACHE.clear();
    }
}
