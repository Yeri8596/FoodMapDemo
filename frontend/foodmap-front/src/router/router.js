// 首頁
import Home from "@/views/Home.vue";
<<<<<<< HEAD
import Cart from "@/views/member/Cart.vue";
import CartOutside from "@/views/member/CartOutside.vue";
import MyOrders from "@/views/member/MyOrders.vue";
import StoreOrders from "@/views/store/StoreOrders.vue";
import { createRouter, createWebHistory } from "vue-router";
import Products from "@/views/products/Products.vue";
import Stores from "@/views/store/Stores.vue";
import DashboardHome from "@/views/admin/DashboardHome.vue";
import DashboardLayout from "@/components/layout/DashboardLayout.vue"; //佈局元件
import PublicLayout from "@/components/layout/PublicLayout.vue";
import Checkout from "@/views/member/Checkout.vue";
import MemberProfile from "@/views/member/MemberProfile.vue";
import MemberFavorites from "@/views/member/MemberFavorites.vue";
import UserLogin from "@/views/login/UserLogin.vue";
import CheckOutOK from "@/views/member/CheckOutOK.vue";
import SuperAdminDashboard from "@/views/superAdmin/SuperAdminDashboard.vue";
import SuperAdminLayout from "@/components/layout/SuperAdminLayout.vue";
import AddStoreForm from "@/components/stores/AddStoreForm.vue";
import ReviewTest from "@/views/store/ReviewTest.vue";
import ProductsAvailable from "@/views/products/ProductsAvailable.vue";
import DeletedProducts from "@/views/products/DeletedProducts.vue";
import EditStore from "@/views/admin/EditStore.vue";
import Menu from "@/views/products/Menu.vue";
=======
import Footer from "@/views/Footer.vue";
>>>>>>> feature0828/member

// login
import UserLogin from "@/views/login/UserLogin.vue";
import UserRegister from "@/views/login/UserRegister.vue";
import MemberLogin from "@/views/login/MemberLogin.vue";
import MemberRegister from "@/views/login/MemberRegister.vue";
import StoreLogin from "@/views/login/StoreLogin.vue";
import StoreRegister from "@/views/login/StoreRegister.vue";
<<<<<<< HEAD
// import test from "@/views/error/test.vue";
=======
// import StoreOrderDetail from "@/views/store/StoreOrderDetail.vue";

// admin
import AdminOrders from "@/views/admin/AdminOrders.vue";
import OrderDetail from "@/views/admin/OrderDetail.vue";
import EditStore from "@/views/admin/EditStore.vue";
import DashboardHome from "@/views/admin/DashboardHome.vue";
import SuperAdminDashboard from "@/views/super-admin/SuperAdminDashboard.vue";

// layout
import SuperAdminLayout from "@/components/layout/SuperAdminLayout.vue";
import DashboardLayout from "@/components/layout/DashboardLayout.vue"; //佈局元件
import PublicLayout from "@/components/layout/PublicLayout.vue";

// member
import Cart from "@/views/member/Cart.vue";
import CartOutside from "@/views/member/CartOutside.vue";
import MyOrders from "@/views/member/MyOrders.vue";
import CheckOutOK from "@/views/member/CheckOutOK.vue";
import Checkout from "@/views/member/Checkout.vue";
import MemberProfile from "@/views/member/MemberProfile.vue";
import MemberFavorites from "@/views/member/MemberFavorites.vue";
import Menu from "@/views/products/Menu.vue";

// product
import Products from "@/views/products/Products.vue";
import ProductsAvailable from "@/views/products/ProductsAvailable.vue";
import DeletedProducts from "@/views/products/DeletedProducts.vue";

// store
import Stores from "@/views/store/Stores.vue";
import AddStoreForm from "@/components/stores/AddStoreForm.vue";
// import StoreOrders from "@/views/store/StoreOrders.vue";
import { useAuthStore } from '@/stores/auth';

//other
import { createRouter, createWebHistory } from "vue-router";
>>>>>>> feature0828/member

//前台路由
const routes = [
    // 前台會員使用PublicLayout
    {
        path: '/',
        name: 'Main',
        component: PublicLayout,
        children: [
            {
                path: '/',
                name: 'Home',
                component: Home
            },
            {
                path: '', // 對應 /admin，顯示後台首頁
                name: 'DashboardHome',
                component: DashboardHome,
                meta: { requiresAuth: false, requiresMember: true }
            },
            {
                path: "/Footer",
                component: Footer,
                name: "Footer"
            },
            {
                path: "stores",
                component: Stores,
                name: "Stores",
                meta: { requiresAuth: false, requiresMember: true }
            },

            {
                path: "/stores/menu/:id?",
                component: Menu,
                name: "Menu"
            },
            {
                path: '/member/profile',
                component: MemberProfile,
                name: 'MemberProfile',
                meta: { requiresAuth: false, requiresMember: true },
            },
            {
                path: '/member/favorites',
                component: MemberFavorites,
<<<<<<< HEAD
                name: 'Favorites',
                meta: { requiresAuth: false, requiresMember: true },
=======
                name: 'MemberFavorites'
>>>>>>> feature0828/member
            },
            // {
            //     path: '/member/reviews',
            //     component: () => import('@/views/member/MyReviews.vue'),
            //     name: 'MyReviews'
            // },
            // {
            //     path: '/member/reserve',
            //     component: () => import('@/views/member/ReservationForm.vue'),
            //     name: 'ReservationForm'
            // },
            // {
            //     path: '/member/reservations',
            //     component: () => import('@/views/member/MemberReservations.vue'),
            //     name: 'MemberReservations'
            // },
            {
                path: "/member/orders",
                component: MyOrders,
                name: "MyOrders",
                meta: { requiresAuth: false, requiresMember: false, requiresStore: false }
            },
<<<<<<< HEAD
            {
                path: "/store/orders",
                component: StoreOrders,
                name: "StoreOrders",
                meta: { requiresAuth: false, requiresMember: false },
            },
=======

>>>>>>> feature0828/member
            {
                path: "/admin/orders",
                component: AdminOrders,
                name: "AdminOrders",
                meta: { requiresAuth: false, requiresMember: false },
            },
            {
                path: "/orderdetail/:id",
                component: OrderDetail,
                name: "OrderDetail",
                meta: { requiresAuth: false, requiresMember: false },
            },
            {
                path: "/cart/:memberId?/:storeId?",
                component: Cart,
                name: "Cart",
                meta: { requiresAuth: false, requiresMember: false }
            },
            {
                path: "/cart/outside",
                component: CartOutside,
                name: "CartOutside",
                meta: { requiresAuth: false, requiresMember: false}
            },
            {
                path: "/cart/checkout/:memberId?/:storeId?",
                component: Checkout,
                name: "CartCheckout",
                meta: { requiresAuth: false, requiresMember: false }
            }, {
                path: "/cart/checkoutOK",
                component: CheckOutOK,
                name: "CartCheckoutOK",
                meta: { requiresAuth: false, requiresMember: false },
            },
            {
                path: "/login/UserLogin",
                component: UserLogin,
                name: "UserLogin"
            },
            {
                path: "/AddStore",
                component: AddStoreForm,
                name: "AddStore"
            },
            {
<<<<<<< HEAD
                path: "/store/reviewTest",
                component: ReviewTest,
                name: "ReviewTest",
                meta: { requiresAuth: false, requiresMember: true },
            },
            {
=======
>>>>>>> feature0828/member
                path: "/login/UserRegister",
                component: UserRegister,
                name: "UserRegister",
            },
            {
                path: "/login/MemberLogin",
                component: MemberLogin,
                name: "MemberLogin"
            },
            {
                path: "/login/MemberRegister",
                component: MemberRegister,
                name: "MemberRegister",
            },
            {
                path: "/login/StoreLogin",
                component: StoreLogin,
                name: "StoreLogin"
            },
            {
                path: "/login/StoreRegister",
                component: StoreRegister,
                name: "StoreRegister",
            },
        ]
    },


    //後台路由
    {

        path: '/admin',
        component: DashboardLayout,
        children: [ // 巢狀路由，這些元件會被渲染到 DashboardLayout 的 <RouterView /> 中
            {
                path: '', // 對應 /admin，顯示後台首頁
                component: DashboardHome,
                name: 'DashboardHome',

            },
            {
                path: "stores",
                component: Stores,
                name: "Stores",
                meta: { requiresAuth: false, requiresStore: true }
            },
            {
                path: "products",
                component: Products,
                name: "Products",
                meta: { requiresAuth: false, requiresStore: true }
            },
            {
                path: "productsunavailable",
                component: ProductsAvailable,
                name: "ProductsAvailable"
            },
            {
                path: "deletedproducts",
                component: DeletedProducts,
                name: "DeletedProducts"
            },
            {
                path: "editstore",
                component: EditStore,
                name: "EditStore"
            },
            // {
<<<<<<< HEAD
            //     path: "error/Test",
            //     component: test,
            //     name: "test",
            // },
=======
            //     path: "/store/orders",
            //     component: StoreOrders,
            //     name: "StoreOrders"

            // },
            // {
            //     path: "/store/orders/detail/:id",
            //     component: StoreOrderDetail,
            //     name: "StoreOrdersDetail"

            // }
>>>>>>> feature0828/member
        ]
    },


    {
        path: '/superAdmin',        // 所有超級後台路徑前綴
        component: SuperAdminLayout, // 這一整組都使用 SuperAdminLayout 版面
        // [重要] 使用路由守衛來保護此區塊
        // beforeEnter: (to, from, next) => {
        //  TODO: 這裡需要您自己的驗證邏輯
        //  例如，檢查 sessionStorage 或 Pinia 中是否有「超級管理員」的 token 或角色
        // const isSuperAdmin = localStorage.getItem('user-role') === 'SUPER_ADMIN';
        // if (isSuperAdmin) {
        //     next(); // 身份符合，允許進入
        // }else {
        // [修正] 加上 else，確保身份不符時有地方去
        //         next('/Login/UserLogin'); 
        //     }
        // },
        children: [
            {
                path: '',
                component: SuperAdminDashboard,
                name: 'SuperAdminDashboard',
            },
            {
                path: "/superAdmin/storeManagement",
                component: Stores,
                name: "SuperAdminStores"
            },
        ]
    },

]
const router = createRouter({
    history: createWebHistory(),
    routes
});


// router.beforeEach((to) => {
//     const auth = useAuthStore();
//     if (to.meta.requiresAuth && !auth.isAuthed) {
//         return { path: '/login/UserLogin', query: { redirect: to.fullPath } };
//     }
//     if (to.meta.requiresStore && !auth.isStore) {
//         return { path: '/login/StoreLogin' };
//     }
//     if (to.meta.requiresMember && !auth.isMember) {
//         return { path: '/login/MemberLogin' };
//     }
//     if (to.meta.requiresAdmin && !auth.isAdmin) {
//         return { path: '/' };
//     }
// });

// 先寫跳轉登入 後續在分流角色

export default router;