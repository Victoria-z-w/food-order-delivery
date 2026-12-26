type RefreshListener = () => void

const listeners = new Set<RefreshListener>()

export function onAdminRefresh(listener: RefreshListener) {
  listeners.add(listener)
  return () => listeners.delete(listener)
}

export function emitAdminRefresh() {
  listeners.forEach(listener => listener())
}
