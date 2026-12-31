package androidx.room;

import androidx.room.migration.Migration;

public abstract class RoomDatabase {
    public static class Builder<T extends RoomDatabase> {
        private final Class<T> klass;
        public Builder(Class<T> klass) { this.klass = klass; }
        public Builder<T> addMigrations(Migration... migrations) { return this; }
        public Builder<T> fallbackToDestructiveMigration() { return this; }
        public Builder<T> allowMainThreadQueries() { return this; }

        @SuppressWarnings("unchecked")
        public T build() {
            try {
                Class<?> implClass = Class.forName(klass.getName() + "_Impl");
                return (T) implClass.getDeclaredConstructor().newInstance();
            } catch (Throwable t) {
                throw new RuntimeException("Cannot instantiate RoomDatabase implementation for " + klass.getName(), t);
            }
        }
    }
}
