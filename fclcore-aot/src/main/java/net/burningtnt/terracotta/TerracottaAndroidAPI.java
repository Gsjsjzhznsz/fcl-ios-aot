package net.burningtnt.terracotta;
import android.content.Context;
import android.net.VpnService;
import android.os.ParcelFileDescriptor;
import java.io.Reader;
import java.io.StringReader;
import java.util.List;
public class TerracottaAndroidAPI {
    public static class Metadata {
        private final String terracottaVersion;
        private final int protocolVersion;
        private final String easyTierVersion;
        public Metadata(String terracottaVersion, int protocolVersion, String easyTierVersion) {
            this.terracottaVersion = terracottaVersion;
            this.protocolVersion = protocolVersion;
            this.easyTierVersion = easyTierVersion;
        }
        public String getTerracottaVersion() { return terracottaVersion; }
        public int getProtocolVersion() { return protocolVersion; }
        public String getEasyTierVersion() { return easyTierVersion; }
    }
    public enum RoomType { HOST, GUEST, NONE, TERRACOTTA_LEGACY, PCL2CE, SCAFFOLDING }
    public static class VpnServiceRequest {
        public ParcelFileDescriptor startVpnService(VpnService.Builder builder) { return null; }
        public void reject() {}
    }
    public static Metadata initialize(Context ctx, Runnable onVpnRequired) { return new Metadata("0.0.0", 0, "0.0.0"); }
    public static Metadata getMetadata() { return new Metadata("0.0.0", 0, "0.0.0"); }
    public static String getState() { return "{}"; }
    public static void setWaiting() {}
    public static void setScanning(String room, String player, List<String> extraNodes) {}
    public static void setScanning(String room, String player, String[] extraNodes) {}
    public static boolean setGuesting(String code, String player, List<String> extraNodes) { return false; }
    public static boolean setGuesting(String code, String player, String[] extraNodes) { return false; }
    public static void setHosting(int port, String player) {}
    public static void panic() {}
    public static boolean testReady() { return false; }
    public static VpnServiceRequest getPendingVpnServiceRequest() { return new VpnServiceRequest(); }
    public static RoomType parseRoomCode(String code) { return RoomType.NONE; }
    public static Reader collectLogs() { return new StringReader(""); }
}
