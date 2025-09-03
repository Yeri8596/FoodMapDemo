<script setup>
import { useCartStore } from '@/stores/cart';
import { defineProps, defineEmits, watch, ref, computed, onMounted } from 'vue';

const props = defineProps({
    visible: {
        type: Boolean,
        default: false
    },
    product: {
        type: Object,
        default: null
    },
    memberId: {
        type: [Number, String],
        required: true,
        default: null
    }

});

const emits = defineEmits(['close']);
const cartStore = useCartStore();

const quantity = ref(1);

watch(() => props.visible, async (newValue) => {
    if (newValue && props.product) {
        const qtyResponse = await cartStore.findQtyByMemberAndProduct(props.memberId, props.product.id);
        if (typeof qtyResponse === 'number') {
            quantity.value = qtyResponse;
        } else {
            quantity.value = 1
        }
    }
}, { immediate: true });

const productImg = computed(() => {
    return props.product.imageUrl;
});


const addQty = async () => {
    quantity.value++;
}

const minusQty = () => {
    if (quantity.value > 1) {
        quantity.value--;
    }

}

const closeModal = () => {
    emits('close');
}



const addToCart = async () => {

    await cartStore.addOrUpdateCartItem(props.memberId, props.product.id, quantity.value);

    closeModal();
}


console.log('傳入的商品物件:', props.product);
</script>
<template>



    <el-dialog :model-value="props.visible" @close="closeModal" :title="props.product ? props.product.name : '商品詳情'"
        width="30%" center>
        <div v-if="product" class="product-info-container">
            <div class="photo">
                <img :src="product.imageUrl" alt="商品圖片" style="width: 300px;">
            </div>
            <div class="product-content">
                <h3>{{ product.name }}</h3>
                <p>價格：$ {{ product.price }}</p>
                <p>數量：
                    <el-input-number v-model="quantity" :min="1" />
                </p>
            </div>
        </div>

        <template #footer>
            <span class="dialog-footer">
                <el-button @click="closeModal">取消</el-button>
                <el-button type="primary" @click="addToCart">加入購物車</el-button>
            </span>
        </template>
    </el-dialog>

</template>
<style scoped>
.modal-overlay {
    position: fixed;
    top: 0;
    left: 0;
    width: 100%;
    height: 100%;
    background-color: rgba(0, 0, 0, 0.5);
    display: flex;
    justify-content: center;
    align-items: center;
    z-index: 1000;
}

.product-info-container {
    /* 讓整個容器的內容都水平置中 */
    display: flex;
    flex-direction: column;
    align-items: center;
    /* 這會讓子元素（.photo 和 .product-content）置中 */
}

.photo {
    /* 移除這個區塊，它現在被父容器控制 */
    /* justify-content: center; */
    /* align-items: center; */
    margin-bottom: 20px;
    /* 在圖片和文字之間增加一些間距 */
}

.product-content {
    /* 讓文字內容區塊內的文字也置中 */
    text-align: center;
}
</style>