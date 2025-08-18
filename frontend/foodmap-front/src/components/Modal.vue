<template>
    <div v-if="show">
        <div class="modal-backdrop fade show"></div>
        
        <div class="modal fade show d-block" tabindex="-1">
        <div class="modal-dialog modal-dialog-centered">
            <div class="modal-content">

            <div class="modal-header">
                <slot name="header">
                <h5 class="modal-title">預設標題</h5>
                </slot>
                <button type="button" class="btn-close" @click="$emit('close')"></button>
            </div>

            <div class="modal-body">
                <slot name="body">
                這是預設的內容。
                </slot>
            </div>

            <div class="modal-footer">
                <slot name="footer">
                <button type="button" class="btn btn-secondary" @click="$emit('close')">關閉</button>
                </slot>
            </div>
            </div>
        </div>
        </div>
    </div>
</template>

<script>
export default {
    name: 'AppModal',
    // props 用來接收父元件傳來的狀態
    props: {
        // 'show' 是一個布林值，用來決定 Modal 是否顯示
        show: {
        type: Boolean,
        default: false,
        }
    },
    // emits 用來向父元件發送事件
    emits: ['close'],
}
</script>

<style scoped>
/* 確保 Modal 背景的 z-index 正確，使其覆蓋在頁面上方 */
.modal-backdrop {
    z-index: 1050;
}
.modal {
    z-index: 1055;
}
</style>