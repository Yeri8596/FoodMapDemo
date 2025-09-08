// 首頁
import Home from "@/views/Home.vue";
import Footer from "@/views/Footer.vue";

// login
import UserLogin from "@/views/login/UserLogin.vue";
import UserRegister from "@/views/login/UserRegister.vue";
import MemberLogin from "@/views/login/MemberLogin.vue";
import MemberRegister from "@/views/login/MemberRegister.vue";
import StoreLogin from "@/views/login/StoreLogin.vue";
import StoreRegister from "@/views/login/StoreRegister.vue";
import AdminLogin from "@/views/login/AdminLogin.vue";

// admin
import AdminOrders from "@/views/admin/AdminOrders.vue";
import OrderDetail from "@/views/admin/OrderDetail.vue";
import EditStore from "@/views/admin/EditStore.vue";
import DashboardHome from "@/views/admin/DashboardHome.vue";
import SuperAdminDashboard from "@/views/superAdmin/SuperAdminDashboard.vue";
import StoreApproval from "@/views/superAdmin/StoreApproval.vue";
import SALoginAudit from "@/views/superAdmin/SALoginAudit.vue";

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
import MyReservations from "@/views/member/MyReservations.vue";
import MyReviews from "@/views/member/MyReviews.vue";
import SAMember from "@/views/superAdmin/SAMember.vue";


// product
import Menu from "@/views/products/Menu.vue";
import Products from "@/views/products/Products.vue";
import ProductsAvailable from "@/views/products/ProductsAvailable.vue";
import DeletedProducts from "@/views/products/DeletedProducts.vue";

// store
import Stores from "@/views/store/Stores.vue";
import StoreOrders from "@/views/store/StoreOrders.vue";
import AddStoreForm from "@/components/stores/AddStoreForm.vue";
// import StoreOrders from "@/views/store/StoreOrders.vue";
// import StoreOrderDetail from "@/views/store/StoreOrderDetail.vue";
import StoreReviews from "@/components/stores/StoreReviews.vue";
import StoreAdminReservations from "@/views/store/StoreAdminReservations.vue";
import StoreAdminOrdersHistory from "@/views/store/StoreAdminOrdersHistory.vue"
import StoreAdminOrders from "@/views/store/StoreAdminOrders.vue";

//other
import { createRouter, createWebHistory } from "vue-router";
import { name } from "dayjs/locale/zh-tw";
import MessageToAdmin from "@/views/MessageToAdmin.vue";
import { Component } from "lucide-vue-next";

//error
import Error403 from "@/views/error/Error403.vue";
import Test from "@/views/error/Test.vue";
import MapView from "@/views/member/MapView.vue";
// import test from "@/views/error/test.vue";
import { useAuthStore } from '@/stores/auth';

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
                meta: { requiresAuth: false, requiresMember: false }
            },
            {
                path: "/stores/menu/:id?",
                component: Menu,
                name: "Menu",
                meta: { requiresAuth: false, requiresMember: false } //調整預設公開by 博文
            },
            // ================== 消費者區塊 ======================
            {
                path: '/member/profile',
                component: MemberProfile,
                name: 'MemberProfile',
                meta: { requiresAuth: true, requiresMember: true },
            },
            {
                path: '/member/reservations',
                component: MyReservations,
                name: 'MyReservations',
                meta: { requiresAuth: true, requiresMember: true }
            },
            {
                path: "/member/orders",
                component: MyOrders,
                name: "MyOrders",
                meta: { requiresAuth: true, requiresMember: true, requiresStore: false }
            },
            {
                path: "/member/MemberFavorites",
                component: MemberFavorites,
                name: "MemberFavorites",
                meta: { requiresAuth: true, requiresMember: true }
            },
            {
                path: "/member/MyReviews",
                component: MyReviews,
                name: "MyReviews",
                meta: { requiresAuth: true, requiresMember: true }
            },
            {
                path: "/member/map",
                component: MapView,
                name: "MemberMap",
                meta: { requiresAuth: true, requiresMember: true }
            },
            // ================== 消費者區塊 ======================
            {
                path: "/store/orders",
                component: StoreOrders,
                name: "StoreOrders",
                meta: { requiresAuth: true, requiresMember: false, requiresStore: true },
            },
            {
                path: "/cart/:memberId?/:storeId?",
                component: Cart,
                name: "Cart",
                meta: { requiresAuth: true, requiresMember: false }
            },
            {
                path: "/cart/outside",
                component: CartOutside,
                name: "CartOutside",
                meta: { requiresAuth: false, requiresMember: false }
            },
            {
                path: "/cart/checkout/:memberId?/:storeId?",
                component: Checkout,
                name: "CartCheckout",
                meta: { requiresAuth: true, requiresMember: false }
            }, {
                path: "/cart/checkoutOK",
                component: CheckOutOK,
                name: "CartCheckoutOK",
                meta: { requiresAuth: true, requiresMember: false },
            },
            {
                path: "/login/UserLogin",
                component: UserLogin,
                name: "UserLogin"
            },
            {
                path: "/login/AdminLogin",
                component: AdminLogin,
                name: "AdminLogin"
            },
            {
                path: "/AddStore",
                component: AddStoreForm,
                name: "AddStore"
            },
            {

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
            {
                path: "MessageToAdmin",
                component: MessageToAdmin,
                name: "MessageToAdmin",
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
                meta: { requiresAuth: true, requiresStore: true }
            },
            {
                path: "stores",
                component: Stores,
                name: "Stores",
                meta: { requiresAuth: true, requiresStore: true }
            },
            {
                path: "products",
                component: Products,
                name: "Products",
                meta: { requiresAuth: true, requiresStore: true }
            },
            {
                path: "productsunavailable",
                component: ProductsAvailable,
                name: "ProductsAvailable",
                meta: { requiresAuth: true, requiresStore: true }
            },
            {
                path: "deletedproducts",
                component: DeletedProducts,
                name: "DeletedProducts",
                meta: { requiresAuth: true, requiresStore: true }
            },
            {
                path: "editstore",
                component: EditStore,
                name: "EditStore",
                meta: { requiresAuth: true, requiresStore: true }
            },
            {
                path: '/store/reviews',
                name: 'StoreReviews',
                component: StoreReviews,
                meta: { requiresAuth: true }
            },
            // {
            //     path: "error/Test",
            //     component: test,
            //     name: "test",
            // },
            // {
            //     path: "/store/orders",
            //     component: StoreOrders,
            //     name: "StoreOrders"
            // },
            // {
            //     path: "/store/orders/detail/:id",
            //     component: StoreOrderDetail,
            //     name: "StoreOrdersDetail"
            //     meta: { requiresAuth: true, requiresStore: true }
            // }

            {
                path: "storeadminordershistory",
                component: StoreAdminOrdersHistory,
                name: "StoreAdminOrdersHistory"

            },
            {
                path: "storeadminorders",
                component: StoreAdminOrders,
                name: "StoreAdminOrders"
            },
            {
                path: "storeadminreservations",
                component: StoreAdminReservations,
                name: "storeAdminReservations"
            }
        ]
    },


    // Error 報錯頁面
    {
        path: '/error',
        component: PublicLayout,
        children: [
            {
                path: "Error403",
                component: Error403,
                name: "Error403",
            },
            {
                path: "Test",
                component: Test,
                name: "Test",
            },
        ]
    },

    {
        path: '/super-admin',        // 所有超級後台路徑前綴
        component: SuperAdminLayout, // 這一整組都使用 SuperAdminLayout 版面
        children: [
            {
                path: '',
                component: SuperAdminDashboard,
                name: 'SuperAdminDashboard',
                meta: { requiresAuth: true, requiresAdmin: true }
            },
            {
                path: "storeManagement",
                component: Stores,
                name: "SuperAdminStores",
                meta: { requiresAuth: true, requiresAdmin: true }
            },
            {
                path: "storeApproval",
                component: StoreApproval,
                name: "StoreApproval",
                meta: { requiresAuth: true, requiresAdmin: true }
            },
            {
                path: "SAMember",
                component: SAMember,
                name: "SAMember",
                meta: { requiresAuth: true, requiresAdmin: true }
            },
            {
                path: "AdminOrders",
                component: AdminOrders,
                name: "AdminOrders",
                meta: { requiresAuth: true, requiresStore: false },
            },
            {
                path: "SALoginAudit",
                component: SALoginAudit,
                name: "SALoginAudit",
                meta: { requiresAuth: true, requiresAdmin: true },
            },
            {
                path: "/orderdetail/:id",
                component: OrderDetail,
                name: "OrderDetail",
                meta: { requiresAuth: true, requiresMember: false },
            }
        ]
    },

]
const router = createRouter({
    history: createWebHistory(),
    routes
});

//  onMount
router.beforeEach((to) => {

    const auth = useAuthStore();


    // if (to.meta.requiresAuth && !auth.isAuthed) {

    //     console.log()
    //     return { path: "/login/UserLogin", query: { redirect: to.fullPath } };
    // }

    if (to.meta.requiresStore && !auth.isStore) {
        if (auth.isAuthed) {
            return { path: "/error/Error403" };
            // return { redirect: '/' };
        } else {
            return { path: "/login/StoreLogin" };
        }
    }

    if (to.meta.requiresMember && !auth.isMember) {
        if (auth.isAuthed) {
            return { path: "/error/Error403" };
            // return { redirect: '/' };
        } else {
            return { path: "/login/MemberLogin" };
        }
    }



    if (to.meta.requiresAdmin && !auth.isAdmin) {
        return { path: '/' };
    }
});


// 先寫跳轉登入 後續在分流角色

export default router;