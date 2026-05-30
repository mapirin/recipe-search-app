<script setup>
import { computed } from 'vue'
import { useFavoritesStore } from '@/stores/favorites'

const props = defineProps({
  recipe: {
    type: Object,
    required: true,
  },
})

const favStore = useFavoritesStore()
const isFav = computed(() => favStore.isFavorite(props.recipe.recipeId))

function openDetail() {
  window.open(`/recipes/${props.recipe.recipeId}`, '_blank')
}

function toggleFav(e) {
  e.stopPropagation()
  favStore.toggleFavorite(props.recipe.recipeId)
}
</script>

<template>
  <article class="card" @click="openDetail">
    <div class="card-img-wrap">
      <img
        v-if="recipe.imageUrl"
        :src="recipe.imageUrl"
        :alt="recipe.title"
        class="card-img"
        loading="lazy"
      />
      <div v-else class="card-img-placeholder">
        <span>{{ recipe.categoryName }}</span>
      </div>
      <button
        class="fav-btn"
        :class="{ active: isFav }"
        :aria-label="isFav ? 'お気に入り解除' : 'お気に入り登録'"
        @click="toggleFav"
      >
        {{ isFav ? '♥' : '♡' }}
      </button>
    </div>
    <div class="card-body">
      <h3 class="card-title">{{ recipe.title }}</h3>
      <div class="card-meta">
        <span class="tag">{{ recipe.categoryName }}</span>
        <span class="tag">{{ recipe.difficultyName }}</span>
        <span class="duration">⏱ {{ recipe.durationMin }}分</span>
      </div>
    </div>
  </article>
</template>

<style scoped>
.card {
  background: #fff;
  border-radius: 10px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
  cursor: pointer;
  overflow: hidden;
  transition:
    transform 0.15s,
    box-shadow 0.15s;
}

.card:hover {
  transform: translateY(-3px);
  box-shadow: 0 6px 16px rgba(0, 0, 0, 0.14);
}

.card-img-wrap {
  position: relative;
  height: 180px;
  background: #f0f0f0;
}

.card-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.card-img-placeholder {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #f5a623, #f8d1a0);
  color: #fff;
  font-size: 1.1rem;
  font-weight: bold;
}

.fav-btn {
  position: absolute;
  top: 8px;
  right: 8px;
  background: rgba(255, 255, 255, 0.85);
  border: none;
  border-radius: 50%;
  width: 36px;
  height: 36px;
  font-size: 1.2rem;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: background 0.15s;
}

.fav-btn:hover {
  background: #fff;
}

.fav-btn.active {
  color: #e74c3c;
}

.card-body {
  padding: 12px 14px;
}

.card-title {
  font-size: 1rem;
  font-weight: 600;
  margin-bottom: 8px;
  line-height: 1.4;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.card-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
  align-items: center;
}

.tag {
  background: #f0f0f0;
  border-radius: 4px;
  padding: 2px 8px;
  font-size: 0.78rem;
  color: #555;
}

.duration {
  margin-left: auto;
  font-size: 0.82rem;
  color: #777;
}
</style>
