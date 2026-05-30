<script setup>
import { ref, reactive, onMounted } from 'vue'
import SearchBar from '@/components/SearchBar.vue'
import FilterPanel from '@/components/FilterPanel.vue'
import RecipeCard from '@/components/RecipeCard.vue'
import Pagination from '@/components/Pagination.vue'
import { searchRecipes } from '@/api/recipes'
import { useFavoritesStore } from '@/stores/favorites'

const favStore = useFavoritesStore()

const recipes = ref([])
const loading = ref(false)
const error = ref(null)
const searched = ref(false)

const pagination = reactive({
  page: 0,
  totalPages: 0,
  totalElements: 0,
})

const currentSearch = reactive({
  keyword: '',
  ingredients: [],
  categoryId: null,
  difficultyId: null,
  maxDuration: null,
})

onMounted(() => {
  favStore.fetchFavorites()
})

async function handleSearch(payload) {
  Object.assign(currentSearch, {
    keyword: payload.keyword || '',
    ingredients: payload.ingredients || [],
    categoryId: currentSearch.categoryId,
    difficultyId: currentSearch.difficultyId,
    maxDuration: currentSearch.maxDuration,
  })
  await fetchPage(0)
}

async function handleFilter(filters) {
  Object.assign(currentSearch, {
    categoryId: filters.categoryId ?? null,
    difficultyId: filters.difficultyId ?? null,
    maxDuration: filters.maxDuration ?? null,
  })
  if (searched.value) {
    await fetchPage(0)
  }
}

async function fetchPage(page) {
  loading.value = true
  error.value = null
  searched.value = true
  try {
    const res = await searchRecipes({ ...currentSearch, page, size: 10 })
    recipes.value = res.content
    pagination.page = res.page
    pagination.totalPages = res.totalPages
    pagination.totalElements = res.totalElements
  } catch (e) {
    error.value = e.message
    recipes.value = []
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div class="search-view">
    <SearchBar @search="handleSearch" />

    <div class="content-layout">
      <FilterPanel class="sidebar" @filter="handleFilter" />

      <div class="results">
        <!-- ローディング -->
        <div v-if="loading" class="state-box">
          <span class="spinner" />
          <p>検索中です…（Claude AIでレシピを生成しています）</p>
        </div>

        <!-- エラー -->
        <div v-else-if="error" class="state-box error">
          <p>{{ error }}</p>
        </div>

        <!-- 未検索 -->
        <div v-else-if="!searched" class="state-box hint">
          <p>キーワード・食材・カテゴリで検索してください</p>
        </div>

        <!-- 0件 -->
        <div v-else-if="recipes.length === 0" class="state-box">
          <p>該当するレシピが見つかりませんでした</p>
        </div>

        <!-- 検索結果 -->
        <template v-else>
          <div class="recipe-grid">
            <RecipeCard v-for="recipe in recipes" :key="recipe.recipeId" :recipe="recipe" />
          </div>
          <Pagination
            :page="pagination.page"
            :total-pages="pagination.totalPages"
            :total-elements="pagination.totalElements"
            @change="fetchPage"
          />
        </template>
      </div>
    </div>
  </div>
</template>

<style scoped>
.search-view {
  padding: 8px 0;
}

.content-layout {
  display: flex;
  gap: 20px;
  align-items: flex-start;
}

.sidebar {
  flex-shrink: 0;
  width: 210px;
  position: sticky;
  top: 80px;
}

.results {
  flex: 1;
  min-width: 0;
}

.recipe-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(220px, 1fr));
  gap: 18px;
  margin-bottom: 12px;
}

.state-box {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  min-height: 200px;
  color: #777;
  gap: 12px;
  background: #fff;
  border-radius: 10px;
  font-size: 0.95rem;
}

.state-box.error {
  color: #e74c3c;
}

.state-box.hint {
  background: none;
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
