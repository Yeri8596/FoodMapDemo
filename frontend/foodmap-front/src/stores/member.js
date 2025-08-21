// // stores/member.js
// import { defineStore } from 'pinia'
// import axios from 'axios'

// export const useMemberStore = defineStore('member', {
//     state: () => ({
//         memberId: 2, // 先寫死，之後用 JWT 換掉
//         name: '',
//         avatarUrl: null
//     }),

//     actions: {
//         // 讀取會員資料
//         async fetchMember() {
//             try {
//                 const res = await axios.get(`http://localhost:8080/api/members/${this.memberId}`)
//                 this.name = res.data.name
//                 if (res.data.profilePicture) {
//                     this.avatarUrl = `data:image/jpeg;base64,${res.data.profilePicture}`
//                 } else {
//                     this.avatarUrl = '/src/assets/images/no_image_logo.png'
//                 }
//             } catch (err) {
//                 console.error('載入會員資料失敗', err)
//             }
//         },

//         // 更新大頭貼
//         updateAvatar(base64Data) {
//             this.avatarUrl = `data:image/jpeg;base64,${base64Data}`
//         }
//     }
// })
