<script setup>
import { ref, watch, computed } from 'vue'
import { filterProductName, filterPrice, filterFeeRate, filterQuantity } from '../composables/useInputFilter'

const props = defineProps({
  visible: { type: Boolean, default: false },
  item: { type: Object, default: null }
})

const emit = defineEmits(['confirm', 'cancel'])

const form = ref({
  productName: '',
  price: '',
  feeRate: '',
  purchaseQuantity: 1
})
const errorMsg = ref('')

// 彈窗開啟時，將原始資料填入表單
watch(() => props.item, (val) => {
  if (val) {
    form.value = {
      productName: val.productName,
      price: String(val.price),
      feeRate: String(val.feeRate),
      purchaseQuantity: val.purchaseQuantity
    }
    errorMsg.value = ''
  }
}, { immediate: true })

// 手續費率即時換算百分比顯示
const feeRatePercent = computed(() => {
  const val = parseFloat(form.value.feeRate)
  if (isNaN(val) || val <= 0 || val > 1) return ''
  const pct = parseFloat((val * 100).toPrecision(12))
  return pct % 1 === 0 ? pct + '%' : pct.toFixed(2).replace(/\.?0+$/, '') + '%'
})

// 輸入過濾：即時過濾不合法字元，防止 XSS
function onFilterProductName(e) {
  form.value.productName = filterProductName(e.target.value)
}
function onFilterPrice(e) {
  form.value.price = filterPrice(e.target.value)
}
function onFilterFeeRate(e) {
  form.value.feeRate = filterFeeRate(e.target.value)
}
function onFilterQuantity(e) {
  const val = filterQuantity(e.target.value)
  form.value.purchaseQuantity = val === '' ? '' : Number(val)
}

// 送出前驗證：名稱非空、價格正數、費率 0~1、數量正整數
function handleConfirm() {
  errorMsg.value = ''

  const name = form.value.productName.trim()
  const price = form.value.price.toString().trim()
  const feeRate = form.value.feeRate.toString().trim()
  const qty = form.value.purchaseQuantity

  if (!name) { errorMsg.value = '產品名稱不可為空'; return }
  if (/[<>"'&;\\]/.test(name)) { errorMsg.value = '產品名稱包含不允許的特殊字元'; return }
  if (!/^\d+(\.\d{1,4})?$/.test(price) || Number(price) <= 0) { errorMsg.value = '產品價格格式不正確'; return }
  if (!/^\d+(\.\d{1,4})?$/.test(feeRate) || Number(feeRate) < 0 || Number(feeRate) > 1) { errorMsg.value = '手續費率格式不正確（0~1）'; return }
  if (!qty || qty < 1 || !Number.isInteger(Number(qty))) { errorMsg.value = '購買數量必須為正整數'; return }

  emit('confirm', {
    sn: props.item.sn,
    data: { productName: name, price, feeRate, purchaseQuantity: Number(qty) }
  })
}

// 聚焦時游標移至最後，避免使用者誤改中間數值
function cursorToEnd(e) {
  const el = e.target
  const len = el.value.length
  el.setSelectionRange(len, len)
}

// 點擊遮罩關閉彈窗
function handleOverlayClick(e) {
  if (e.target === e.currentTarget) emit('cancel')
}
</script>

<template>
  <Teleport to="body">
    <div v-if="visible" class="dialog-overlay" @click="handleOverlayClick">
      <div class="dialog">
        <div class="dialog-header">
          <h3>編輯喜好商品</h3>
          <button class="dialog-close" @click="emit('cancel')">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" width="20" height="20">
              <path d="M18 6 6 18M6 6l12 12"/>
            </svg>
          </button>
        </div>

        <div class="dialog-body">
          <p v-if="errorMsg" class="error">{{ errorMsg }}</p>

          <div class="form-group">
            <label>產品名稱</label>
            <input v-model="form.productName" type="text" @input="onFilterProductName" />
          </div>
          <div class="form-row">
            <div class="form-group">
              <label>產品價格</label>
              <input v-model="form.price" type="text" inputmode="decimal" @input="onFilterPrice" @focus="cursorToEnd" />
            </div>
            <div class="form-group">
              <label>手續費率</label>
              <div class="input-with-hint">
                <input v-model="form.feeRate" type="text" inputmode="decimal" @input="onFilterFeeRate" @focus="cursorToEnd" />
                <span v-if="feeRatePercent" class="input-hint">{{ feeRatePercent }}</span>
              </div>
            </div>
          </div>
          <div class="form-group">
            <label>購買數量</label>
            <input v-model="form.purchaseQuantity" type="text" inputmode="numeric" @input="onFilterQuantity" @focus="cursorToEnd" />
          </div>
        </div>

        <div class="dialog-footer">
          <button class="btn btn-cancel" @click="emit('cancel')">取消</button>
          <button class="btn btn-primary" @click="handleConfirm">確認更新</button>
        </div>
      </div>
    </div>
  </Teleport>
</template>

<style scoped>
.dialog-overlay {
  position: fixed;
  inset: 0;
  background: rgba(0, 0, 0, 0.45);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
}
.dialog {
  background: #ffffff;
  border-radius: 8px;
  width: 520px;
  max-width: 90vw;
  box-shadow: 0 12px 40px rgba(0, 0, 0, 0.2);
  overflow: hidden;
}
.dialog-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 16px 24px;
  background: var(--primary-dark);
  border-bottom: none;
}
.dialog-header h3 {
  font-size: 17px;
  font-weight: 600;
  color: #ffffff;
  margin: 0;
}
.dialog-close {
  background: none;
  border: none;
  color: rgba(255, 255, 255, 0.7);
  cursor: pointer;
  padding: 4px;
  border-radius: 4px;
}
.dialog-close:hover {
  color: #ffffff;
  background: rgba(255, 255, 255, 0.15);
}
.dialog-body {
  padding: 20px 24px;
}
.form-group {
  margin-bottom: 14px;
}
.form-group label {
  display: block;
  margin-bottom: 5px;
  font-size: 13px;
  font-weight: 600;
  color: var(--text);
}
.form-group input {
  width: 100%;
  padding: 9px 12px;
  border: 1px solid var(--border);
  border-radius: var(--radius);
  font-size: 14px;
  outline: none;
  transition: border-color 0.2s;
}
.form-group input:focus {
  border-color: var(--primary);
  box-shadow: 0 0 0 2px rgba(0, 161, 155, 0.15);
}
.input-with-hint {
  position: relative;
}
.input-with-hint input {
  padding-right: 52px;
}
.input-hint {
  position: absolute;
  right: 12px;
  top: 50%;
  transform: translateY(-50%);
  font-size: 13px;
  color: var(--text-light);
  pointer-events: none;
}
.form-row {
  display: flex;
  gap: 12px;
}
.form-row .form-group {
  flex: 1;
}
.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
  padding: 14px 24px;
  border-top: 1px solid var(--border);
  background: var(--bg);
}
.btn {
  padding: 8px 20px;
  border-radius: 4px;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s;
  border: 1px solid var(--border);
}
.btn-primary {
  background: var(--primary);
  color: #ffffff;
  border-color: var(--primary);
}
.btn-primary:hover {
  background: var(--primary-dark);
  border-color: var(--primary-dark);
}
.btn-cancel {
  background: #ffffff;
  color: var(--text-light);
}
.btn-cancel:hover {
  border-color: var(--text-light);
}
.error {
  color: var(--danger);
  font-size: 13px;
  margin-bottom: 12px;
}
</style>
