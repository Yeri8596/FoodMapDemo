<script setup>
</script>

<template>
    <footer class="bg-light text-center py-4 mt-5 border-top">
        <div class="container">
            <!-- 品牌名稱 -->
            <p class="mb-1 fw-bold">食時相伴</p>
            <!-- 標語 -->
            <p class="mb-2 text-muted">好食光，好時光</p>
            <!-- 需要協助? -->
            <RouterLink class="mb-2 text-muted" :to="{ name: 'MessageToAdmin' }">聯繫我們</RouterLink>
                
            <!-- 版權聲明 -->
            <small class="text-muted">© 2025 食時相伴 | All Rights Reserved</small>
        </div>
    </footer>
</template>

<style scoped>
footer {
    font-size: 14px;
}
</style>
