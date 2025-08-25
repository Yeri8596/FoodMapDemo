<template>
    <nav class="sidebar sidebar-super-admin">
        <div class="sidebar-header">
        <a href="/super-admin" class="sidebar-brand">
            食時相伴
            <span class="badge bg-danger ms-2">超級後台</span>
        </a>
        </div>

        <ul class="nav flex-column">
        <li class="nav-item">
            <RouterLink to="/super-admin" class="nav-link">
            <i class="bi bi-speedometer2 me-2"></i> 總覽儀表板
            </RouterLink>
        </li>

        <li class="sidebar-heading">平台管理</li>
        <li class="nav-item">
            <RouterLink to="/super-admin/user-management" class="nav-link">
            <i class="bi bi-person-fill me-2"></i> 會員管理
            </RouterLink>
        </li>
        <li class="nav-item">
            <RouterLink to="/super-admin/store-management" class="nav-link">
            <i class="bi bi-shop-window me-2"></i> 店家管理
            </RouterLink>
        </li>
        <li class="nav-item">
            <RouterLink to="/super-admin/platform-analytics" class="nav-link">
            <i class="bi bi-chat-dots me-2"></i> 平台分析
            </RouterLink>
        </li>
        <li class="nav-item">
            <RouterLink to="/super-admin/system-settings" class="nav-link">
            <i class="bi bi-gear-fill me-2"></i> 系統設定
            </RouterLink>
        </li>
        </ul>
    </nav>
</template>

<script>
export default {
    name: 'SuperAdminSidebar',
};
</script>

<style scoped>
.sidebar-super-admin {
    width: 250px;
    height: 100vh;
    position: fixed;
    top: 0;
    left: 0;
    background-color: #343a40; /* 深色背景 */
    border-right: 1px solid #495057;
    padding: 1rem;
    overflow-y: auto;
}
.sidebar-brand {
    font-size: 1.5rem;
    font-weight: bold;
    color: #fff;
    text-decoration: none;
}
.sidebar-header {
    padding-bottom: 1rem;
    margin-bottom: 1rem;
    border-bottom: 1px solid #495057;
}
.sidebar-heading {
    font-size: 0.75rem;
    color: #adb5bd;
    padding: 0.5rem 0.75rem;
    margin-top: 1rem;
}
.nav-link {
    display: flex;
    align-items: center;
    padding: 0.75rem 1rem;
    color: #ced4da; /* 連結預設顏色 */
    border-radius: 6px;
}
.nav-link:hover {
    background-color: #495057;
    color: #fff;
}
.router-link-exact-active {
    background-color: #0d6efd; /* 藍色背景 */
    color: #fff;
    font-weight: bold;
}
</style>