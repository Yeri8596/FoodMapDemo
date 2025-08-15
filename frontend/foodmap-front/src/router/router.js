import AdminOrders from "@/views/admin/AdminOrders.vue";
import Footer from "@/views/Footer.vue";
import Home from "@/views/Home.vue";
import MyOrders from "@/views/member/MyOrders.vue";
import StoreOrders from "@/views/store/StoreOrders.vue";
import { createRouter,createWebHistory } from "vue-router";



const routes=[
    {
        path: "/",
        component: Home,
        name: "Home"
    },
    {
        path: "/Footer",
        component: Footer,
        name: "Footer"
    }
    ,
    {
        path: "/member/orders",
        component: MyOrders,
        name: "MyOrders"
    }
    ,
    {
        path: "/store/orders",
        component: StoreOrders,
        name: "StoreOrders"
    },
    {
        path: "/admin/orders",
        component: AdminOrders,
        name: "AdminOrders"
    }
]

const route = createRouter({
    history:createWebHistory(),
    routes
});

export default route;