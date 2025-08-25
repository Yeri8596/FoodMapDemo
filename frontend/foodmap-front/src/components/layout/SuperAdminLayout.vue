<template>
    <div id="super-admin-layout">
        <SuperAdminSidebar />
        <main class="main-content">
        <RouterView />
        </main>
    </div>
</template>

<script>
import SuperAdminSidebar from '@/components/layout/SuperAdminSidebar.vue';

export default {
    name: 'SuperAdminLayout',
    components: {
        SuperAdminSidebar,
    },
};
</script>

<style scoped>
#super-admin-layout {
    display: flex;
}
.main-content {
    margin-left: 250px; /* 必須和 Sidebar 的寬度一樣 */
    flex-grow: 1;
    padding: 2rem;
    width: calc(100% - 250px);
}
</style>