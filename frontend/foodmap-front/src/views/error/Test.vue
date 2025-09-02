<!-- <template>
    
    
</template>
  
<script setup lang='ts'>
  import { decodeJwtPayload } from '@/util/JwtUtil';

// 假設你手上有一個 JWT 字串（例如開發除錯從後端回來的 data.token）
const token = 'eyJhbGciOiJIUzUxMiIsInR5cCI6IkpXVCJ9.eyJ1aWQiOiIxMjMiLCJ1c2VyVHlwZSI6Im1lbWJlciIsImV4cCI6MTY5MDAwMDAwMH0.SIGNATURE';
const payload = decodeJwtPayload(token);

if (payload) {
  console.log('uid:', payload.uid);             // 例如 "123"
  console.log('userType:', payload.userType);   // 例如 "member"
  console.log('exp:', new Date(payload.exp * 1000)); // 到期時間（秒 -> 毫秒）
} else {
  console.warn('無法解碼，token 可能格式錯誤');
}
</script>
  
<style>
  
</style> -->

  <!-- <script setup lang='ts'>
  import { reactive } from 'vue';
import vueRecaptcha from 'vue3-recaptcha2';
const instance_vueRecaptchaV2 = reactive({
  // 請換成你註冊的 SiteKey
  // Please change to your SiteKey.
  data_v2SiteKey: '6LfDz7srAAAAABx_0qYXGCvxLZjKDNLunA2JzScA',
  recaptchaVerified: (response_token: string) => {
    console.log(response_token);
    // 連接後端API，給後端進行認證
    // Connect to your Backend service.
  },
  recaptchaExpired: () => {
    // 驗證過期後進行的動作
    // After recaptcha is expired, the action you can do.
    console.log('驗證過期啦QAQ');
  },
  recaptchaFailed: () => {
    // 驗證失敗進行的動作
    // After recaptcha is failed, the action you can do.
  },
});


  </script>


<template>
  <vue-recaptcha
    :sitekey="instance_vueRecaptchaV2.data_v2SiteKey"
    size="normal"
    theme="light"
    hl="zh-TW"
    @verify="instance_vueRecaptchaV2.recaptchaVerified"
    @expire="instance_vueRecaptchaV2.recaptchaExpired"
    @fail="instance_vueRecaptchaV2.recaptchaFailed"
  />
</template>
  
  
<style>
  
</style> -->

<template>
  <div>
    <h2>reCAPTCHA 測試</h2>

    <!-- reCAPTCHA 驗證框 -->
    <div
      class="g-recaptcha"
      data-sitekey="6LfDz7srAAAAABx_0qYXGCvxLZjKDNLunA2JzScA"
    ></div>

    <button @click="verifyCaptcha">送出驗證</button>
  </div>
</template>

<script >
import api from "@/plugins/axios";

export default {
  methods: {
    async verifyCaptcha() {
      const token = grecaptcha.getResponse(); // 取得 reCAPTCHA token
      if (!token) {
        alert("請先完成驗證！");
        return;
      }

      try {
        const res = await api.post("/api/recaptchaOnly", {
          recaptchaToken: token,
        });
        alert("後端回應: " + JSON.stringify(res.data));
      } catch (err) {
        console.error(err);
        alert("後端錯誤");
      }
    },
  },
};
</script>

<!-- reCAPTCHA 必須載入 -->
<!-- <script src="https://www.google.com/recaptcha/api.js" async defer></script> -->

