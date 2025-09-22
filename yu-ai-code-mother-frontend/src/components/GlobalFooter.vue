<template>
  <div class="global-footer">
    <div class="footer-content">
      <p class="copyright">
        © {{ currentYear }} 大鱼原创项目 - 版权所有
      </p>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'

// 获取当前年份
const currentYear = computed(() => {
  return new Date().getFullYear()
})
</script>

<style scoped>
.global-footer {
  width: 100%;
  background: #001529;
  color: rgba(255, 255, 255, 0.65);
}

.footer-content {
  max-width: 1200px;
  margin: 0 auto;
  padding: 16px 24px;
  text-align: center;
}

.copyright {
  margin: 0;
  font-size: 14px;
  line-height: 1.5;
  color: rgba(255, 255, 255, 0.65);
}

/* 响应式设计 */
@media (max-width: 768px) {
  .footer-content {
    padding: 16px 12px;
  }
  
  .copyright {
    font-size: 12px;
  }
}
</style> 