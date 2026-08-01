// pages/login/login.js
import { api } from '../../utils/request' // request 没必要导入，只用 api 即可

Page({
  data: {
    account: 'mita123',
    password: '123456',
    loading: false,
    activeField: '' 
  },
  
  onAccountInput(e) {
    this.setData({ account: e.detail.value })
  },
  
  onPasswordInput(e) {
    this.setData({ password: e.detail.value })
  },

    // 添加这两个事件实现聚焦高亮
    onFocus(e) {
      this.setData({ activeField: e.currentTarget.dataset.field })
    },
  
    onBlur() {
      this.setData({ activeField: '' })
    },
  
  async handleLogin() {
    const { account, password } = this.data
    
    // 简单验证
    if (!account || !password) {
      wx.showToast({ title: '请填写账号密码', icon: 'none' })
      return
    }

    this.setData({ loading: true })
    
    // 【修复3】：必须加 try-catch，防止崩溃抛出 MiniProgramError
    try {
      // 调用后端登录接口 (showLoading传false是因为下面要自定义提示)
      const res = await api.post('/user/auth/login', { account, password }, false)
      
      console.log("拦截器解包后的真实res:", res);
      
      // 【修复1 & 2】：去掉多余的 .data，并将 userInfoVO 改为后端真实的 infoVO
      wx.setStorageSync('token', res.token)
      wx.setStorageSync('userInfo', res.infoVO)
      
      wx.showToast({ title: '登录成功', icon: 'success' })
      
      // 跳转到主页
      setTimeout(() => {
        wx.redirectTo({ url: '/pages/home/home' })
      }, 1000)
      
    } catch (error) {
      console.error('账号密码登录失败:', error)
      // 如果拦截器已经弹过 toast 了，这里可以不再弹，或者补充提示
      wx.showToast({ title: '登录失败，请检查账号密码', icon: 'none' })
    } finally {
      // 【优化】：无论成功失败，都要把 loading 状态重置
      this.setData({ loading: false })
    }
  },
  
  // 微信一键登录（逻辑是对的，但为了严谨也修正一下字段防御）
  async handleWechatLogin() {
    try {
      // 1. 获取微信code
      const loginRes = await wx.login({ timeout: 5000 })
      const code = loginRes.code
      
      if (!code) {
        throw new Error('获取微信code失败')
      }
      
      // 2. 调用后端接口
      const res = await api.post('/user/auth/wechat-login', { code }, false)
      
      // 3. 保存用户信息 (同样不需要 res.data)
      wx.setStorageSync('token', res.token)
      wx.setStorageSync('userInfo', res.infoVO || res.user) // 兼容不同后端命名
      
      wx.showToast({ title: '登录成功', icon: 'success' })
      
      setTimeout(() => {
        wx.redirectTo({ url: '/pages/send/send' })
      }, 1000)
      
    } catch (error) {
      console.error('微信登录失败:', error)
      wx.showToast({ title: '微信登录失败，请重试', icon: 'none' })
    }
  }
})