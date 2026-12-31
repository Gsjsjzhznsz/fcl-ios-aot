package com.mio.data.favorite

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

class FavoriteDatabase_Impl : FavoriteDatabase() {
    private val favorites = MutableStateFlow<Map<String, DownloadFavoriteEntity>>(emptyMap())
    private val groups = MutableStateFlow<Map<String, FavoriteGroupEntity>>(emptyMap())

    private val favoriteDaoImpl = object : DownloadFavoriteDao {
        override fun observeAll(): Flow<List<DownloadFavoriteEntity>> =
            favorites.map { it.values.sortedByDescending { e -> e.favoriteTime } }

        override suspend fun getAll(): List<DownloadFavoriteEntity> =
            favorites.value.values.toList()

        override suspend fun upsert(entity: DownloadFavoriteEntity) {
            favorites.value = favorites.value + (entity.id to entity)
        }

        override suspend fun deleteById(id: String) {
            favorites.value = favorites.value - id
        }
    }

    private val groupDaoImpl = object : FavoriteGroupDao {
        override fun observeAll(): Flow<List<FavoriteGroupEntity>> =
            groups.map { it.values.sortedBy { g -> g.createTime } }

        override suspend fun upsert(group: FavoriteGroupEntity) {
            groups.value = groups.value + (group.groupId to group)
        }

        override suspend fun deleteById(groupId: String) {
            groups.value = groups.value - groupId
        }
    }

    override fun downloadFavoriteDao(): DownloadFavoriteDao = favoriteDaoImpl

    override fun favoriteGroupDao(): FavoriteGroupDao = groupDaoImpl
}
