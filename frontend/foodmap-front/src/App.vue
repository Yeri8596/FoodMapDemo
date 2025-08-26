<script setup>
import "bootstrap/dist/css/bootstrap.min.css";
import "bootstrap/dist/js/bootstrap.bundle.min.js";

// import Sidebar from "./views/admin/Sidebar.vue";
// import Sidebar from "./components/layout/Sidebar.vue";
// import PublicLayout from "./components/layout/PublicLayout.vue";
// import Navigationbar from "./views/Navigationbar.vue";
</script>

<template>
  <div>
    <!-- 使用 slot props 包住 RouterView -->
    <router-view v-slot="{ Component }">
      <!-- 快取 DashboardHome -->
      <keep-alive include="DashboardHome">
        <component :is="Component" />
      </keep-alive>
    </router-view>
  </div>
</template>

<style scoped></style>
