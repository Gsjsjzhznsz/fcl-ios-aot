package androidx.datastore
import android.content.Context
import androidx.datastore.core.DataMigration
import androidx.datastore.core.DataStore
import androidx.datastore.core.InMemoryDataStore
import androidx.datastore.core.Serializer
import kotlin.properties.ReadOnlyProperty

fun <T> dataStore(
    fileName: String,
    serializer: Serializer<T>,
    produceMigrations: (Context) -> List<DataMigration<T>> = { emptyList() }
): ReadOnlyProperty<Context, DataStore<T>> {
    val ds = InMemoryDataStore(serializer.defaultValue)
    return ReadOnlyProperty { _, _ -> ds }
}
