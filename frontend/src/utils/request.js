import { clearAuthState } from '@/utils/auth'

const BASE_URL = '/api'

function redirectToLogin() {
  import('@/router').then(({ default: router }) => {
    if (router.currentRoute.value.path !== '/login') {
      router.replace('/login')
    }
  })
}

function buildUrl(url, params) {
  const searchParams = new URLSearchParams()

  if (params) {
    Object.entries(params).forEach(([key, value]) => {
      if (value !== undefined && value !== null && value !== '') {
        searchParams.set(key, value)
      }
    })
  }

  const query = searchParams.toString()

  return `${BASE_URL}${url}${query ? `?${query}` : ''}`
}

export async function request(url, options = {}) {
  const { params, data, headers = {}, skipAuthRedirect = false, ...rest } = options
  const token = localStorage.getItem('uav_token')
  const isFormData = data instanceof FormData

  const response = await fetch(buildUrl(url, params), {
    ...rest,
    headers: {
      ...(isFormData ? {} : { 'Content-Type': 'application/json' }),
      ...(token ? { Authorization: `Bearer ${token}` } : {}),
      ...headers
    },
    body: data === undefined ? undefined : isFormData ? data : JSON.stringify(data)
  })

  if (!response.ok) {
    if (response.status === 401 && !skipAuthRedirect) {
      clearAuthState()
      redirectToLogin()
    }

    let message = `请求失败：${response.status}`

    try {
      const errorResult = await response.json()
      message = errorResult.message || message
    } catch {
      // Ignore non-JSON error responses.
    }

    throw new Error(message)
  }

  const result = await response.json()

  if (result.code !== 200) {
    if (result.code === 401 && !skipAuthRedirect) {
      clearAuthState()
      redirectToLogin()
    }

    const message = result.message || '系统错误'
    throw new Error(message)
  }

  return result.data
}

export default request
