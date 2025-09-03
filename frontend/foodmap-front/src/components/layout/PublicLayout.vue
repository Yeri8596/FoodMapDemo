<script setup>


import Footer from '@/views/Footer.vue';
import Navigationbar from './Navigationbar.vue';

</script>


<template>

    <div>
        <Navigationbar />
    </div>

    <div class="container mt-4">
        <RouterView />
    </div>

    <div>
        <Footer />
    </div>
</template>



<style></style>