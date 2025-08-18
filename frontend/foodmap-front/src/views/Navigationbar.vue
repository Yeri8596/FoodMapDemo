<template>
    <nav class="navbar navbar-expand-lg bg-body-tertiary">
        <div class="container-fluid">
            <RouterLink class="navbar-brand" to="/">食時相伴</RouterLink>
            <button class="navbar-toggler" type="button" data-bs-toggle="collapse" data-bs-target="#navbarNavDropdown"
                aria-controls="navbarNavDropdown" aria-expanded="false" aria-label="Toggle navigation">
                <span class="navbar-toggler-icon"></span>
            </button>
            <div class="collapse navbar-collapse" id="navbarNavDropdown">
                <ul class="navbar-nav">

                    <li class="nav-item dropdown">
                        <a class="nav-link dropdown-toggle" href="#" role="button" data-bs-toggle="dropdown"
                            aria-expanded="false">
                            會員前台
                        </a>
                        <ul class="dropdown-menu">
                            <li>
                                <RouterLink class="dropdown-item" to="/">首頁</RouterLink>
                            </li>
                            <li>
                                <RouterLink class="dropdown-item" to="/">瀏覽商品</RouterLink>
                            </li>
                            <li>
                                <RouterLink class="dropdown-item" :to="{ name: 'CartOutside' }">購物車</RouterLink>
                            </li>
                            <li>
                                <RouterLink class="dropdown-item" to="/">會員管理</RouterLink>
                            </li>
                            <li>
                                <RouterLink class="dropdown-item" :to="{ name: 'MyOrders' }">訂單管理</RouterLink>
                            </li>
                            <li>
                                <RouterLink class="dropdown-item" to="/">我的收藏店家</RouterLink>
                            </li>
                        </ul>
                    </li>

                    <li class="nav-item dropdown">
                        <a class="nav-link dropdown-toggle" href="#" role="button" data-bs-toggle="dropdown"
                            aria-expanded="false">
                            商家前台
                        </a>
                        <ul class="dropdown-menu">
                            <li>
                                <RouterLink class="dropdown-item" :to="{ name: 'Home' }">商家管理</RouterLink>
                            </li>
                            <li>
                                <RouterLink class="dropdown-item" to="/">商品管理</RouterLink>
                            </li>
                            <li>
                                <RouterLink class="dropdown-item" :to="{ name: 'StoreOrders' }">訂單管理</RouterLink>
                            </li>
                        </ul>
                    </li>

                    <li class="nav-item dropdown">
                        <a class="nav-link dropdown-toggle" href="#" role="button" data-bs-toggle="dropdown"
                            aria-expanded="false">
                            管理員前台
                        </a>
                        <ul class="dropdown-menu">
                            <li>
                                <RouterLink class="dropdown-item" :to="{ name: 'Home' }">會員管理</RouterLink>
                            </li>
                            <li>
                                <RouterLink class="dropdown-item" to="/">商家管理</RouterLink>
                            </li>
                            <li>
                                <RouterLink class="dropdown-item" to="/">商品管理</RouterLink>
                            </li>
                            <li>
                                <RouterLink class="dropdown-item" :to="{ name: 'AdminOrders' }">訂單管理</RouterLink>
                            </li>
                            <li>
                                <RouterLink class="dropdown-item" :to="{ name: 'Home' }">評論管理</RouterLink>
                            </li>
                        </ul>
                    </li>
                </ul>
            </div>
        </div>
    </nav>
</template>

<script setup>
import Home from './Home.vue';


</script>

<style></style>