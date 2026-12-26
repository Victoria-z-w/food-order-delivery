/** 格式化直线距离展示 */
export function formatDistanceText(distanceMeters: number) {
  if (distanceMeters < 1000)
    return `${Math.round(distanceMeters)}m`
  return `${(distanceMeters / 1000).toFixed(1)}km`
}
