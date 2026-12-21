package com.mio;
import com.tungsten.fclcore.game.JavaVersion;
import com.tungsten.fclcore.game.Version;
public final class JavaManager {
    public static JavaVersion getSuitableJavaVersion(Version version) {
        return JavaVersion.JAVA_AUTO;
    }
}
