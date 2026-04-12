import { describe, it, expect } from 'vitest'
import { filterProductName, filterPrice, filterFeeRate, filterQuantity } from '../useInputFilter'

describe('filterProductName - XSS 防護', () => {
  it('應過濾 <script> 標籤', () => {
    expect(filterProductName('<script>alert(1)</script>')).toBe('scriptalert(1)script')
  })

  it('應過濾 HTML 標籤', () => {
    expect(filterProductName('<img src=x onerror=alert(1)>')).toBe('img srcx onerroralert(1)')
  })

  it('應過濾特殊字元 < > " \' & ; \\', () => {
    const input = 'test<>"\'&;\\'
    const result = filterProductName(input)
    expect(result).not.toMatch(/[<>"'&;\\]/)
  })

  it('應保留正常中文', () => {
    expect(filterProductName('台灣基金')).toBe('台灣基金')
  })

  it('應保留正常英數', () => {
    expect(filterProductName('iPhone 15 Pro')).toBe('iPhone 15 Pro')
  })

  it('應保留括號', () => {
    expect(filterProductName('基金（A類）')).toBe('基金（A類）')
    expect(filterProductName('Fund (Class A)')).toBe('Fund (Class A)')
  })

  it('應過濾 javascript: 協定', () => {
    const result = filterProductName('javascript:alert(1)')
    expect(result).not.toContain(':')
  })

  it('應過濾 event handler 注入', () => {
    const result = filterProductName('onmouseover=alert(1)')
    expect(result).not.toContain('=')
  })
})

describe('filterPrice', () => {
  it('應只允許數字和小數點', () => {
    expect(filterPrice('abc123.45')).toBe('123.45')
  })

  it('應過濾 XSS payload', () => {
    expect(filterPrice('<script>1</script>')).toBe('1')
  })

  it('應限制最多 4 位小數', () => {
    expect(filterPrice('100.12345')).toBe('100.1234')
  })

  it('應去除前導零', () => {
    expect(filterPrice('007.5')).toBe('7.5')
  })
})

describe('filterFeeRate', () => {
  it('應只允許 0 或 1 開頭', () => {
    expect(filterFeeRate('5')).toBe('')
    expect(filterFeeRate('0.05')).toBe('0.05')
    expect(filterFeeRate('1')).toBe('1')
  })

  it('應過濾 XSS payload', () => {
    expect(filterFeeRate('<img>0.1')).toBe('0.1')
  })

  it('1 後面不能有其他數字', () => {
    expect(filterFeeRate('1.5')).toBe('1')
  })

  it('應限制最多 4 位小數', () => {
    expect(filterFeeRate('0.12345')).toBe('0.1234')
  })
})

describe('filterQuantity', () => {
  it('應只允許正整數', () => {
    expect(filterQuantity('abc')).toBe('')
    expect(filterQuantity('3')).toBe('3')
    expect(filterQuantity('0')).toBe('')
  })

  it('應過濾 XSS payload', () => {
    expect(filterQuantity('<script>5</script>')).toBe('5')
  })

  it('應過濾小數點', () => {
    expect(filterQuantity('3.5')).toBe('35')
  })
})