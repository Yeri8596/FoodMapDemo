<script setup>
import "bootstrap/dist/css/bootstrap.min.css";
import "bootstrap/dist/js/bootstrap.bundle.min.js";

// import Sidebar from "./views/admin/Sidebar.vue";
import Sidebar from "./components/layout/Sidebar.vue";
import PublicLayout from "./components/layout/PublicLayout.vue";
import Navigationbar from "./views/Navigationbar.vue";

</script>

<template>

  <div>
    <keep-alive include="DashboardHome">
      <RouterView />
    </keep-alive>
  </div>

</template>

<style scoped></style>
