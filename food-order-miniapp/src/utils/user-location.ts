import type { ISelectedLocation } from '@/store/location'
import { reverseGeocode } from '@/api/map'
import { isWeifangLocation, useLocationStore } from '@/store/location'

export type LocationErrorType = 'denied' | 'fail' | 'unknown'

export interface GetLocationResult {
  ok: boolean
  location?: ISelectedLocation
  errorType?: LocationErrorType
  message?: string
}

/** 获取用户当前位置（gcj02），失败不抛错 */
export function getUserLocation(): Promise<GetLocationResult> {
  return new Promise((resolve) => {
    uni.getLocation({
      type: 'gcj02',
      isHighAccuracy: true,
      success: async (res) => {
        try {
          const geo = await reverseGeocode(res.latitude, res.longitude)
          const location: ISelectedLocation = {
            latitude: res.latitude,
            longitude: res.longitude,
            address: geo.address || '当前位置',
            province: geo.province,
            city: geo.city,
            district: geo.district,
          }
          resolve({ ok: true, location })
        }
        catch {
          resolve({
            ok: true,
            location: {
              latitude: res.latitude,
              longitude: res.longitude,
              address: '当前位置',
            },
          })
        }
      },
      fail: (err) => {
        const msg = (err as UniApp.GeneralCallbackResult)?.errMsg || ''
        if (msg.includes('auth deny') || msg.includes('authorize')) {
          useLocationStore().locationDenied = true
          resolve({ ok: false, errorType: 'denied', message: '需要获取您的位置才能查看附近商家' })
        }
        else {
          resolve({ ok: false, errorType: 'fail', message: '定位失败，请手动选择位置' })
        }
      },
    })
  })
}

/** 打开设置页重新授权 */
export function openLocationSettings() {
  uni.openSetting({
    success: (res) => {
      if (res.authSetting['scope.userLocation']) {
        useLocationStore().locationDenied = false
      }
    },
  })
}

/** 先读缓存，再后台刷新定位 */
export async function refreshUserLocation(background = true) {
  const locationStore = useLocationStore()
  locationStore.loadFromCache()
  if (!background && !locationStore.selectedLocation) {
    locationStore.locating = true
    const result = await getUserLocation()
    locationStore.locating = false
    if (result.ok && result.location)
      locationStore.saveLocation(result.location)
    return result
  }
  if (background) {
    locationStore.locating = true
    getUserLocation().then((result) => {
      locationStore.locating = false
      if (result.ok && result.location && isWeifangLocation(result.location))
        locationStore.saveLocation(result.location)
    })
  }
  return { ok: !!locationStore.selectedLocation }
}
