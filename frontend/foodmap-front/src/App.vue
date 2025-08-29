<script setup>
import "bootstrap/dist/css/bootstrap.min.css";
import "bootstrap/dist/js/bootstrap.bundle.min.js";
import { onMounted } from "vue";
import { useAuthStore } from "./stores/auth";

const auth = useAuthStore();

onMounted(() => {
  // 重整頁面時自動還原登入狀態 & 撈會員資料
  auth.initFromStorage();
});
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
