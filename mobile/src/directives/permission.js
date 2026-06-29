import { usePermissionStore } from '@/stores/modules/permission'
import { nextTick } from 'vue'

const ACL_TYPE = {
  VISIBLE: 0x01,
  OPERABLE: 0x02,
  READONLY: 0x04,
  DESENSITIZE: 0xF0
}

function checkPermissionBit(aclType, permissionBit) {
  return (aclType & permissionBit) === permissionBit
}

function getDesensitizeCode(aclType) {
  return (aclType >> 4) & 0x0F
}

const DESENSITIZE_RULES = {
  0: '',
  1: 'auto',
  2: 'mobile',
  3: 'address',
  4: 'email'
}

function updateElement(el, binding, vnode) {
  const permissionStore = usePermissionStore()
  let permission = null
  let aclId = null
  let permissionType = null

  const config = (typeof binding.value === 'object' && binding.value !== null) ? binding.value : null

  if (typeof binding.value === 'string') {
    aclId = binding.value
    permission = permissionStore.button.find(p => p.aclId === aclId)
    if (permission) {
      permissionType = 'button'
    } else {
      permission = permissionStore.element.find(p => p.aclId === aclId)
      if (permission) permissionType = 'element'
    }
  } else if (config) {
    if (!config.aclId) {
      console.warn('v-permission: 需要提供 aclId')
      return
    }

    aclId = config.aclId
    if (config.type === 'button') {
      permission = permissionStore.button.find(p => p.aclId === aclId)
      if (permission) permissionType = 'button'
    } else if (config.type === 'element') {
      permission = permissionStore.element.find(p => p.aclId === aclId)
      if (permission) permissionType = 'element'
    } else {
      const hasPermission = permissionStore.menu.includes(aclId)
      el.style.display = hasPermission ? '' : 'none'
      return
    }
  } else {
    console.warn('v-permission: 需要提供 aclId')
    return
  }

  if (!permission) {
    el.style.display = ''
    return
  }

  const aclType = Number(permission.aclType) || 0

  if (!checkPermissionBit(aclType, ACL_TYPE.VISIBLE)) {
    el.style.display = 'none'
    return
  }

  el.style.display = ''

  if ((config && config.type === 'button') || permissionType === 'button') {
    if (!checkPermissionBit(aclType, ACL_TYPE.OPERABLE)) {
      if (el.tagName === 'BUTTON' || (el.tagName === 'INPUT' && (el.type === 'button' || el.type === 'submit'))) {
        el.disabled = true
        el.classList.add('disabled')
      } else {
        const btns = el.querySelectorAll('button, input[type="button"], input[type="submit"], [role="button"]')
        if (btns && btns.length) {
          btns.forEach(b => { b.disabled = true; b.classList.add('disabled') })
        } else {
          el.setAttribute('aria-disabled', 'true')
          el.classList.add('disabled')
        }
      }
    }
  }

  if ((config && config.type === 'element') || permissionType === 'element') {
    if (checkPermissionBit(aclType, ACL_TYPE.READONLY)) {
      if (el.tagName === 'INPUT' || el.tagName === 'TEXTAREA' || el.tagName === 'SELECT') {
        el.readOnly = true
        el.classList.add('readonly')
      } else {
        const inputs = el.querySelectorAll('input, textarea, select')
        if (inputs && inputs.length) {
          inputs.forEach(i => { i.readOnly = true; i.classList.add('readonly') })
        }
      }
    }

    const desensitizeCode = getDesensitizeCode(aclType)
    if (desensitizeCode > 0) {
      const rule = DESENSITIZE_RULES[desensitizeCode] || 'auto'
        if (rule) {
          applyDataMasking(el, rule, vnode)
        }
    }
  }
}

function applyDataMasking(el, rule = 'auto', vnode) {
  const handleValue = (value) => {
    if (!value) return value
    return maskValue(value, rule)
  }

  let input = null
  if (el.tagName === 'INPUT' || el.tagName === 'TEXTAREA' || el.tagName === 'SELECT') {
    input = el
  } else if (el.tagName === 'TINY-INPUT' || (el.className && el.className.includes('tiny-input'))) {
    input = el.querySelector('input,textarea,select') || el
  } else {
    input = el.querySelector('input,textarea,select')
  }

  if (input) {
    let initial = (input.value !== undefined && input.value !== null && input.value !== '') ? input.value : undefined

    const compVal = vnode?.component?.props?.modelValue ?? vnode?.component?.props?.value
    if ((initial === undefined || initial === '') && compVal !== undefined) initial = compVal

    if ((initial === undefined || initial === '') && typeof input.getAttribute === 'function') {
      const attrVal = input.getAttribute('value')
      if (attrVal !== null) initial = attrVal
    }

    if ((initial === undefined || initial === '') && input._originalValue !== undefined) initial = input._originalValue

    if (initial === undefined) initial = ''

    input._originalValue = initial

    if (input._originalValue) {
      input.value = handleValue(String(input._originalValue))
    } else {
      nextTick(() => {
        const lateVal = vnode?.component?.props?.modelValue ?? vnode?.component?.props?.value ?? input.value
        if (lateVal) {
          input._originalValue = lateVal
          input.value = handleValue(String(lateVal))
        }
      })
    }

    return
  }

  const originalText = el.textContent
  if (originalText) {
    const maskedText = handleValue(originalText)
    el.textContent = maskedText
  }
}

function maskValue(value, type = 'auto') {
  if (!value) return value;

  if (type === 'auto') {
    if (/^1[3-9]\d{9}$/.test(value)) {
      type = 'mobile'
    } else if (/^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$/.test(value)) {
      type = 'email'
    } else if (/^[\u4e00-\u9fa5]{2,}(?:市|省|区|县|镇|街道|路|弄|号).+$/.test(value)) {
      type = 'address'
    }
  }

  switch (type) {
    case 'mobile':
      return value.replace(/(\d{3})\d{4}(\d{4})/, '$1****$2')
    case 'email':
      const [localPart, domain] = value.split('@')
      const maskedLocal = localPart.length > 2 
        ? localPart.slice(0, 2) + '*'.repeat(localPart.length - 2)
        : localPart.slice(0, 1) + '*'.repeat(localPart.length - 1)
      return `${maskedLocal}@${domain}`
    case 'address':
      const match = value.match(/^([^\d]*[\u4e00-\u9fa5]{2,}(?:省|市|区|县|镇|街道))(.+)$/)
      if (match) {
        const [, prefix, detail] = match
        return prefix + '*'.repeat(Math.min(detail.length, 6)) + (detail.length > 6 ? detail.slice(-3) : '')
      }
      return value
    default:
      return value
  }
}

export const permissionDirective = {
  mounted(el, binding, vnode) {
    updateElement(el, binding, vnode)
  },
  updated(el, binding, vnode) {
    updateElement(el, binding, vnode)
  }
}

export function setupPermissionDirective(app) {
  app.directive('permission', permissionDirective)
}