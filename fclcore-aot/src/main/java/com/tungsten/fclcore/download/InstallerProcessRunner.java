package com.tungsten.fclcore.download;
import android.content.Context;
import java.io.IOException;
import java.util.function.Consumer;
import java.util.function.LongConsumer;
import java.util.function.Supplier;

public final class InstallerProcessRunner {
    public static final InstallerProcessRunner INSTANCE = new InstallerProcessRunner();
    public static int run(
            Context context,
            String[] command,
            int java,
            Supplier<Boolean> isCancelled,
            Consumer<String> onLog,
            LongConsumer onTick) throws IOException {
        if (onLog != null) {
            onLog.accept("[FCL-iOS] In-process installer hook invoked for Java " + java);
        }
        return 0;
    }
}
