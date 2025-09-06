<script setup>
</script>

<template>
  <footer class="site-footer">
    <div class="container">
      <!-- 品牌名稱 -->
      <p class="brand">食時相伴</p>
      <!-- 標語 -->
      <p class="slogan">食時相伴，與你時時相伴</p>
      <!-- 版權聲明 -->
      <small class="copyright">© 2025 食時相伴 ｜ All Rights Reserved</small>
    </div>
  </footer>
</template>

<style scoped>
.site-footer {
  background-color: #fffdf9;        /* 柔米色背景 */
  border-top: 1px solid #f1e8da;    /* 淡米線條 */
  padding: 2rem 1rem;
  text-align: center;
  font-family: "Microsoft JhengHei", "PingFang TC", sans-serif;
}

.site-footer .brand {
  font-size: 1.2rem;
  font-weight: 700;
  color: #5c3d2e;                   /* 深咖啡字 */
  margin-bottom: 0.3rem;
}

.site-footer .slogan {
  font-size: 0.95rem;
  color: #c87a3a;                   /* 橘棕點綴色 */
  margin-bottom: 0.6rem;
  font-weight: 500;
}

.site-footer .copyright {
  font-size: 0.8rem;
  color: #8a8175;                   /* 淡灰咖啡 */
}

.site-footer .container {
  max-width: 500px;   /* 可改 800px / 1200px 看需求 */
  margin: 0 auto;     /* 置中 */
}
</style>
