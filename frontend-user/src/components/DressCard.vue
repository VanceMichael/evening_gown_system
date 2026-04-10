<template>
  <div class="dress-card" @click="$router.push(`/dress/${dress.id}`)">
    <div class="dress-image-wrap">
      <el-image :src="dress.mainImage" fit="cover" class="dress-image">
        <template #error>
          <div class="image-placeholder"><el-icon><Picture /></el-icon></div>
        </template>
      </el-image>
      <div class="dress-overlay">
        <span class="quick-view">查看详情</span>
      </div>
      <div v-if="tag" class="dress-tag" :class="tagClass">{{ tag }}</div>
    </div>
    <div class="dress-info">
      <div class="dress-brand">{{ dress.brand || '精选好物' }}</div>
      <div class="dress-name">{{ dress.name }}</div>
      <div class="dress-price">
        <span class="price">¥{{ dress.price }}</span>
        <span class="rental-price">租赁 ¥{{ dress.rentalPrice }}/天</span>
      </div>
      <div class="dress-meta">
        <span class="rating"><el-icon><Star /></el-icon>{{ dress.rating }}</span>
        <span class="divider">|</span>
        <span>已售 {{ dress.sales }}+</span>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  dress: { type: Object, required: true },
  tag: { type: String, default: '' },
  tagType: { type: String, default: 'hot' }
})

const tagClass = computed(() => `${props.tagType}-tag`)
</script>

<style lang="scss" scoped>
$rose-gold: #B76E79;
$rose-gold-light: #D4A5A5;
$rose-gold-dark: #8B4A52;
$champagne: #C4A35A;
$champagne-light: #E8D5A3;
$text-dark: #2D2D2D;
$text-muted: #6B6B6B;

.dress-card {
  background: #fff;
  border-radius: 16px;
  overflow: hidden;
  border: 1px solid rgba(0, 0, 0, 0.04);
  transition: all 0.4s ease;
  cursor: pointer;

  &:hover {
    transform: translateY(-8px);
    box-shadow: 0 16px 40px rgba(183, 110, 121, 0.12);

    .dress-overlay { opacity: 1; }
    .dress-image { transform: scale(1.05); }
  }

  .dress-image-wrap {
    position: relative;
    overflow: hidden;

    .dress-image {
      width: 100%;
      aspect-ratio: 3/4;
      object-fit: cover;
      transition: transform 0.5s ease;
    }

    .dress-overlay {
      position: absolute;
      top: 0; left: 0; right: 0; bottom: 0;
      background: rgba(0, 0, 0, 0.3);
      display: flex;
      align-items: center;
      justify-content: center;
      opacity: 0;
      transition: opacity 0.3s;

      .quick-view {
        padding: 10px 24px;
        background: #fff;
        color: $rose-gold-dark;
        font-size: 13px;
        border-radius: 20px;
        font-weight: 500;
      }
    }

    .dress-tag {
      position: absolute;
      top: 12px; left: 12px;
      padding: 4px 12px;
      font-size: 11px;
      font-weight: 600;
      border-radius: 4px;
      letter-spacing: 1px;

      &.hot-tag {
        background: linear-gradient(135deg, $rose-gold, $rose-gold-light);
        color: #fff;
      }
      &.new-tag {
        background: linear-gradient(135deg, $champagne, $champagne-light);
        color: #fff;
      }
      &.recommend-tag {
        background: linear-gradient(135deg, #9D7B6B, #C4A594);
        color: #fff;
      }
    }
  }

  .dress-info {
    padding: 18px;

    .dress-brand {
      font-size: 11px;
      color: $rose-gold;
      letter-spacing: 1px;
      text-transform: uppercase;
      margin-bottom: 6px;
    }

    .dress-name {
      font-size: 15px;
      font-weight: 500;
      color: $text-dark;
      margin-bottom: 10px;
      overflow: hidden;
      text-overflow: ellipsis;
      white-space: nowrap;
    }

    .dress-price {
      display: flex;
      align-items: baseline;
      gap: 10px;
      margin-bottom: 10px;

      .price {
        font-size: 20px;
        font-weight: 600;
        color: $rose-gold-dark;
      }
      .rental-price {
        font-size: 12px;
        color: $text-muted;
      }
    }

    .dress-meta {
      display: flex;
      align-items: center;
      gap: 8px;
      font-size: 12px;
      color: $text-muted;

      .rating {
        display: flex;
        align-items: center;
        gap: 4px;
        color: $champagne;
      }
      .divider { color: #ddd; }
    }
  }

  .image-placeholder {
    width: 100%;
    height: 100%;
    display: flex;
    align-items: center;
    justify-content: center;
    background: #F5F3F0;

    .el-icon {
      font-size: 48px;
      color: #D1CBC4;
    }
  }
}
</style>
