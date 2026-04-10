<template>
  <div class="home-page">
    <!-- Banner - 优雅礼服主题 -->
    <section class="banner">
      <div class="banner-overlay"></div>
      <div class="container">
        <div class="banner-content">
          <div class="banner-badge">ELEGANT COLLECTION</div>
          <h1>臻选华服 · 绽放优雅</h1>
          <p class="banner-subtitle">精选全球顶级婚纱、晚礼服、旗袍，为您的重要时刻增添光彩</p>
          <div class="banner-features">
            <span><i class="feature-icon">✦</i> 顶级品牌</span>
            <span><i class="feature-icon">✦</i> 专业定制</span>
            <span><i class="feature-icon">✦</i> 贴心服务</span>
          </div>
          <el-button type="primary" size="large" class="banner-btn" @click="$router.push('/category')">
            探索臻品 <el-icon class="btn-arrow"><ArrowRight /></el-icon>
          </el-button>
        </div>
      </div>
      <div class="banner-decoration">
        <div class="deco-circle deco-1"></div>
        <div class="deco-circle deco-2"></div>
        <div class="deco-circle deco-3"></div>
      </div>
    </section>
    
    <!-- 分类 - 优雅展示 -->
    <section class="categories container">
      <div class="section-header-elegant">
        <div class="section-line"></div>
        <h2 class="section-title">臻选分类</h2>
        <div class="section-line"></div>
      </div>
      <p class="section-desc">探索我们精心策划的礼服系列</p>
      <div class="category-grid">
        <div v-for="(cat, index) in categories" :key="cat.id" class="category-item" @click="$router.push(`/category/${cat.id}`)">
          <div class="category-icon" :class="`cat-style-${(index % 3) + 1}`">
            <el-icon><Goods /></el-icon>
          </div>
          <span class="cat-name">{{ cat.name }}</span>
          <span class="cat-arrow">→</span>
        </div>
      </div>
    </section>
    
    <!-- 热门礼服 - 优雅展示 -->
    <section class="hot-section container">
      <div class="section-header">
        <div class="section-header-left">
          <span class="section-badge">HOT</span>
          <h2 class="section-title">热门臻品</h2>
        </div>
        <router-link to="/category" class="view-all">
          探索更多 <el-icon><ArrowRight /></el-icon>
        </router-link>
      </div>
      <div class="dress-grid" v-loading="loading">
        <template v-if="hotList.length">
          <DressCard v-for="dress in hotList" :key="dress.id" :dress="dress" tag="热销" tag-type="hot" />
        </template>
        <EmptyState v-else-if="!loading" icon="✨" text="暂无热门礼服，敬请期待" :show-action="true" action-text="浏览全部" @action="$router.push('/category')" />
      </div>
    </section>
    
    <!-- 新品推荐 - 优雅展示 -->
    <section class="new-section container">
      <div class="section-header">
        <div class="section-header-left">
          <span class="section-badge new-badge">NEW</span>
          <h2 class="section-title">新品上架</h2>
        </div>
        <router-link to="/category" class="view-all">
          探索更多 <el-icon><ArrowRight /></el-icon>
        </router-link>
      </div>
      <div class="dress-grid">
        <template v-if="newList.length">
          <DressCard v-for="dress in newList" :key="dress.id" :dress="dress" tag="新品" tag-type="new" />
        </template>
        <EmptyState v-else-if="!loading" icon="🎀" text="暂无新品上架，敬请期待" :show-action="true" action-text="浏览全部" @action="$router.push('/category')" />
      </div>
    </section>
    
    <!-- 品牌保障 -->
    <section class="guarantee-section container">
      <div class="guarantee-grid">
        <div class="guarantee-item">
          <div class="guarantee-icon">🎀</div>
          <div class="guarantee-text">
            <h4>精选品牌</h4>
            <p>全球顶级婚纱品牌</p>
          </div>
        </div>
        <div class="guarantee-item">
          <div class="guarantee-icon">✨</div>
          <div class="guarantee-text">
            <h4>品质保障</h4>
            <p>严格质检标准</p>
          </div>
        </div>
        <div class="guarantee-item">
          <div class="guarantee-icon">💝</div>
          <div class="guarantee-text">
            <h4>专属顾问</h4>
            <p>一对一贴心服务</p>
          </div>
        </div>
        <div class="guarantee-item">
          <div class="guarantee-icon">🚚</div>
          <div class="guarantee-text">
            <h4>全国配送</h4>
            <p>顺丰快递包邮</p>
          </div>
        </div>
      </div>
    </section>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getCategoryList, getHotDress, getNewDress } from '@/api'
import DressCard from '@/components/DressCard.vue'
import EmptyState from '@/components/EmptyState.vue'

const loading = ref(false)
const categories = ref([])
const hotList = ref([])
const newList = ref([])

const fetchData = async () => {
  loading.value = true
  try {
    const [catRes, hotRes, newRes] = await Promise.all([
      getCategoryList(),
      getHotDress(8),
      getNewDress(8)
    ])
    categories.value = catRes.data || []
    hotList.value = hotRes.data || []
    newList.value = newRes.data || []
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

onMounted(fetchData)
</script>

<style lang="scss" scoped>
// 优雅配色变量
$rose-gold: #B76E79;
$rose-gold-light: #D4A5A5;
$rose-gold-dark: #8B4A52;
$champagne: #C4A35A;
$champagne-light: #E8D5A3;
$cream-bg: #FAF8F5;
$text-dark: #2D2D2D;
$text-muted: #6B6B6B;

.home-page {
  background: $cream-bg;
  
  // 优雅Banner
  .banner {
    position: relative;
    background: linear-gradient(135deg, $rose-gold-dark 0%, $rose-gold 50%, $rose-gold-light 100%);
    padding: 100px 0;
    margin: -24px 0 60px;
    overflow: hidden;
    
    .banner-overlay {
      position: absolute;
      top: 0;
      left: 0;
      right: 0;
      bottom: 0;
      background: url("data:image/svg+xml,%3Csvg width='60' height='60' viewBox='0 0 60 60' xmlns='http://www.w3.org/2000/svg'%3E%3Cg fill='none' fill-rule='evenodd'%3E%3Cg fill='%23ffffff' fill-opacity='0.05'%3E%3Cpath d='M36 34v-4h-2v4h-4v2h4v4h2v-4h4v-2h-4zm0-30V0h-2v4h-4v2h4v4h2V6h4V4h-4zM6 34v-4H4v4H0v2h4v4h2v-4h4v-2H6zM6 4V0H4v4H0v2h4v4h2V6h4V4H6z'/%3E%3C/g%3E%3C/g%3E%3C/svg%3E");
      opacity: 0.5;
    }
    
    .banner-decoration {
      position: absolute;
      top: 0;
      left: 0;
      right: 0;
      bottom: 0;
      pointer-events: none;
      
      .deco-circle {
        position: absolute;
        border-radius: 50%;
        border: 1px solid rgba(255, 255, 255, 0.15);
        
        &.deco-1 {
          width: 300px;
          height: 300px;
          top: -100px;
          right: -50px;
        }
        &.deco-2 {
          width: 200px;
          height: 200px;
          bottom: -50px;
          left: 10%;
        }
        &.deco-3 {
          width: 150px;
          height: 150px;
          top: 50%;
          left: 5%;
        }
      }
    }
    
    .banner-content {
      position: relative;
      z-index: 1;
      text-align: center;
      color: #fff;
      padding: 0 20px;
      
      .banner-badge {
        display: inline-block;
        padding: 8px 24px;
        background: rgba(255, 255, 255, 0.15);
        border: 1px solid rgba(255, 255, 255, 0.3);
        border-radius: 30px;
        font-size: 12px;
        letter-spacing: 3px;
        margin-bottom: 24px;
        backdrop-filter: blur(10px);
      }
      
      h1 {
        font-size: 48px;
        font-weight: 300;
        margin: 0 0 20px;
        letter-spacing: 8px;
        text-shadow: 0 4px 20px rgba(0, 0, 0, 0.15);
      }
      
      .banner-subtitle {
        font-size: 16px;
        opacity: 0.9;
        margin: 0 0 28px;
        letter-spacing: 1px;
        font-weight: 300;
      }
      
      .banner-features {
        display: flex;
        justify-content: center;
        gap: 32px;
        margin-bottom: 36px;
        
        span {
          display: flex;
          align-items: center;
          gap: 8px;
          font-size: 14px;
          opacity: 0.9;
          
          .feature-icon {
            font-style: normal;
            color: $champagne-light;
          }
        }
      }
      
      .banner-btn {
        padding: 16px 40px !important;
        font-size: 15px !important;
        font-weight: 500 !important;
        background: rgba(255, 255, 255, 0.95) !important;
        color: $rose-gold-dark !important;
        border: none !important;
        border-radius: 30px !important;
        box-shadow: 0 8px 32px rgba(0, 0, 0, 0.2) !important;
        transition: all 0.4s ease !important;
        letter-spacing: 2px;
        
        .btn-arrow {
          margin-left: 8px;
          transition: transform 0.3s;
        }
        
        &:hover,
        &:focus {
          transform: translateY(-3px);
          background: #fff !important;
          box-shadow: 0 12px 40px rgba(0, 0, 0, 0.25) !important;
          
          .btn-arrow {
            transform: translateX(4px);
          }
        }
      }
    }
  }
  
  // 优雅标题
  .section-header-elegant {
    display: flex;
    align-items: center;
    justify-content: center;
    gap: 24px;
    margin-bottom: 12px;
    
    .section-line {
      width: 60px;
      height: 1px;
      background: linear-gradient(to right, transparent, $rose-gold, transparent);
    }
  }
  
  .section-title {
    font-size: 26px;
    font-weight: 400;
    color: $text-dark;
    margin: 0;
    letter-spacing: 4px;
  }
  
  .section-desc {
    text-align: center;
    color: $text-muted;
    font-size: 14px;
    margin: 0 0 32px;
    letter-spacing: 1px;
  }
  
  .section-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 28px;
    
    .section-header-left {
      display: flex;
      align-items: center;
      gap: 12px;
    }
    
    .section-badge {
      padding: 4px 12px;
      background: linear-gradient(135deg, $rose-gold, $rose-gold-light);
      color: #fff;
      font-size: 11px;
      font-weight: 600;
      border-radius: 4px;
      letter-spacing: 1px;
      
      &.new-badge {
        background: linear-gradient(135deg, $champagne, $champagne-light);
      }
    }
    
    .section-title {
      margin: 0;
      font-size: 24px;
    }
    
    .view-all {
      display: flex;
      align-items: center;
      gap: 6px;
      color: $rose-gold;
      text-decoration: none;
      font-size: 14px;
      transition: all 0.3s;
      
      &:hover {
        color: $rose-gold-dark;
        gap: 10px;
      }
    }
  }
  
  // 分类区域
  .categories {
    margin-bottom: 60px;
    padding: 40px 0;
    
    .category-grid {
      display: grid;
      grid-template-columns: repeat(6, 1fr);
      gap: 20px;
      
      .category-item {
        display: flex;
        flex-direction: column;
        align-items: center;
        gap: 14px;
        padding: 28px 16px;
        background: #fff;
        border-radius: 16px;
        cursor: pointer;
        transition: all 0.4s ease;
        border: 1px solid rgba(0, 0, 0, 0.04);
        position: relative;
        
        &:hover {
          transform: translateY(-6px);
          box-shadow: 0 12px 32px rgba(183, 110, 121, 0.15);
          
          .cat-arrow {
            opacity: 1;
            transform: translateX(0);
          }
        }
        
        .category-icon {
          width: 60px;
          height: 60px;
          border-radius: 50%;
          display: flex;
          align-items: center;
          justify-content: center;
          transition: all 0.3s;
          
          &.cat-style-1 {
            background: linear-gradient(135deg, $rose-gold, $rose-gold-light);
          }
          &.cat-style-2 {
            background: linear-gradient(135deg, $champagne, $champagne-light);
          }
          &.cat-style-3 {
            background: linear-gradient(135deg, #9D7B6B, #C4A594);
          }
          
          .el-icon {
            font-size: 26px;
            color: #fff;
          }
        }
        
        .cat-name {
          font-size: 15px;
          color: $text-dark;
          font-weight: 500;
        }
        
        .cat-arrow {
          position: absolute;
          bottom: 12px;
          right: 16px;
          color: $rose-gold;
          opacity: 0;
          transform: translateX(-8px);
          transition: all 0.3s;
        }
      }
    }
  }
  
  // 商品区域
  .hot-section, .new-section {
    margin-bottom: 60px;
  }
  
  .dress-grid {
    display: grid;
    grid-template-columns: repeat(4, 1fr);
    gap: 24px;
  }
  
  .dress-card {
    background: #fff;
    border-radius: 16px;
    overflow: hidden;
    border: 1px solid rgba(0, 0, 0, 0.04);
    transition: all 0.4s ease;
    
    &:hover {
      transform: translateY(-8px);
      box-shadow: 0 16px 40px rgba(183, 110, 121, 0.12);
      
      .dress-overlay {
        opacity: 1;
      }
      
      .dress-image {
        transform: scale(1.05);
      }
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
        top: 0;
        left: 0;
        right: 0;
        bottom: 0;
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
        top: 12px;
        left: 12px;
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
        
        .divider {
          color: #ddd;
        }
      }
    }
  }
  
  // 品牌保障
  .guarantee-section {
    margin-bottom: 60px;
    padding: 40px 0;
    
    .guarantee-grid {
      display: grid;
      grid-template-columns: repeat(4, 1fr);
      gap: 24px;
      
      .guarantee-item {
        display: flex;
        align-items: center;
        gap: 16px;
        padding: 24px;
        background: #fff;
        border-radius: 16px;
        border: 1px solid rgba(0, 0, 0, 0.04);
        transition: all 0.3s;
        
        &:hover {
          box-shadow: 0 8px 24px rgba(183, 110, 121, 0.1);
        }
        
        .guarantee-icon {
          font-size: 32px;
        }
        
        .guarantee-text {
          h4 {
            font-size: 15px;
            font-weight: 600;
            color: $text-dark;
            margin: 0 0 4px;
          }
          
          p {
            font-size: 12px;
            color: $text-muted;
            margin: 0;
          }
        }
      }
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

// 响应式布局
@media screen and (max-width: 1024px) {
  .home-page {
    .categories .category-grid {
      grid-template-columns: repeat(3, 1fr);
    }
    
    .dress-grid {
      grid-template-columns: repeat(3, 1fr);
    }
    
    .guarantee-section .guarantee-grid {
      grid-template-columns: repeat(2, 1fr);
    }
  }
}

@media screen and (max-width: 768px) {
  .home-page {
    .banner {
      padding: 70px 0;
      margin: -16px 0 40px;
      
      .banner-content {
        h1 {
          font-size: 32px;
          letter-spacing: 4px;
        }
        
        .banner-subtitle {
          font-size: 14px;
          margin-bottom: 20px;
        }
        
        .banner-features {
          flex-wrap: wrap;
          gap: 16px;
        }
        
        .banner-btn {
          padding: 14px 32px !important;
          font-size: 14px !important;
        }
      }
    }
    
    .section-title {
      font-size: 20px;
      letter-spacing: 2px;
    }
    
    .section-header-elegant {
      gap: 16px;
      
      .section-line {
        width: 40px;
      }
    }
    
    .categories {
      margin-bottom: 40px;
      padding: 24px 0;
      
      .category-grid {
        grid-template-columns: repeat(3, 1fr);
        gap: 12px;
        
        .category-item {
          padding: 20px 12px;
          
          .category-icon {
            width: 48px;
            height: 48px;
            
            .el-icon {
              font-size: 22px;
            }
          }
          
          .cat-name {
            font-size: 13px;
          }
        }
      }
    }
    
    .dress-grid {
      grid-template-columns: repeat(2, 1fr);
      gap: 16px;
    }
    
    .hot-section, .new-section {
      margin-bottom: 40px;
    }
    
    .guarantee-section .guarantee-grid {
      grid-template-columns: 1fr 1fr;
      gap: 12px;
      
      .guarantee-item {
        padding: 16px;
        
        .guarantee-icon {
          font-size: 24px;
        }
        
        .guarantee-text h4 {
          font-size: 14px;
        }
      }
    }
  }
}

@media screen and (max-width: 576px) {
  .home-page {
    .banner {
      padding: 50px 0;
      
      .banner-content {
        h1 {
          font-size: 26px;
          letter-spacing: 2px;
        }
        
        .banner-badge {
          font-size: 10px;
          padding: 6px 16px;
        }
        
        .banner-features {
          flex-direction: column;
          gap: 10px;
        }
      }
    }
    
    .categories .category-grid {
      grid-template-columns: repeat(2, 1fr);
    }
    
    .guarantee-section .guarantee-grid {
      grid-template-columns: 1fr;
    }
  }
}
</style>
