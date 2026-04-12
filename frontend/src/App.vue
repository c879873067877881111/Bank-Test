<script setup>
import { ref, onMounted } from 'vue'
import { useLikeList } from './composables/useLikeList.js'
import { useToast } from './composables/useToast.js'
import { getCurrentUser } from './api/likeList.js'
import LikeListForm from './components/LikeListForm.vue'
import LikeListTable from './components/LikeListTable.vue'
import ToastContainer from './components/ToastContainer.vue'

const listRef = ref(null)  // 清單元件參考，用於觸發重新載入
const user = ref(null)     // 目前登入使用者資訊

const { createLike } = useLikeList()
const { success, fail } = useToast()

// 頁面載入時取得使用者資訊，顯示於導覽列
onMounted(async () => {
  try {
    const res = await getCurrentUser()
    user.value = res.data
  } catch (err) {
    console.error('無法取得使用者資訊', err)
  }
})

// 新增成功後通知並重新載入清單
async function onSaved({ data }) {
  try {
    await createLike(data)
    success('商品新增成功')
    listRef.value?.fetchLikes()
  } catch (err) {
    fail(err.response?.data?.message || '新增失敗')
  }
}
</script>

<template>
  <header class="l-header">
    <div class="l-header__whiteBlock">
      <div class="l-header__wrap">
        <div class="l-header__logo">
          <span class="logo-icon">$</span>
          <span class="logo-text">金融商品喜好紀錄系統</span>
        </div>
        <div class="l-header__right">
          <template v-if="user">
            <span class="right-link">{{ user.email }}</span>
            <span class="right-divider"></span>
            <span class="right-link">帳號 {{ user.account }}</span>
          </template>
        </div>
      </div>
    </div>
    <nav class="l-header__nav">
      <div class="l-header__wrap">
        <ul class="nav-list">
          <li class="nav-item active">喜好商品管理</li>
        </ul>
        <div v-if="user" class="nav-user">
          <div class="nav-user__avatar">{{ user.user_name?.charAt(0) }}</div>
          <span class="nav-user__name">{{ user.user_name }}</span>
        </div>
      </div>
    </nav>
  </header>

  <main class="l-main">
    <LikeListForm @saved="onSaved" />
    <LikeListTable ref="listRef" />
  </main>

  <ToastContainer />
</template>

<style>
/* ===== Header ===== */
.l-header {
  position: sticky;
  top: 0;
  z-index: 100;
  width: 100%;
}
.l-header__wrap {
  max-width: 1140px;
  margin: 0 auto;
  padding: 0 20px;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

/* 白色區塊 */
.l-header__whiteBlock {
  width: 100%;
  background: #ffffff;
  border-bottom: 1px solid #ebebeb;
}
.l-header__whiteBlock .l-header__wrap {
  height: 60px;
}
.l-header__logo {
  display: flex;
  align-items: center;
  gap: 10px;
}
.logo-icon {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 36px;
  height: 36px;
  background: var(--primary-deep);
  color: #ffffff;
  border-radius: 8px;
  font-size: 20px;
  font-weight: 700;
}
.logo-text {
  font-size: 20px;
  font-weight: 700;
  color: var(--primary-deep);
  letter-spacing: 0.5px;
}
.l-header__right {
  display: flex;
  align-items: center;
  gap: 12px;
  font-size: 13px;
}
.right-link {
  color: var(--text-light);
  cursor: default;
}
.right-divider {
  width: 1px;
  height: 14px;
  background: var(--border);
}

/* 綠色導覽列（與 th 同色 --primary-dark） */
.l-header__nav {
  width: 100%;
  background: var(--primary-dark);
  box-shadow: 0 2px 6px rgba(0, 0, 0, 0.12);
}
.l-header__nav .l-header__wrap {
  height: 48px;
}
.nav-list {
  list-style: none;
  display: flex;
  gap: 4px;
  margin: 0;
  padding: 0;
  height: 100%;
}
.nav-item {
  display: flex;
  align-items: center;
  padding: 0 20px;
  font-size: 15px;
  font-weight: 500;
  color: rgba(255, 255, 255, 0.75);
  cursor: pointer;
  position: relative;
  transition: color 0.2s;
}
.nav-item:hover { color: #ffffff; }
.nav-item.active { color: #ffffff; font-weight: 600; }
.nav-item.active::after {
  content: '';
  position: absolute;
  bottom: 0;
  left: 16px;
  right: 16px;
  height: 3px;
  background: #ffffff;
  border-radius: 3px 3px 0 0;
}
.nav-user {
  display: flex;
  align-items: center;
  gap: 8px;
}
.nav-user__avatar {
  width: 30px;
  height: 30px;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.2);
  color: #ffffff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 14px;
  font-weight: 600;
}
.nav-user__name {
  color: #ffffff;
  font-size: 14px;
  font-weight: 500;
}

/* ===== Main ===== */
.l-main {
  max-width: 1140px;
  margin: 0 auto;
  padding: 24px 20px 40px;
}
</style>
