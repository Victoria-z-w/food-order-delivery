import { http } from '@/http/http'

export interface IGeoResult {
  province?: string
  city?: string
  district?: string
  address?: string
  latitude?: number
  longitude?: number
}

export interface INearbyShop {
  id: number
  name: string
  logo?: string | null
  address: string
  province?: string
  city?: string
  district?: string
  latitude: number
  longitude: number
  distance: number
  distanceText: string
  businessHours?: string
  status?: number
}

export interface IPlaceItem {
  id: string
  title: string
  address: string
  latitude: number
  longitude: number
  province?: string
  city?: string
  district?: string
}

export function geocodeAddress(address: string) {
  return http.get<IGeoResult>('/api/map/geocode', { address })
}

export function reverseGeocode(latitude: number, longitude: number) {
  return http.get<IGeoResult>('/api/map/reverse-geocode', { latitude, longitude })
}

export function searchPlaces(keyword: string, latitude?: number, longitude?: number) {
  return http.get<IPlaceItem[]>('/api/map/place-search', { keyword, latitude, longitude })
}

export function getNearbyShops(latitude: number, longitude: number, radius = 10000) {
  return http.get<INearbyShop[]>('/api/app/shops/nearby', { latitude, longitude, radius })
}
