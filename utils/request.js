// utils/request.js
const BASE_URL = 'http://localhost:8080' // 替换为你的后端地址

export const request = async (options) => {
  const { url, method = 'GET', data = {}, showLoading = true } = options
  
  if (showLoading) {
    wx.showLoading({ title: '加载中...', mask: true })
  }
  
  try {
    const token = wx.getStorageSync('token') || ''
    console.log("token?",token);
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
          console.log("success", res);
          
          // 【修复1】HTTP 状态码应该读 res.statusCode，而不是 res.code
          if (res.statusCode === 401) {
            wx.removeStorageSync('token')
            wx.showToast({ title: '登录已过期', icon: 'none' })
            wx.redirectTo({ url: '/pages/login/login' })
            return reject(new Error('未授权'))
          }
          
          if (res.statusCode < 200 || res.statusCode >= 300) {
            wx.showToast({ title: `网络错误(${res.statusCode})`, icon: 'none' })
            return reject(res.data || { message: '请求失败' })
          }
          
          // 【修复2】业务数据在 res.data 里，从这里面取 code
          const resData = res.data
          
          // 判断是否是标准包装格式 { code: 200, data: {...}, msg: null }
          if (resData && typeof resData === 'object' && 'code' in resData) {
            if (resData.code !== 200) {
              if(resData.cpde==401){
                wx.removeStorageSync('token')
                wx.showToast({ title: '登录已过期', icon: 'none' })
                wx.redirectTo({ url: '/pages/login/login' })
                return reject(new Error('未授权'))
              }
              // 防止 msg 为 null 时 toast 显示 "null"
              wx.showToast({ title: resData.msg || '操作失败', icon: 'none' })
              return reject(resData)
            }
            // code === 200，解包返回内层真正的业务数据
            return resolve(resData.data)
          }
          
          // 如果后端没有包装 code，直接返回原始数据
          resolve(resData)
        },
        fail: (err) => {
          console.log("error", err);
          wx.showToast({ title: '网络请求失败', icon: 'none' })
          reject({ message: '网络请求失败', error: err })
        }
      })
    })
    
    return res
    
  } finally {
    if (showLoading) {
      wx.hideLoading()
    }
  }
}

// 封装常用方法 (保持不变)
export const api = {
  get(url, params = {}, showLoading = true) {
    return request({ url, method: 'GET', data: params, showLoading })
  },
  post(url, data = {}, showLoading = true) {
    return request({ url, method: 'POST', data, showLoading })
  },
  put(url, data = {}, showLoading = true) {
    return request({ url, method: 'PUT', data, showLoading })
  },
  delete(url, params = {}, showLoading = true) {
    return request({ url, method: 'DELETE', data: params, showLoading })
  }
}