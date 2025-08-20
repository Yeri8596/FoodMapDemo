<script setup>
import "bootstrap/dist/css/bootstrap.min.css";
import "bootstrap/dist/js/bootstrap.bundle.min.js";


import Sidebar from "./components/admin/Sidebar.vue";
import PublicLayout from "./components/layout/PublicLayout.vue";
import Navigationbar from "./views/Navigationbar.vue";

</script>

<template>

  <div>

    <div>
      <RouterView />
    </div>

  </div>



</template>

<style scoped></style>
