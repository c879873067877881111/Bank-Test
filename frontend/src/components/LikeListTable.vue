<script setup>
import { ref, computed, onMounted } from 'vue'
import { useLikeList } from '../composables/useLikeList.js'
import { useToast } from '../composables/useToast.js'
import EditDialog from './EditDialog.vue'

const { likes, loading, error, fetchLikes, removeLike, editLike } = useLikeList()
const { success, fail } = useToast()

// 篩選條件
const searchName = ref('')
const priceMin = ref('')
const priceMax = ref('')
const feeRateFilter = ref('all')

// 編輯彈窗
const editDialogVisible = ref(false)
const editTarget = ref(null)

// 刪除確認
const deleteConfirmVisible = ref(false)
const deleteTarget = ref(null)

const feeRateOptions = [
  { value: 'all', label: '不限' },
  { value: 'lte30', label: '30% 以下' },
  { value: '31to50', label: '31% ~ 50%' },
  { value: 'gt50', label: '50% 以上' }
]

const hasActiveFilter = computed(() => {
  return searchName.value.trim() || priceMin.value || priceMax.value || feeRateFilter.value !== 'all'
})

// 價格區間驗證：最高價必須 >= 最低價
const priceRangeInvalid = computed(() => {
  if (priceMin.value === '' || priceMax.value === '') return false
  return Number(priceMax.value) < Number(priceMin.value)
})

// 前端篩選（產品名稱、價格區間、手續費率）
const filteredLikes = computed(() => {
  let result = likes.value

  // 產品名稱：關鍵字模糊搜尋（不分大小寫）
  const keyword = searchName.value.trim().toLowerCase()
  if (keyword) {
    result = result.filter(item => item.productName.toLowerCase().includes(keyword))
  }

  // 價格區間：最高價 < 最低價時忽略最高價條件
  const min = priceMin.value === '' ? null : Number(priceMin.value)
  const max = priceMax.value === '' ? null : Number(priceMax.value)
  const validRange = min !== null && max !== null ? max >= min : true
  if (min !== null) {
    result = result.filter(item => Number(item.price) >= min)
  }
  if (max !== null && validRange) {
    result = result.filter(item => Number(item.price) <= max)
  }

  // 手續費率：依區間分類篩選
  if (feeRateFilter.value !== 'all') {
    result = result.filter(item => {
      const rate = Number(item.feeRate) * 100
      if (feeRateFilter.value === 'lte30') return rate <= 30
      if (feeRateFilter.value === '31to50') return rate > 30 && rate <= 50
      if (feeRateFilter.value === 'gt50') return rate > 50
      return true
    })
  }

  return result
})

// 清除所有篩選條件
function clearFilters() {
  searchName.value = ''
  priceMin.value = ''
  priceMax.value = ''
  feeRateFilter.value = 'all'
}

// 價格輸入過濾：只允許數字和小數點
function filterPriceInput(field, e) {
  let val = e.target.value.replace(/[^\d.]/g, '')
  const parts = val.split('.')
  if (parts.length > 2) val = parts[0] + '.' + parts.slice(1).join('')
  if (field === 'min') { priceMin.value = val } else { priceMax.value = val }
}

// 編輯
function openEdit(item) {
  editTarget.value = { ...item }
  editDialogVisible.value = true
}

async function handleEditConfirm({ sn, data }) {
  try {
    await editLike(sn, data)
    editDialogVisible.value = false
    editTarget.value = null
    success('商品更新成功')
  } catch (err) {
    fail(err.response?.data?.message || '更新失敗')
  }
}

function handleEditCancel() {
  editDialogVisible.value = false
  editTarget.value = null
}

// 刪除
function openDelete(item) {
  deleteTarget.value = item
  deleteConfirmVisible.value = true
}

async function confirmDelete() {
  try {
    await removeLike(deleteTarget.value.sn)
    deleteConfirmVisible.value = false
    deleteTarget.value = null
    success('商品已刪除')
  } catch (err) {
    fail(err.response?.data?.message || '刪除失敗')
  }
}

function cancelDelete() {
  deleteConfirmVisible.value = false
  deleteTarget.value = null
}

onMounted(() => { fetchLikes() })

defineExpose({ fetchLikes })
</script>

<template>
  <div class="card">
    <h3 class="card-title">喜好金融商品清單</h3>

    <!-- 三層篩選區 -->
    <div class="filter-panel">
      <div class="filter-row">
        <div class="filter-label">
          <svg class="filter-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><circle cx="11" cy="11" r="8"/><path d="m21 21-4.35-4.35"/></svg>
          <span>產品名稱</span>
        </div>
        <div class="filter-control">
          <input v-model="searchName" type="text" class="filter-input" placeholder="輸入產品名稱搜尋..." />
        </div>
      </div>
      <div class="filter-row">
        <div class="filter-label">
          <svg class="filter-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M12 1v22M17 5H9.5a3.5 3.5 0 0 0 0 7h5a3.5 3.5 0 0 1 0 7H6"/></svg>
          <span>產品價格</span>
        </div>
        <div class="filter-control filter-range">
          <input :value="priceMin" type="text" inputmode="decimal" class="filter-input filter-input--short" placeholder="最低價" @input="filterPriceInput('min', $event)" />
          <span class="range-separator">～</span>
          <input :value="priceMax" type="text" inputmode="decimal" class="filter-input filter-input--short" :class="{ 'input-error': priceRangeInvalid }" placeholder="最高價" @input="filterPriceInput('max', $event)" />
        </div>
        <span v-if="priceRangeInvalid" class="range-error">最高價必須大於或等於最低價</span>
      </div>
      <div class="filter-row">
        <div class="filter-label">
          <svg class="filter-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><circle cx="12" cy="12" r="10"/><path d="m15 9-6 6M9.5 9a.5.5 0 1 1 0 1 .5.5 0 0 1 0-1zM14.5 14a.5.5 0 1 1 0 1 .5.5 0 0 1 0-1z"/></svg>
          <span>手續費率</span>
        </div>
        <div class="filter-control filter-tags">
          <button v-for="opt in feeRateOptions" :key="opt.value" class="filter-tag" :class="{ active: feeRateFilter === opt.value }" @click="feeRateFilter = opt.value">{{ opt.label }}</button>
        </div>
      </div>
      <div v-if="hasActiveFilter" class="filter-actions">
        <button class="btn-clear-all" @click="clearFilters">
          <svg class="filter-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M18 6 6 18M6 6l12 12"/></svg>
          清除所有篩選
        </button>
      </div>
    </div>

    <div v-if="loading" class="status">載入中...</div>
    <div v-else-if="error" class="status error">{{ error }}</div>
    <div v-else-if="likes.length === 0" class="status empty">尚無喜好商品，請先新增</div>
    <template v-else>
      <div class="result-info">
        共 {{ likes.length }} 筆<span v-if="hasActiveFilter">，篩選結果 {{ filteredLikes.length }} 筆</span>
      </div>
      <div v-if="filteredLikes.length === 0" class="status empty">查無符合條件的資料</div>
      <div v-else class="table-wrapper">
        <table>
          <thead>
            <tr>
              <th>產品名稱</th>
              <th>產品價格</th>
              <th>手續費率</th>
              <th>購買數量</th>
              <th>總手續費</th>
              <th>預計扣款總金額</th>
              <th>扣款帳號</th>
              <th>聯絡信箱</th>
              <th>操作</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="item in filteredLikes" :key="item.sn">
              <td>{{ item.productName }}</td>
              <td>{{ item.price }}</td>
              <td>{{ item.feeRate }}</td>
              <td>{{ item.purchaseQuantity }}</td>
              <td>{{ item.totalFee }}</td>
              <td>{{ item.totalAmount }}</td>
              <td>{{ item.account }}</td>
              <td>{{ item.email }}</td>
              <td class="actions">
                <button class="btn btn-edit" @click="openEdit(item)">編輯</button>
                <button class="btn btn-delete" @click="openDelete(item)">刪除</button>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
    </template>
  </div>

  <!-- 編輯彈窗 -->
  <EditDialog
    :visible="editDialogVisible"
    :item="editTarget"
    @confirm="handleEditConfirm"
    @cancel="handleEditCancel"
  />

  <!-- 刪除確認彈窗 -->
  <Teleport to="body">
    <div v-if="deleteConfirmVisible" class="dialog-overlay" @click.self="cancelDelete">
      <div class="confirm-dialog">
        <div class="confirm-header">
          <svg class="confirm-header__icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" width="22" height="22">
            <circle cx="12" cy="12" r="10"/><path d="M12 8v4M12 16h.01"/>
          </svg>
          <h4>確定要刪除此商品？</h4>
        </div>
        <div class="confirm-body">
          <p class="confirm-name">「{{ deleteTarget?.productName }}」</p>
          <p class="confirm-hint">刪除後將無法在清單中查看此商品。</p>
        </div>
        <div class="confirm-footer">
          <button class="btn btn-cancel" @click="cancelDelete">取消</button>
          <button class="btn btn-danger" @click="confirmDelete">確認刪除</button>
        </div>
      </div>
    </div>
  </Teleport>
</template>

<style scoped>
.card {
  background: var(--bg-white);
  padding: 24px 32px;
  border-radius: var(--radius);
  box-shadow: var(--shadow);
  border-top: 3px solid var(--primary);
}
.card-title {
  font-size: 18px;
  color: var(--primary-deep);
  margin-bottom: 16px;
  padding-bottom: 12px;
  border-bottom: 1px solid var(--border);
}

/* ===== 篩選面板 ===== */
.filter-panel { background: var(--bg); border: 1px solid var(--border); border-radius: var(--radius); margin-bottom: 20px; overflow: hidden; }
.filter-row { display: flex; align-items: center; padding: 12px 16px; border-bottom: 1px solid var(--border); }
.filter-row:last-child { border-bottom: none; }
.filter-label { display: flex; align-items: center; gap: 6px; min-width: 110px; font-size: 14px; font-weight: 600; color: var(--primary-deep); flex-shrink: 0; }
.filter-icon { width: 16px; height: 16px; color: var(--primary); flex-shrink: 0; }
.filter-control { flex: 1; }
.filter-input { width: 100%; padding: 7px 12px; border: 1px solid var(--border); border-radius: var(--radius); font-size: 14px; background: var(--bg-white); outline: none; transition: border-color 0.2s; }
.filter-input:focus { border-color: var(--primary); box-shadow: 0 0 0 2px rgba(0, 161, 155, 0.12); }
.filter-range { display: flex; align-items: center; gap: 8px; }
.filter-input--short { width: 160px; flex: none; }
.range-separator { color: var(--text-light); font-size: 14px; }
.range-error { color: var(--danger); font-size: 12px; margin-left: 8px; white-space: nowrap; }
.input-error { border-color: var(--danger) !important; }
.input-error:focus { box-shadow: 0 0 0 2px rgba(217, 83, 79, 0.2) !important; }
.filter-tags { display: flex; gap: 8px; flex-wrap: wrap; }
.filter-tag { padding: 5px 16px; border: 1px solid var(--border); border-radius: 20px; font-size: 13px; background: var(--bg-white); color: var(--text); cursor: pointer; transition: all 0.2s; }
.filter-tag:hover { border-color: var(--primary); color: var(--primary-dark); }
.filter-tag.active { background: var(--primary); color: #ffffff; border-color: var(--primary); }
.filter-actions { padding: 8px 16px; border-top: 1px solid var(--border); display: flex; justify-content: flex-end; }
.btn-clear-all { display: flex; align-items: center; gap: 4px; padding: 4px 12px; border: none; background: none; color: var(--text-light); font-size: 13px; cursor: pointer; border-radius: var(--radius); }
.btn-clear-all:hover { color: var(--danger); background: rgba(217, 83, 79, 0.06); }

/* ===== 表格 ===== */
.result-info { font-size: 13px; color: var(--text-light); margin-bottom: 10px; }
.status { padding: 32px; text-align: center; color: var(--text-light); font-size: 14px; }
.error { color: var(--danger); }
.table-wrapper { overflow-x: auto; }
table { width: 100%; border-collapse: collapse; font-size: 14px; }
th { background: var(--primary-dark); color: white; padding: 12px 14px; text-align: left; font-weight: 600; white-space: nowrap; }
th:first-child { border-radius: var(--radius) 0 0 0; }
th:last-child { border-radius: 0 var(--radius) 0 0; }
td { padding: 12px 14px; border-bottom: 1px solid var(--border); color: var(--text); }
tr:hover td { background: rgba(0, 161, 155, 0.04); }
.actions { display: flex; gap: 6px; white-space: nowrap; }
.btn { padding: 6px 16px; border: 1px solid var(--border); border-radius: 4px; font-size: 14px; font-weight: 500; cursor: pointer; transition: all 0.3s ease-in-out; background: linear-gradient(100deg, rgba(255,255,255,0.5) 0%, #f4f8fa 40%, #ffffff 50%, #f4f8fa 60%, rgba(255,255,255,0.5) 100%); }
.btn-edit { background: var(--primary); color: #ffffff; border-color: var(--primary); }
.btn-edit:hover { background: var(--primary-dark); border-color: var(--primary-dark); transform: translateY(-2px); box-shadow: 0 6px 12px rgba(0, 122, 122, 0.15); }
.btn-delete { color: var(--danger); }
.btn-delete:hover { transform: translateY(-2px); box-shadow: 0 6px 12px rgba(217, 83, 79, 0.1); }

/* ===== 刪除確認彈窗 ===== */
.dialog-overlay { position: fixed; inset: 0; background: rgba(0, 0, 0, 0.45); display: flex; align-items: center; justify-content: center; z-index: 1000; }
.confirm-dialog { background: #ffffff; border-radius: 8px; width: 400px; max-width: 90vw; box-shadow: 0 12px 40px rgba(0, 0, 0, 0.2); overflow: hidden; }
.confirm-header { display: flex; align-items: center; gap: 10px; padding: 18px 24px; border-bottom: 1px solid var(--border); }
.confirm-header__icon { color: var(--warning); flex-shrink: 0; }
.confirm-header h4 { font-size: 16px; font-weight: 600; color: var(--text); margin: 0; }
.confirm-body { padding: 20px 24px; }
.confirm-name { font-size: 15px; color: var(--primary-dark); font-weight: 600; margin: 0 0 8px; text-align: center; }
.confirm-hint { font-size: 13px; color: var(--text-light); margin: 0; text-align: center; line-height: 1.6; }
.confirm-footer { display: flex; gap: 10px; justify-content: flex-end; padding: 14px 24px; border-top: 1px solid var(--border); background: var(--bg); }
.confirm-footer .btn { min-width: 90px; }
.confirm-footer .btn-cancel { background: #ffffff; color: var(--text-light); border: 1px solid var(--border); }
.btn-danger { background: var(--danger); color: #ffffff; border-color: var(--danger); }
.btn-danger:hover { opacity: 0.9; transform: translateY(-2px); }
</style>
