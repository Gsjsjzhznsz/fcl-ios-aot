package androidx.room;
import java.lang.annotation.*;
@Retention(RetentionPolicy.RUNTIME)
public @interface TypeConverter {
    String value() default "";
    String tableName() default "";
    String name() default "";
    boolean autoGenerate() default false;
    int version() default 1;
    boolean exportSchema() default false;
    Class<?>[] entities() default {};
    int onConflict() default 0;
}
