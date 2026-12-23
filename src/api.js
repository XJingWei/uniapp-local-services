import { ref } from 'vue'
const api = import.meta.env.VITE_API || 'http://127.0.0.1:8097/api'

function request(path, method, data) {
  return new Promise((resolve, reject) => {
    uni.request({
      url: api + path, method, data, timeout: 8000,
      success(res) {
        if (res.statusCode >= 200 && res.statusCode < 300) resolve(res.data)
        else reject(new Error(res.data?.detail || '操作未完成，请检查输入内容'))
      },
      fail() { reject(new Error('本地服务连接失败，请确认 Java 服务已启动')) }
    })
  })
}

export function useScreen(query) {
  const result = ref(null)
  const error = ref('')
  const busy = ref(false)
  let generation = 0

  async function load() {
    const current = ++generation
    if (!busy.value) result.value = null
    error.value = ''
    try {
      const [path, params] = query()
      const response = await request(path, 'GET', params)
      if (current === generation) result.value = response
    } catch (e) {
      if (current === generation) error.value = e.message
    }
  }

  async function post(path, data, done) {
    if (busy.value) return
    busy.value = true
    try {
      await request(path, 'POST', data)
      done?.()
      await load()
    } catch (e) {
      error.value = e.message
    } finally {
      busy.value = false
    }
  }
  return { result, error, busy, load, post }
}
