<script setup>
import { ref, computed } from 'vue'

const emit = defineEmits(['saved'])

const initForm = () => ({
  productName: '',
  price: '',
  feeRate: '',
  purchaseQuantity: 1
})

const form = ref(initForm())
const errorMsg = ref('')

const feeRatePercent = computed(() => {
  const val = parseFloat(form.value.feeRate)
  if (isNaN(val) || val < 0 || val > 1) return ''
  const pct = (val * 100)
  return pct % 1 === 0 ? pct + '%' : pct.toFixed(2).replace(/\.?0+$/, '') + '%'
})

/** 產品名稱：只允許中文、英數、空白、() */
function filterProductName(e) {
  form.value.productName = e.target.value.replace(/[^a-zA-Z0-9\u4e00-\u9fff\u3400-\u4dbf\s()（）]/g, '')
}

/** 產品價格：只允許數字和一個小數點，去掉前導零 */
function filterPrice(e) {
  let val = e.target.value.replace(/[^\d.]/g, '')
  const parts = val.split('.')
  if (parts.length > 2) {
    val = parts[0] + '.' + parts.slice(1).join('')
  }
  if (parts[0].length > 1) {
    parts[0] = parts[0].replace(/^0+/, '') || '0'
    val = parts.length > 1 ? parts[0] + '.' + parts.slice(1).join('') : parts[0]
  }
  if (parts.length === 2 && parts[1].length > 4) {
    val = parts[0] + '.' + parts[1].substring(0, 4)
  }
  form.value.price = val
}

/** 手續費率：強制 0~1，只允許 0.xxxx 格式 */
function filterFeeRate(e) {
  let val = e.target.value.replace(/[^\d.]/g, '')
  if (val.length > 0 && val[0] !== '0' && val[0] !== '1') {
    val = ''
  }
  if (val.startsWith('1') && val.length > 1) {
    val = '1'
  }
  if (val.startsWith('0') && val.length > 1 && val[1] !== '.') {
    val = '0'
  }
  const parts = val.split('.')
  if (parts.length > 2) {
    val = parts[0] + '.' + parts.slice(1).join('')
  }
  if (parts.length === 2 && parts[1].length > 4) {
    val = parts[0] + '.' + parts[1].substring(0, 4)
  }
  form.value.feeRate = val
}

/** 購買數量：只允許正整數 */
function filterQuantity(e) {
  let val = e.target.value.replace(/[^\d]/g, '')
  if (val === '' || val === '0') {
    val = ''
  }
  form.value.purchaseQuantity = val === '' ? '' : Number(val)
}

async function handleSubmit() {
  errorMsg.value = ''

  const name = form.value.productName.trim()
  const price = form.value.price.toString().trim()
  const feeRate = form.value.feeRate.toString().trim()
  const qty = form.value.purchaseQuantity

  if (!name) {
    errorMsg.value = '產品名稱不可為空'
    return
  }
  if (/[<>"'&;\\]/.test(name)) {
    errorMsg.value = '產品名稱包含不允許的特殊字元'
    return
  }
  if (!/^\d+(\.\d{1,4})?$/.test(price) || Number(price) <= 0) {
    errorMsg.value = '產品價格格式不正確（正數，最多 4 位小數）'
    return
  }
  if (!/^\d+(\.\d{1,4})?$/.test(feeRate) || Number(feeRate) < 0 || Number(feeRate) > 1) {
    errorMsg.value = '手續費率格式不正確（0~1，最多 4 位小數）'
    return
  }
  if (!qty || qty < 1 || !Number.isInteger(Number(qty))) {
    errorMsg.value = '購買數量必須為正整數'
    return
  }

  const payload = {
    productName: name,
    price: price,
    feeRate: feeRate,
    purchaseQuantity: Number(qty)
  }
  emit('saved', { data: payload })
  form.value = initForm()
}
</script>

<template>
  <div class="card">
    <h3 class="card-title">新增喜好金融商品</h3>
    <p v-if="errorMsg" class="error">{{ errorMsg }}</p>
    <form @submit.prevent="handleSubmit">
      <div class="form-row">
        <div class="form-group">
          <label>產品名稱</label>
          <input v-model="form.productName" type="text" placeholder="請輸入產品名稱" required @input="filterProductName" />
        </div>
        <div class="form-group">
          <label>產品價格</label>
          <input v-model="form.price" type="text" inputmode="decimal" placeholder="0.00" required @input="filterPrice" />
        </div>
      </div>
      <div class="form-row">
        <div class="form-group">
          <label>手續費率</label>
          <div class="input-with-hint">
            <input v-model="form.feeRate" type="text" inputmode="decimal" placeholder="0.0000" required @input="filterFeeRate" />
            <span v-if="feeRatePercent" class="input-hint">{{ feeRatePercent }}</span>
          </div>
        </div>
        <div class="form-group">
          <label>購買數量</label>
          <input v-model="form.purchaseQuantity" type="text" inputmode="numeric" placeholder="1" required @input="filterQuantity" />
        </div>
      </div>
      <div class="form-actions">
        <button type="submit" class="btn btn-primary">新增商品</button>
      </div>
    </form>
  </div>
</template>

<style scoped>
.card {
  background: var(--bg-white);
  padding: 24px 32px;
  border-radius: var(--radius);
  box-shadow: var(--shadow);
  margin-bottom: 24px;
  border-top: 3px solid var(--primary);
}
.card-title {
  font-size: 18px;
  color: var(--primary-deep);
  margin-bottom: 20px;
  padding-bottom: 12px;
  border-bottom: 1px solid var(--border);
}
.form-row {
  display: flex;
  gap: 16px;
  margin-bottom: 16px;
}
.form-group {
  flex: 1;
}
.form-group label {
  display: block;
  margin-bottom: 6px;
  font-size: 14px;
  font-weight: 600;
  color: var(--text);
}
.form-group input {
  width: 100%;
  padding: 10px 12px;
  border: 1px solid var(--border);
  border-radius: var(--radius);
  font-size: 14px;
  transition: border-color 0.2s;
  outline: none;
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
.form-actions {
  display: flex;
  gap: 12px;
  margin-top: 8px;
}
.btn {
  padding: 8px 20px;
  border: 1px solid #fff;
  border-radius: 4px;
  font-size: 16px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.3s ease-in-out;
}
.btn-primary {
  background: var(--primary);
  color: #ffffff;
  border: 1px solid var(--primary);
}
.btn-primary:hover {
  background: var(--primary-dark);
  border-color: var(--primary-dark);
  transform: translateY(-4px);
  box-shadow: 0 10px 20px rgba(0, 122, 122, 0.15);
}
.error {
  color: var(--danger);
  font-size: 14px;
  margin-bottom: 12px;
}
</style>
