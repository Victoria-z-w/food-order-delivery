import { defineStore } from 'pinia'
import { ref } from 'vue'

export interface ISelectedLocation {
  latitude: number
  longitude: number
  address: string
  province?: string
  city?: string
  district?: string
}

const STORAGE_KEY = 'food_order_selected_location'

/** 课设门店都在潍坊，定位不在潍坊时用泰华城店坐标 */
export const WEIFANG_LOCATION: ISelectedLocation = {
  latitude: 36.7065,
  longitude: 119.1618,
  address: '潍坊市奎文区胜利东街4168号泰华城1F',
  province: '山东省',
  city: '潍坊市',
  district: '奎文区',
}

export function isWeifangLocation(loc?: ISelectedLocation | null) {
  if (!loc)
    return false
  return `${loc.province || ''}${loc.city || ''}${loc.address || ''}`.includes('潍坊')
}

export function locationFromStore(store?: {
  latitude?: number | string
  longitude?: number | string
  address?: string
  name?: string
  city?: string
  province?: string
  district?: string
} | null): ISelectedLocation {
  return {
    latitude: Number(store?.latitude) || WEIFANG_LOCATION.latitude,
    longitude: Number(store?.longitude) || WEIFANG_LOCATION.longitude,
    address: store?.address || store?.name || WEIFANG_LOCATION.address,
    province: store?.province || '山东省',
    city: store?.city || '潍坊市',
    district: store?.district || '奎文区',
  }
}

export const useLocationStore = defineStore('location', () => {
  const selectedLocation = ref<ISelectedLocation | null>(null)
  const locationDenied = ref(false)
  const locating = ref(false)

  function loadFromCache() {
    try {
      const raw = uni.getStorageSync(STORAGE_KEY) as string
      if (raw) {
        selectedLocation.value = JSON.parse(raw) as ISelectedLocation
      }
    }
    catch {
      selectedLocation.value = null
    }
  }

  function saveLocation(loc: ISelectedLocation) {
    selectedLocation.value = loc
    uni.setStorageSync(STORAGE_KEY, JSON.stringify(loc))
    locationDenied.value = false
  }

  function getLocationLabel() {
    if (!selectedLocation.value)
      return '选择位置'
    const { city, district, address } = selectedLocation.value
    const place = district || address || '当前位置'
    if (city)
      return `${city} · ${place}`
    return place
  }

  function getShortLabel() {
    if (!selectedLocation.value)
      return '选择位置'
    return selectedLocation.value.district
      || selectedLocation.value.address
      || selectedLocation.value.city
      || '当前位置'
  }

  return {
    selectedLocation,
    locationDenied,
    locating,
    loadFromCache,
    saveLocation,
    getLocationLabel,
    getShortLabel,
  }
}, {
  persist: true,
})
