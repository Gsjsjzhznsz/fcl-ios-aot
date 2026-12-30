package androidx.lifecycle;
import java.util.concurrent.ConcurrentHashMap;
public class ViewModelProvider {
    public interface Factory {
        <T extends ViewModel> T create(Class<T> modelClass);
    }
    private static final ConcurrentHashMap<Class<?>, ViewModel> STORE = new ConcurrentHashMap<>();
    private final Factory factory;
    public ViewModelProvider(ViewModelStoreOwner owner) { this(owner, null); }
    public ViewModelProvider(ViewModelStoreOwner owner, Factory factory) { this.factory = factory; }
    @SuppressWarnings("unchecked")
    public <T extends ViewModel> T get(Class<T> modelClass) {
        return (T) STORE.computeIfAbsent(modelClass, cls -> {
            try {
                if (factory != null) return factory.create((Class<T>) cls);
                return (ViewModel) cls.getDeclaredConstructor().newInstance();
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });
    }


    public <T extends ViewModel> T get(String key, Class<T> modelClass) { return get(modelClass); }

}
