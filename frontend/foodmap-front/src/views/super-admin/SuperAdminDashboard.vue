<template>
    <div>
        <h1 class="h2">總覽儀表板</h1>
        <p class="text-muted">整個平台的即時營運狀況摘要。</p>

        <div class="row g-4 mt-4">
        <div class="col-md-6 col-lg-3">
            <div class="card text-white bg-primary h-100">
                <div class="card-body">
                        <div class="d-flex justify-content-between align-items-center">
                        <i class="bi bi-people-fill fs-1"></i>
                        <div class="text-end">
                            <h3 v-if="!isLoading" class="card-title">{{ summary.totalUsers }}</h3>
                            <div v-else class="spinner-border spinner-border-sm text-white"></div>
                            <p class="card-text mb-0">總使用者數</p>
                        </div>
                    </div>
            </div>
            </div>
        </div>
        <div class="col-md-6 col-lg-3">
            <div class="card text-white bg-success h-100">
                <div class="card-body">
                        <div class="d-flex justify-content-between align-items-center">
                            <i class="bi bi-shop fs-1"></i>
                            <div class="text-end">
                                <h3 v-if="!isLoading" class="card-title">{{ summary.totalStores }}</h3>
                                <div v-else class="spinner-border spinner-border-sm text-white"></div>
                                <p class="card-text mb-0">總店家數</p>
                            </div>
                        </div>
                </div>
            </div>
        </div>
        <div class="col-md-6 col-lg-3">
            <div class="card text-dark bg-warning h-100"> <!-- 改這裡 -->
                <div class="card-body">
                    <div class="d-flex justify-content-between align-items-center">
                        <i class="bi bi-person fs-1"></i>
                        <div class="text-end">
                            <h3 v-if="!isLoading" class="card-title">{{ summary.totalMembers }}</h3>
                            <div v-else class="spinner-border spinner-border-sm text-dark"></div> <!-- 黃底文字要用深色 -->
                            <p class="card-text mb-0">會員數</p>
                        </div>
                    </div>
                </div>
            </div>
        </div>
        </div>
    </div>
</template>

<script>
import axios from '@/plugins/axios';
import Swal from 'sweetalert2';



export default {
name: 'SuperAdminDashboard',
    data() {
        return {
        summary: {
            totalUsers: 0,
            totalStores: 0,
            totalMembers: 0,
        },
            isLoading: false,
        };
    },
mounted() {
    this.isLoading = true;
    this.fetchAllSummaryData();
    },
methods: {
async fetchAllSummaryData() {
    this.isLoading = true;
    try {
        const [usersResponse,storesResponse, membersResponse] = await Promise.all([
                axios.get("/api/super-admin/GET/dashboard/users/summary") ,
                axios.get("/api/super-admin/GET/dashboard/stores/summary"), 
                axios.get("/api/super-admin/GET/dashboard/members/summary") ,
            ]);
        console.log("Users API 回傳:", usersResponse.data);
        this.summary.totalUsers = usersResponse.data.totalUsers;
        this.summary.totalStores = storesResponse.data.totalStores;
        this.summary.totalMembers = membersResponse.data.totalMembers;
    } catch (error) {
        console.error("獲取總覽數據失敗:", error);
        Swal.fire({
                icon: 'error',
                title: '無法讀取資料',
                text: '請稍後再試。',
            });
    } finally {
        this.isLoading = false;
            }
        }
    }
}
</script>