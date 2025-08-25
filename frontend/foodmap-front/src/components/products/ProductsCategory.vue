<template>
    <div class="mb-0">
        <label for="category-select" class="form-label mb-1">篩選商品類別：</label>
        <select id="category-select" class="form-select" :value="modelValue" @change="onCategoryChange">
        <option :value="null">所有類別</option>
        <option v-for="category in categories" :key="category.id" :value="category.id">
            {{ category.name }}
        </option>
        </select>
    </div>
</template>

<script>
export default {
    name: 'ProductsCategory',
    props: {// 1. 透過 props 接收從父元件傳來的資料
        categories: {// 類別列表，用於生成選項
        type: Array,
        required: true,
        default: () => [],
        },
        
    modelValue: {// 接收 v-model 綁定的值
        type: [Number, String, null], //可以是數字 (ID) 或 null (所有類別)
        default: null,
        },
    },

    emits: ['update:modelValue'],  // 2. 聲明這個元件會發出的事件
    methods: {// 3. 當使用者選擇新選項時，觸發此方法
    onCategoryChange(event) {
      // 透過 emit 發出 'update:modelValue' 事件，並將新的值傳回給父元件
      // 這是實現 v-model 綁定的關鍵
      // event.target.value 會是選中的 option 的 value
      // 因為 html 的 value 是字串，我們可能需要轉成數字或保留 null
        const value = event.target.value === '' ? null : Number(event.target.value);
        this.$emit('update:modelValue', value);
        },
    },
};
</script>

<style scoped> /* scoped 確保樣式只作用於此元件 */
.form-select {
    height: 42px;
    font-size: 0.95rem;
    padding: 0.375rem 0.75rem;
}
</style>