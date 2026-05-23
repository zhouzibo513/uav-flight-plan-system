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

  const parseResponseBody = async () => {
    try {
      return await response.json()
    } catch {
      return null
    }
  }

  if (!response.ok) {
    const errorResult = await parseResponseBody()

    if (response.status === 401 && !skipAuthRedirect) {
      clearAuthState()
      redirectToLogin()
    }

    const message = errorResult?.message || `请求失败：${response.status}`
    const error = new Error(message)
    error.code = errorResult?.code || response.status
    error.data = errorResult?.data
    throw error
  }

  const result = await parseResponseBody()

  if (!result) {
    throw new Error('系统错误')
  }

  if (result.code !== 200) {
    if (result.code === 401 && !skipAuthRedirect) {
      clearAuthState()
      redirectToLogin()
    }

    const message = result.message || '系统错误'
    const error = new Error(message)
    error.code = result.code
    error.data = result.data
    throw error
  }

  return result.data
}

export default request
