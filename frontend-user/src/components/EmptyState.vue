<template>
  <div class="empty-state">
    <div class="empty-icon">{{ icon }}</div>
    <p class="empty-text">{{ text }}</p>
    <el-button v-if="showAction" type="primary" size="small" round @click="$emit('action')">
      {{ actionText }}
    </el-button>
  </div>
</template>

<script setup>
defineProps({
  icon: { type: String, default: '🎀' },
  text: { type: String, default: '暂无数据' },
  showAction: { type: Boolean, default: false },
  actionText: { type: String, default: '去看看' }
})

defineEmits(['action'])
</script>

<style lang="scss" scoped>
.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 60px 20px;
  grid-column: 1 / -1;

  .empty-icon {
    font-size: 48px;
    margin-bottom: 16px;
    opacity: 0.6;
  }

  .empty-text {
    font-size: 14px;
    color: #9CA3AF;
    margin: 0 0 16px;
    letter-spacing: 1px;
  }
}
</style>
