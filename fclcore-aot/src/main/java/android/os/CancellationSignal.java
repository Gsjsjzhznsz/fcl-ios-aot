package android.os;
public class CancellationSignal {
    private boolean canceled;
    public boolean isCanceled() { return canceled; }
    public void cancel() { canceled = true; }
}
