package androidx.room;
import java.lang.annotation.*;
@Retention(RetentionPolicy.RUNTIME)
public @interface TypeConverters {
    Class<?>[] value() default {};
}
