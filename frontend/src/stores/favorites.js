import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { getFavorites, addFavorite, removeFavorite } from '@/api/favorites'
import { getOrCreateSessionId } from '@/api/session'

export const useFavoritesStore = defineStore('favorites', () => {
  const favorites = ref([])
  const loading = ref(false)

  const favoriteRecipeIds = computed(() => new Set(favorites.value.map((f) => f.recipe.recipeId)))

  async function fetchFavorites() {
    loading.value = true
    try {
      favorites.value = await getFavorites(getOrCreateSessionId())
    } finally {
      loading.value = false
    }
  }

  async function toggleFavorite(recipeId) {
    const sessionId = getOrCreateSessionId()
    const existing = favorites.value.find((f) => f.recipe.recipeId === recipeId)

    if (existing) {
      await removeFavorite(existing.favoriteId)
      favorites.value = favorites.value.filter((f) => f.favoriteId !== existing.favoriteId)
    } else {
      const added = await addFavorite({ recipeId, sessionId })
      favorites.value.push(added)
    }
  }

  function isFavorite(recipeId) {
    return favoriteRecipeIds.value.has(recipeId)
  }

  return { favorites, loading, fetchFavorites, toggleFavorite, isFavorite }
})
