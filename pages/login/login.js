// pages/login/login.js
import { api } from '../../utils/request'

Page({
  data: {
    account: '',
    password: '',
    loading: false
  },
  
  onAccountInput(e) {
    this.setData({ account: e.detail.value })
  },
  
  onPasswordInput(e) {
    this.setData({ password: e.detail.value })
  },
  
  async handleLogin() {
    const { account, password } = this.data
    
    // 简单验证
    if (!account || !password) {
      wx.showToast({ title: '请填写账号密码', icon: 'none' })
      return
    }
    
    this.setData({ loading: true })
    
    try {
      // 调用后端登录接口
      const res = await api.post('/auth/login', {
        account,password
      }, false)
      console.log("res",res);
      if(res.code!=200){
        console.error('登录失败:', res.msg)
        wx.showToast({ 
          title: res.msg|| '登录失败', 
          icon: 'none'
        })
        return Promise.reject(new Error(res.msg || "请求失败"))
      }
      console.log("res.data.token",res.data.token);
      // 保存token和用户信息
      wx.setStorageSync('token', res.data.token)
      wx.setStorageSync('userInfo', res.data.userInfoVO)
      
      wx.showToast({ title: '登录成功', icon: 'success' })
      
      // 跳转到主页
      setTimeout(() => {
        wx.redirectTo({
          url: '/pages/send/send'
        })
      }, 1000)
      
    } catch (error) {
      console.error('登录失败:', error)
      wx.showToast({ 
        title: error.message || '登录失败', 
        icon: 'none'
      })
      
    } finally {
      this.setData({ loading: false })
    }
  },
  
  // 微信一键登录（更安全）
  async handleWechatLogin() {
    try {
      // 1. 获取微信code
      const { code } = await wx.login({
        timeout: 5000
      })
      
      // 2. 调用后端接口
      const res = await api.post('/auth/wechat-login', { code }, false)
      
      // 3. 保存用户信息
      wx.setStorageSync('token', res.token)
      wx.setStorageSync('userInfo', res.user)
      
      wx.showToast({ title: '登录成功', icon: 'success' })
      
      setTimeout(() => {
        wx.redirectTo({
          url: '/pages/send/send'
        })
      }, 1000)
      
    } catch (error) {
      console.error('微信登录失败:', error)
      wx.showToast({ 
        title: '微信登录失败，请重试', 
        icon: 'none'
      })
    }
  }
})