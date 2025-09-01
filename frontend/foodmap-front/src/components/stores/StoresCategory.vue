<template>
    <div class="w-100">
        <label for="category-select" class="form-label">店家類別：</label>
        <select
            id="category-select"
            class="form-select form-input w-100"
            :value="modelValue"
            @change="onCategoryChange"
            v-bind="$attrs"
            >
        <!-- 用空字串代表「所有類別」 -->
            <option value="">所有類別</option>
            <option v-for="category in categories" :key="category.id" :value="category.id">
                {{ category.name }}
            </option>
        </select>
    </div>
</template>

<script>
export default {
    name: 'StoresCategory',
    inheritAttrs: false, // ✅ 停止把 attrs 掛到根元素(div)，改由我們手動丟給 select
    props: {
    categories: { type: Array, required: true, default: () => [] },
    modelValue: { type: [Number, String, null], default: null },
    },
    emits: ['update:modelValue'],
    methods: {
    onCategoryChange(event) {
      const raw = event.target.value;          // HTML 來的一律是字串
      // 空字串→null；純數字字串→Number；其餘保留原字串
        const value = raw === '' ? null : (/^\d+$/.test(raw) ? Number(raw) : raw);
        this.$emit('update:modelValue', value);
    },
    },
};
</script>

<style scoped>
.form-select.form-input {
    height: 42px;
    border-radius: 10px;
    border: 1px solid #ffb74d;
    background-color: #fff;
    font-size: .95rem;
    transition: all .2s ease;
}
.form-select.form-input:focus {
    border-color: #ff9800;
    box-shadow: 0 0 8px rgba(255,152,0,.3);
}
</style>
