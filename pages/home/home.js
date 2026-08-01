import { api } from '../../utils/request'

Page({
  data: {
    userName: '用户',
    orders: [],
    loading: true,
    hasError: false,
    userInfo:wx.getStorageInfoSync("userInfo")
  },
  
  onLoad(options) {
    this.loadPageData()

  },
  
  async loadPageData() {
    try {
      this.setData({ loading: true, hasError: false })
      
      // 获取用户信息
      const userInfo = wx.getStorageSync('userInfo')
      console.log("userInfo",userInfo);

      if (userInfo) {
        this.setData({ userName: userInfo.name })
      }
      
      // 获取用户订单列表
      // const orders = await api.get('/user/orders/my-orders')
      // this.setData({ orders })
      
    } catch (error) {
      console.error('加载数据失败:', error)
      this.setData({ hasError: true })
      wx.showToast({ 
        title: '加载数据失败', 
        icon: 'none'
      })
      
    } finally {
      this.setData({ loading: false })
    }
  },
  
  // 刷新页面
  onPullDownRefresh() {
    this.loadPageData().finally(() => {
      wx.stopPullDownRefresh()
    })
  },
  handleLogout(){
    // wx.setStorageSync('token', res.token)
    wx.removeStorageSync('token');
    console.log("退出登錄",wx.getStorageSync('token'))
    wx.removeStorageSync('userInfo');
    wx.showToast({
      title:'退出成功',
      icon:'success'
    })
    setTimeout(()=>{
      wx.redirectTo({
        url: '/pages/login/login'
      })
    },1000);
  },
  // 重新加载
  retryLoad() {
    this.loadPageData()
  },
  goToForm(){
      wx.navigateTo({
        url: '/pages/send/send'
      })
  },
  viewHistory(){
    console.log("clicked@");
    wx.navigateTo({
      url: '/pages/myOrder/myOrder'
    })
  }
})