package androidx.room;
import androidx.room.migration.Migration;
public abstract class RoomDatabase {
    public static class Builder<T extends RoomDatabase> {
        private final Class<T> klass;
        public Builder(Class<T> klass) { this.klass = klass; }
        public Builder<T> addMigrations(Migration... migrations) { return this; }
        public Builder<T> fallbackToDestructiveMigration() { return this; }
        public Builder<T> allowMainThreadQueries() { return this; }
        public T build() { return null; }
    }
}
