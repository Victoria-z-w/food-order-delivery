const ORDER_KEY = 'admin_notify_order'
const SYSTEM_KEY = 'admin_notify_system'
const CHANGE_EVENT = 'admin-notify-change'

function readFlag(key: string) {
  return localStorage.getItem(key) !== '0'
}

function writeFlag(key: string, enabled: boolean) {
  localStorage.setItem(key, enabled ? '1' : '0')
  window.dispatchEvent(new Event(CHANGE_EVENT))
}

export function isOrderNotifyEnabled() {
  return readFlag(ORDER_KEY)
}

export function isSystemNotifyEnabled() {
  return readFlag(SYSTEM_KEY)
}

export function setOrderNotifyEnabled(enabled: boolean) {
  writeFlag(ORDER_KEY, enabled)
}

export function setSystemNotifyEnabled(enabled: boolean) {
  writeFlag(SYSTEM_KEY, enabled)
}

export function onAdminNotifyChange(listener: () => void) {
  window.addEventListener(CHANGE_EVENT, listener)
  return () => window.removeEventListener(CHANGE_EVENT, listener)
}
