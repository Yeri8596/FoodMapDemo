<script setup>
import Navigationbar from './views/Navigationbar.vue';
import "bootstrap/dist/css/bootstrap.min.css";
import "bootstrap/dist/js/bootstrap.bundle.min.js";
import Footer from './views/Footer.vue';

</script>

<template>
  <div>
    <navigationbar />
  </div>
  <div>
    <RouterView />
  </div>
  <div>
    <Footer />
  </div>

</template>

<style scoped></style>
