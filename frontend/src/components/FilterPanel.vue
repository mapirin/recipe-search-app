<script setup>
import { ref, onMounted } from 'vue'
import { getCategories, getDifficulties } from '@/api/master'

const emit = defineEmits(['filter'])

const categories = ref([])
const difficulties = ref([])
const selectedCategory = ref(null)
const selectedDifficulty = ref(null)
const maxDuration = ref(null)

const durationOptions = [
  { label: '指定なし', value: null },
  { label: '15分以内', value: 15 },
  { label: '30分以内', value: 30 },
  { label: '60分以内', value: 60 },
]

onMounted(async () => {
  ;[categories.value, difficulties.value] = await Promise.all([getCategories(), getDifficulties()])
})

function applyFilter() {
  emit('filter', {
    categoryId: selectedCategory.value,
    difficultyId: selectedDifficulty.value,
    maxDuration: maxDuration.value,
  })
}

function resetFilter() {
  selectedCategory.value = null
  selectedDifficulty.value = null
  maxDuration.value = null
  emit('filter', {})
}
</script>

<template>
  <aside class="filter-panel">
    <h2 class="filter-title">絞り込み</h2>

    <section class="filter-section">
      <h3>カテゴリ</h3>
      <label v-for="cat in categories" :key="cat.id" class="filter-item">
        <input v-model="selectedCategory" type="radio" :value="cat.id" />
        {{ cat.name }}
      </label>
      <label class="filter-item">
        <input v-model="selectedCategory" type="radio" :value="null" />
        すべて
      </label>
    </section>

    <section class="filter-section">
      <h3>難易度</h3>
      <label v-for="diff in difficulties" :key="diff.id" class="filter-item">
        <input v-model="selectedDifficulty" type="radio" :value="diff.id" />
        {{ diff.name }}
      </label>
      <label class="filter-item">
        <input v-model="selectedDifficulty" type="radio" :value="null" />
        すべて
      </label>
    </section>

    <section class="filter-section">
      <h3>調理時間</h3>
      <label v-for="opt in durationOptions" :key="opt.label" class="filter-item">
        <input v-model="maxDuration" type="radio" :value="opt.value" />
        {{ opt.label }}
      </label>
    </section>

    <div class="filter-actions">
      <button class="btn-apply" @click="applyFilter">適用</button>
      <button class="btn-reset" @click="resetFilter">リセット</button>
    </div>
  </aside>
</template>

<style scoped>
.filter-panel {
  background: #fff;
  border-radius: 10px;
  padding: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
  min-width: 200px;
}

.filter-title {
  font-size: 1rem;
  font-weight: bold;
  margin-bottom: 16px;
  color: #333;
  border-bottom: 2px solid #e74c3c;
  padding-bottom: 8px;
}

.filter-section {
  margin-bottom: 20px;
}

.filter-section h3 {
  font-size: 0.88rem;
  font-weight: 600;
  color: #666;
  margin-bottom: 8px;
  text-transform: uppercase;
  letter-spacing: 0.05em;
}

.filter-item {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 0.9rem;
  padding: 4px 0;
  cursor: pointer;
  color: #444;
}

.filter-item input[type='radio'] {
  accent-color: #e74c3c;
}

.filter-actions {
  display: flex;
  gap: 8px;
  margin-top: 8px;
}

.btn-apply {
  flex: 1;
  padding: 8px;
  background: #e74c3c;
  color: #fff;
  border: none;
  border-radius: 6px;
  cursor: pointer;
  font-size: 0.9rem;
}

.btn-apply:hover {
  background: #c0392b;
}

.btn-reset {
  flex: 1;
  padding: 8px;
  background: #f0f0f0;
  border: none;
  border-radius: 6px;
  cursor: pointer;
  font-size: 0.9rem;
  color: #555;
}
</style>
