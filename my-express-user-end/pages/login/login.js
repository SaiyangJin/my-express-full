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
      
      
      // 【修复1 & 2】：去掉多余的 .data，并将 userInfoVO 改为后端真实的 infoVO
      wx.setStorageSync('token', res.token)
      wx.setStorageSync('userInfo', res.infoVO)
      
      wx.showToast({ title: '登录成功', icon: 'success' })
      
      // 跳转到主页
      setTimeout(() => {
        wx.redirectTo({ url: '/pages/home/home' })
      }, 1000)
      
    } finally {
      // 【优化】：无论成功失败，都要把 loading 状态重置
      this.setData({ loading: false })
    }
  },
})