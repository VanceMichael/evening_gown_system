/**
 * 最小 loading 时间工具函数
 * 确保 loading 动画至少展示指定时长，避免闪烁
 * @param {number} minMs 最小展示时间（毫秒），默认 300
 */
export function withMinLoading(asyncFn, minMs = 300) {
  return async (...args) => {
    const start = Date.now()
    const result = await asyncFn(...args)
    const elapsed = Date.now() - start
    if (elapsed < minMs) {
      await new Promise(resolve => setTimeout(resolve, minMs - elapsed))
    }
    return result
  }
}
