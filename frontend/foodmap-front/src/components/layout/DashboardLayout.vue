<script setup>
import Sidebar from '@/components/layout/Sidebar.vue';

</script>

<template>
    <div id="dashboard-layout">
        <Sidebar />
        <main class="main-content">
        <RouterView />
        </main>
    </div>
</template>

<style scoped>

body {
    background-color: #f8f9fa;
}


/*以下為後台布局*/
#dashboard-layout {
    display: flex;
}

.main-content {
  /* 關鍵：讓主內容區的左邊留出側邊欄的寬度 */
    margin-left: 250px; /* 這個值必須和 .sidebar 的 width 一樣 */
    flex-grow: 1; /* 佔滿剩餘的所有寬度 */
    padding: 2rem; /* 內容區的內邊距 */
    width: calc(100% - 250px);
}


</style>
