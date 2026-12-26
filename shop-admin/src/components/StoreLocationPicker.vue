<script setup lang="ts">
import { computed, ref, watch } from 'vue'
import { Toast } from '@kousum/semi-ui-vue'
import { mapGeocode, mapPlaceSearch } from '@/api/index'

const props = defineProps<{
  latitude: number
  longitude: number
  address: string
  province?: string
  city?: string
  district?: string
}>()

const emit = defineEmits<{
  change: [payload: {
    latitude: number
    longitude: number
    address: string
    province?: string
    city?: string
    district?: string
  }]
}>()

const DEFAULT_LAT = 36.714946
const DEFAULT_LNG = 119.1846

const keyword = ref('')
const searching = ref(false)
const results = ref<any[]>([])
const innerLat = ref(props.latitude || DEFAULT_LAT)
const innerLng = ref(props.longitude || DEFAULT_LNG)
const innerAddress = ref(props.address || '')

const amapSrc = computed(() => {
  const lat = innerLat.value || DEFAULT_LAT
  const lng = innerLng.value || DEFAULT_LNG
  return `https://www.amap.com/ssr/embed/view?lng=${lng}&lat=${lat}&zoom=17&source=toolbar&platform=pc`
})

watch(() => [props.latitude, props.longitude], () => {
  innerLat.value = props.latitude || innerLat.value
  innerLng.value = props.longitude || innerLng.value
})

async function searchAddress() {
  const kw = keyword.value.trim()
  if (!kw)
    return
  searching.value = true
  try {
    results.value = await mapPlaceSearch(kw, innerLat.value, innerLng.value)
  }
  catch {
    Toast.error('地址搜索失败，请检查腾讯地图 Key 配置')
    results.value = []
  }
  finally {
    searching.value = false
  }
}

function selectResult(item: any) {
  innerLat.value = item.latitude
  innerLng.value = item.longitude
  innerAddress.value = item.address || item.title
  results.value = []
  keyword.value = item.title
  emitChange({
    latitude: innerLat.value,
    longitude: innerLng.value,
    address: innerAddress.value,
    province: item.province,
    city: item.city,
    district: item.district,
  })
}

async function geocodeCurrentAddress() {
  if (!innerAddress.value.trim())
    return
  try {
    const geo = await mapGeocode(innerAddress.value.trim())
    innerLat.value = geo.latitude
    innerLng.value = geo.longitude
    emitChange({
      latitude: innerLat.value,
      longitude: innerLng.value,
      address: geo.address || innerAddress.value,
      province: geo.province,
      city: geo.city,
      district: geo.district,
    })
  }
  catch {
    Toast.error('地址解析失败')
  }
}

function emitChange(payload: {
  latitude: number
  longitude: number
  address: string
  province?: string
  city?: string
  district?: string
}) {
  emit('change', payload)
}

</script>

<template>
  <div class="picker">
    <div class="search-row">
      <input v-model="keyword" class="search-input" placeholder="搜索门店地址" @keyup.enter="searchAddress">
      <button type="button" class="btn" :disabled="searching" @click="searchAddress">搜索</button>
    </div>
    <div v-if="results.length" class="result-list">
      <div v-for="item in results" :key="item.id" class="result-item" @click="selectResult(item)">
        <div class="title">{{ item.title }}</div>
        <div class="addr">{{ item.address }}</div>
      </div>
    </div>
    <iframe
      class="map-box"
      :src="amapSrc"
      title="门店位置"
      style="border:0"
      loading="lazy"
      allowfullscreen
      referrerpolicy="strict-origin-when-cross-origin"
    />
    <div class="coord">
      📍 {{ innerAddress || '请在上方搜索或拖动地图选点' }}
    </div>
    <div class="coord">经度：{{ innerLng.toFixed(6) }}　纬度：{{ innerLat.toFixed(6) }}</div>
    <button type="button" class="btn secondary" @click="geocodeCurrentAddress">根据详细地址解析坐标</button>
  </div>
</template>

<style scoped>
.picker { display: flex; flex-direction: column; gap: 12px; }
.search-row { display: flex; gap: 8px; }
.search-input { flex: 1; padding: 8px 12px; border: 1px solid #e5e7eb; border-radius: 8px; }
.btn { padding: 8px 14px; background: #ff5722; color: #fff; border: none; border-radius: 8px; cursor: pointer; }
.btn.secondary { background: #fff; color: #ff5722; border: 1px solid #ff5722; }
.result-list { max-height: 160px; overflow: auto; border: 1px solid #eee; border-radius: 8px; }
.result-item { padding: 8px 12px; cursor: pointer; border-bottom: 1px solid #f3f4f6; }
.result-item:hover { background: #fff7ed; }
.title { font-weight: 600; }
.addr { font-size: 12px; color: #6b7280; margin-top: 4px; }
.map-box { width: 100%; height: 320px; border-radius: 12px; background: #f3f4f6; }
.coord { font-size: 13px; color: #374151; line-height: 1.5; }
</style>
