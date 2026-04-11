export function useInputFilter() {
  function filterProductName(value) {
    return value.replace(/[^a-zA-Z0-9\u4e00-\u9fff\u3400-\u4dbf\s()（）]/g, '')
  }

  function filterPrice(value) {
    let val = value.replace(/[^\d.]/g, '')
    const parts = val.split('.')
    if (parts.length > 2) val = parts[0] + '.' + parts.slice(1).join('')
    if (parts[0].length > 1) {
      parts[0] = parts[0].replace(/^0+/, '') || '0'
      val = parts.length > 1 ? parts[0] + '.' + parts.slice(1).join('') : parts[0]
    }
    if (parts.length === 2 && parts[1].length > 4) val = parts[0] + '.' + parts[1].substring(0, 4)
    return val
  }

  function filterFeeRate(value) {
    let val = value.replace(/[^\d.]/g, '')
    if (val.length > 0 && val[0] !== '0' && val[0] !== '1') val = ''
    if (val.startsWith('1') && val.length > 1) val = '1'
    if (val.startsWith('0') && val.length > 1 && val[1] !== '.') val = '0'
    const parts = val.split('.')
    if (parts.length > 2) val = parts[0] + '.' + parts.slice(1).join('')
    if (parts.length === 2 && parts[1].length > 4) val = parts[0] + '.' + parts[1].substring(0, 4)
    return val
  }

  function filterQuantity(value) {
    let val = value.replace(/[^\d]/g, '')
    if (val === '' || val === '0') return ''
    return val
  }

  return { filterProductName, filterPrice, filterFeeRate, filterQuantity }
}
