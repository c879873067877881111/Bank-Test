<script setup>
import { ref, watch, computed } from 'vue'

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

const feeRatePercent = computed(() => {
  const val = parseFloat(form.value.feeRate)
  if (isNaN(val) || val < 0 || val > 1) return ''
  const pct = (val * 100)
  return pct % 1 === 0 ? pct + '%' : pct.toFixed(2).replace(/\.?0+$/, '') + '%'
})

/** 產品名稱 filter */
function filterProductName(e) {
  form.value.productName = e.target.value.replace(/[^a-zA-Z0-9\u4e00-\u9fff\u3400-\u4dbf\s()（）]/g, '')
}

/** 產品價格 filter */
function filterPrice(e) {
  let val = e.target.value.replace(/[^\d.]/g, '')
  const parts = val.split('.')
  if (parts.length > 2) val = parts[0] + '.' + parts.slice(1).join('')
  if (parts[0].length > 1) {
    parts[0] = parts[0].replace(/^0+/, '') || '0'
    val = parts.length > 1 ? parts[0] + '.' + parts.slice(1).join('') : parts[0]
  }
  if (parts.length === 2 && parts[1].length > 4) val = parts[0] + '.' + parts[1].substring(0, 4)
  form.value.price = val
}

/** 手續費率 filter */
function filterFeeRate(e) {
  let val = e.target.value.replace(/[^\d.]/g, '')
  if (val.length > 0 && val[0] !== '0' && val[0] !== '1') val = ''
  if (val.startsWith('1') && val.length > 1) val = '1'
  if (val.startsWith('0') && val.length > 1 && val[1] !== '.') val = '0'
  const parts = val.split('.')
  if (parts.length > 2) val = parts[0] + '.' + parts.slice(1).join('')
  if (parts.length === 2 && parts[1].length > 4) val = parts[0] + '.' + parts[1].substring(0, 4)
  form.value.feeRate = val
}

/** 購買數量 filter */
function filterQuantity(e) {
  let val = e.target.value.replace(/[^\d]/g, '')
  if (val === '' || val === '0') val = ''
  form.value.purchaseQuantity = val === '' ? '' : Number(val)
}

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

function cursorToEnd(e) {
  const el = e.target
  const len = el.value.length
  el.setSelectionRange(len, len)
}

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
            <input v-model="form.productName" type="text" @input="filterProductName" />
          </div>
          <div class="form-row">
            <div class="form-group">
              <label>產品價格</label>
              <input v-model="form.price" type="text" inputmode="decimal" @input="filterPrice" @focus="cursorToEnd" />
            </div>
            <div class="form-group">
              <label>手續費率</label>
              <div class="input-with-hint">
                <input v-model="form.feeRate" type="text" inputmode="decimal" @input="filterFeeRate" @focus="cursorToEnd" />
                <span v-if="feeRatePercent" class="input-hint">{{ feeRatePercent }}</span>
              </div>
            </div>
          </div>
          <div class="form-group">
            <label>購買數量</label>
            <input v-model="form.purchaseQuantity" type="text" inputmode="numeric" @input="filterQuantity" @focus="cursorToEnd" />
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
