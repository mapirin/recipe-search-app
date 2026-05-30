<script setup>
import { computed } from 'vue'

const props = defineProps({
  page: { type: Number, required: true },
  totalPages: { type: Number, required: true },
  totalElements: { type: Number, required: true },
})

const emit = defineEmits(['change'])

const pageNumbers = computed(() => {
  const pages = []
  const start = Math.max(0, props.page - 2)
  const end = Math.min(props.totalPages - 1, props.page + 2)
  for (let i = start; i <= end; i++) pages.push(i)
  return pages
})

const from = computed(() => (props.totalElements === 0 ? 0 : props.page * 10 + 1))
const to = computed(() => Math.min((props.page + 1) * 10, props.totalElements))
</script>

<template>
  <div v-if="totalPages > 1" class="pagination">
    <span class="count-info">{{ from }}–{{ to }} / {{ totalElements }}件</span>

    <div class="pages">
      <button :disabled="page === 0" class="page-btn" @click="emit('change', page - 1)">
        ‹
      </button>

      <button
        v-for="p in pageNumbers"
        :key="p"
        class="page-btn"
        :class="{ active: p === page }"
        @click="emit('change', p)"
      >
        {{ p + 1 }}
      </button>

      <button :disabled="page === totalPages - 1" class="page-btn" @click="emit('change', page + 1)">
        ›
      </button>
    </div>
  </div>
</template>

<style scoped>
.pagination {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 16px 0;
  flex-wrap: wrap;
  gap: 12px;
}

.count-info {
  font-size: 0.88rem;
  color: #666;
}

.pages {
  display: flex;
  gap: 4px;
}

.page-btn {
  min-width: 36px;
  height: 36px;
  padding: 0 8px;
  border: 1px solid #ddd;
  background: #fff;
  border-radius: 6px;
  cursor: pointer;
  font-size: 0.9rem;
  color: #444;
  transition: all 0.15s;
}

.page-btn:hover:not(:disabled) {
  border-color: #e74c3c;
  color: #e74c3c;
}

.page-btn.active {
  background: #e74c3c;
  border-color: #e74c3c;
  color: #fff;
}

.page-btn:disabled {
  opacity: 0.4;
  cursor: default;
}
</style>
