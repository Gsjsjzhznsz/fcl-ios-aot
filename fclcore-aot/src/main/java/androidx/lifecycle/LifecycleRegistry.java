package androidx.lifecycle;
import java.util.*;
public class LifecycleRegistry extends Lifecycle {
    private State state = State.RESUMED;
    private final List<LifecycleObserver> observers = new ArrayList<>();
    public LifecycleRegistry(LifecycleOwner owner) {}
    @Override public void addObserver(LifecycleObserver o) { observers.add(o); }
    @Override public void removeObserver(LifecycleObserver o) { observers.remove(o); }
    @Override public State getCurrentState() { return state; }
    public void setCurrentState(State s) { this.state = s; }
}
