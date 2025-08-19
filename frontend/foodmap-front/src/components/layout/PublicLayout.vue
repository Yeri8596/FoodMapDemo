<script setup>

import Navigationbar from '@/views/Navigationbar.vue';
import Footer from '@/views/Footer.vue';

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