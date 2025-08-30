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