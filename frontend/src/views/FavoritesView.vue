<script setup>
import { onMounted } from 'vue'
import { useFavoritesStore } from '@/stores/favorites'
import RecipeCard from '@/components/RecipeCard.vue'

const favStore = useFavoritesStore()

onMounted(() => {
  favStore.fetchFavorites()
})
</script>

<template>
  <div class="favorites-view">
    <h1 class="page-title">お気に入り</h1>

    <div v-if="favStore.loading" class="state-box">
      <span class="spinner" />
    </div>

    <div v-else-if="favStore.favorites.length === 0" class="state-box">
      <p>お気に入りはまだありません</p>
      <RouterLink to="/" class="link">レシピを探す</RouterLink>
    </div>

    <div v-else class="recipe-grid">
      <RecipeCard
        v-for="fav in favStore.favorites"
        :key="fav.favoriteId"
        :recipe="fav.recipe"
      />
    </div>
  </div>
</template>

<style scoped>
.favorites-view {
  padding: 8px 0;
}

.page-title {
  font-size: 1.4rem;
  font-weight: bold;
  margin-bottom: 20px;
  padding-left: 10px;
  border-left: 4px solid #e74c3c;
}

.recipe-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(220px, 1fr));
  gap: 18px;
}

.state-box {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  min-height: 200px;
  color: #777;
  gap: 12px;
  font-size: 0.95rem;
}

.link {
  color: #e74c3c;
  font-size: 0.9rem;
}

.spinner {
  width: 36px;
  height: 36px;
  border: 4px solid #f0f0f0;
  border-top-color: #e74c3c;
  border-radius: 50%;
  animation: spin 0.8s linear infinite;
}

@keyframes spin {
  to {
    transform: rotate(360deg);
  }
}
</style>
