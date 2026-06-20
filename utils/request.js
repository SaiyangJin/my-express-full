// utils/request.js
const BASE_URL = 'http://localhost:8080' // 替换为你的后端地址

// 请求拦截器
const request = async (options) => {
  const { url, method = 'GET', data = {}, showLoading = true } = options
  
  // 显示加载
  if (showLoading) {
    wx.showLoading({
      title: '加载中...',
      mask: true
    })
  }
  
  try {
    // 获取token
    const token = wx.getStorageSync('token') || ''
    
    // 发起请求
    const res = await new Promise((resolve, reject) => {
      wx.request({
        url: BASE_URL + url,
        method: method.toUpperCase(),
        data: data,
        header: {
          'Content-Type': 'application/json',
          'Authorization': token ? `Bearer ${token}` : ''
        },
        success: (res) => {
          if (res.statusCode === 200) {
            resolve(res.data)
          } else {
            reject(res.data || { message: '请求失败' })
          }
        },
        fail: (err) => {
          reject({ message: '网络请求失败', error: err })
        }
      })
    })
    
    return res
    
  } catch (error) {
    // 统一错误处理
    const errorMsg = error.message || '请求失败'
    wx.showToast({
      title: errorMsg,
      icon: 'none',
      duration: 2000
    })
    throw error
    
  } finally {
    // 隐藏加载
    if (showLoading) {
      wx.hideLoading()
    }
  }
}




// 封装常用方法
export const api = {
  // GET请求
  get(url, params = {}, showLoading = true) {
    return request({ url, method: 'GET', data: params, showLoading })
  },
  
  // POST请求
  post(url, data = {}, showLoading = true) {
    return request({ url, method: 'POST', data, showLoading })
  },
  
  // PUT请求
  put(url, data = {}, showLoading = true) {
    return request({ url, method: 'PUT', data, showLoading })
  },
  
  // DELETE请求
  delete(url, params = {}, showLoading = true) {
    return request({ url, method: 'DELETE', data: params, showLoading })
  }
}



// 暴露出去
export default request