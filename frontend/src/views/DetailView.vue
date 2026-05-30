<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRoute } from 'vue-router'
import { getRecipeDetail } from '@/api/recipes'
import { useFavoritesStore } from '@/stores/favorites'

const route = useRoute()
const favStore = useFavoritesStore()

const recipe = ref(null)
const loading = ref(true)
const error = ref(null)

const isFav = computed(() => recipe.value && favStore.isFavorite(recipe.value.recipeId))

onMounted(async () => {
  try {
    await favStore.fetchFavorites()
    recipe.value = await getRecipeDetail(route.params.recipeId)
  } catch (e) {
    error.value = e.message
  } finally {
    loading.value = false
  }
})

function toggleFav() {
  if (recipe.value) {
    favStore.toggleFavorite(recipe.value.recipeId)
  }
}
</script>

<template>
  <div class="detail-view">
    <div v-if="loading" class="state-box">
      <span class="spinner" />
    </div>

    <div v-else-if="error" class="state-box error">
      <p>{{ error }}</p>
    </div>

    <article v-else-if="recipe" class="detail">
      <!-- ヘッダー -->
      <div class="detail-header">
        <div class="detail-img-wrap">
          <img
            v-if="recipe.imageUrl"
            :src="recipe.imageUrl"
            :alt="recipe.title"
            class="detail-img"
          />
          <div v-else class="detail-img-placeholder">{{ recipe.categoryName }}</div>
        </div>

        <div class="detail-info">
          <div class="detail-tags">
            <span class="tag">{{ recipe.categoryName }}</span>
            <span class="tag">{{ recipe.difficultyName }}</span>
          </div>
          <h1 class="detail-title">{{ recipe.title }}</h1>
          <p class="detail-duration">⏱ 調理時間：約 {{ recipe.durationMin }} 分</p>
          <p class="detail-desc">{{ recipe.description }}</p>
          <button class="fav-btn" :class="{ active: isFav }" @click="toggleFav">
            {{ isFav ? '♥ お気に入り解除' : '♡ お気に入りに追加' }}
          </button>
        </div>
      </div>

      <!-- 材料 -->
      <section class="section">
        <h2>材料</h2>
        <ul class="ingredient-list">
          <li v-for="ing in recipe.ingredients" :key="ing.name" class="ingredient-item">
            <span class="ing-name">{{ ing.name }}</span>
            <span class="ing-amount">{{ ing.amount }}</span>
          </li>
        </ul>
      </section>

      <!-- 作り方 -->
      <section class="section">
        <h2>作り方</h2>
        <ol class="step-list">
          <li v-for="step in recipe.steps" :key="step.stepOrder" class="step-item">
            <span class="step-num">{{ step.stepOrder }}</span>
            <p>{{ step.description }}</p>
          </li>
        </ol>
      </section>
    </article>
  </div>
</template>

<style scoped>
.detail-view {
  max-width: 800px;
  margin: 0 auto;
}

.detail {
  background: #fff;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.08);
}

.detail-header {
  display: flex;
  gap: 0;
  flex-direction: column;
}

@media (min-width: 640px) {
  .detail-header {
    flex-direction: row;
  }
}

.detail-img-wrap {
  flex-shrink: 0;
  width: 100%;
  height: 240px;
}

@media (min-width: 640px) {
  .detail-img-wrap {
    width: 320px;
    height: auto;
  }
}

.detail-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.detail-img-placeholder {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #f5a623, #f8d1a0);
  color: #fff;
  font-size: 1.3rem;
  font-weight: bold;
}

.detail-info {
  padding: 24px;
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.detail-tags {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.tag {
  background: #f0f0f0;
  border-radius: 4px;
  padding: 3px 10px;
  font-size: 0.82rem;
  color: #555;
}

.detail-title {
  font-size: 1.5rem;
  font-weight: bold;
  line-height: 1.4;
}

.detail-duration {
  color: #666;
  font-size: 0.95rem;
}

.detail-desc {
  color: #444;
  font-size: 0.95rem;
  line-height: 1.7;
}

.fav-btn {
  align-self: flex-start;
  padding: 8px 20px;
  border: 2px solid #e74c3c;
  border-radius: 20px;
  background: #fff;
  color: #e74c3c;
  cursor: pointer;
  font-size: 0.9rem;
  font-weight: 600;
  transition: all 0.15s;
  margin-top: auto;
}

.fav-btn:hover,
.fav-btn.active {
  background: #e74c3c;
  color: #fff;
}

.section {
  padding: 24px;
  border-top: 1px solid #f0f0f0;
}

.section h2 {
  font-size: 1.1rem;
  font-weight: bold;
  margin-bottom: 16px;
  color: #333;
  padding-left: 10px;
  border-left: 4px solid #e74c3c;
}

.ingredient-list {
  list-style: none;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.ingredient-item {
  display: flex;
  justify-content: space-between;
  padding: 8px 0;
  border-bottom: 1px solid #f5f5f5;
  font-size: 0.95rem;
}

.ing-name {
  color: #333;
}

.ing-amount {
  color: #666;
}

.step-list {
  list-style: none;
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.step-item {
  display: flex;
  gap: 14px;
  align-items: flex-start;
}

.step-num {
  flex-shrink: 0;
  width: 28px;
  height: 28px;
  background: #e74c3c;
  color: #fff;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 0.85rem;
  font-weight: bold;
}

.step-item p {
  line-height: 1.7;
  color: #444;
  font-size: 0.95rem;
  padding-top: 4px;
}

.state-box {
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: 300px;
  color: #777;
}

.state-box.error {
  color: #e74c3c;
}

.spinner {
  width: 40px;
  height: 40px;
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
