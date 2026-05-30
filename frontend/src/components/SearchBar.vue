<script setup>
import { ref } from 'vue'

const emit = defineEmits(['search'])

const searchType = ref('keyword')
const keyword = ref('')
const ingredientsRaw = ref('')

function handleSearch() {
  const payload = { searchType: searchType.value }
  if (searchType.value === 'keyword') {
    payload.keyword = keyword.value.trim()
  } else if (searchType.value === 'ingredients') {
    payload.ingredients = ingredientsRaw.value
      .split(',')
      .map((s) => s.trim())
      .filter(Boolean)
  }
  emit('search', payload)
}

function handleReset() {
  keyword.value = ''
  ingredientsRaw.value = ''
  emit('search', {})
}
</script>

<template>
  <div class="search-bar">
    <div class="type-tabs">
      <button
        :class="{ active: searchType === 'keyword' }"
        @click="searchType = 'keyword'"
      >
        キーワード
      </button>
      <button
        :class="{ active: searchType === 'ingredients' }"
        @click="searchType = 'ingredients'"
      >
        食材から
      </button>
    </div>

    <div class="input-row">
      <input
        v-if="searchType === 'keyword'"
        v-model="keyword"
        type="text"
        placeholder="例: 唐揚げ"
        class="input"
        @keyup.enter="handleSearch"
      />
      <input
        v-else
        v-model="ingredientsRaw"
        type="text"
        placeholder="例: 鶏肉, 醤油, にんにく（カンマ区切り）"
        class="input"
        @keyup.enter="handleSearch"
      />
      <button class="btn-search" @click="handleSearch">検索</button>
      <button class="btn-reset" @click="handleReset">クリア</button>
    </div>
  </div>
</template>

<style scoped>
.search-bar {
  background: #fff;
  border-radius: 10px;
  padding: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
  margin-bottom: 20px;
}

.type-tabs {
  display: flex;
  gap: 8px;
  margin-bottom: 14px;
}

.type-tabs button {
  padding: 6px 18px;
  border: 2px solid #ddd;
  border-radius: 20px;
  background: #fff;
  cursor: pointer;
  font-size: 0.9rem;
  color: #555;
  transition: all 0.15s;
}

.type-tabs button.active {
  border-color: #e74c3c;
  background: #e74c3c;
  color: #fff;
}

.input-row {
  display: flex;
  gap: 8px;
}

.input {
  flex: 1;
  padding: 10px 14px;
  border: 1px solid #ddd;
  border-radius: 6px;
  font-size: 1rem;
  outline: none;
  transition: border-color 0.15s;
}

.input:focus {
  border-color: #e74c3c;
}

.btn-search {
  padding: 10px 20px;
  background: #e74c3c;
  color: #fff;
  border: none;
  border-radius: 6px;
  cursor: pointer;
  font-size: 0.95rem;
  white-space: nowrap;
  transition: background 0.15s;
}

.btn-search:hover {
  background: #c0392b;
}

.btn-reset {
  padding: 10px 14px;
  background: #f0f0f0;
  color: #555;
  border: none;
  border-radius: 6px;
  cursor: pointer;
  font-size: 0.9rem;
  white-space: nowrap;
}

.btn-reset:hover {
  background: #e0e0e0;
}
</style>
