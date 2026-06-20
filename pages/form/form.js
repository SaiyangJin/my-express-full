// pages/form/form.js
import { api } from '../../utils/request'

Page({
  data: {
    senderName: '',
    senderPhone: '',
    senderAddress: '',
    receiverName: '',
    receiverPhone: '',
    receiverAddress: '',
    itemInfo: '',
    submitting: false
  },
  
  // ... 其他输入事件保持不变
  
  async handleSubmit() {
    const {senderName,senderPhone,senderAddress, receiverName, receiverPhone, receiverAddress, itemInfo } = this.data
    
    // 验证
    if (!receiverName || !receiverPhone || !receiverAddress || !itemInfo||!senderName||!senderPhone||!senderAddress) {
      wx.showToast({ title: '请填写完整信息', icon: 'none' })
      return
    }
    
    this.setData({ submitting: true })
    
    try {
      // 调用后端创建订单接口
      const res = await api.post('/order/mallingSave', {
        senderName,
        senderPhone,
        senderAddress,
        receiverName,
        receiverPhone,
        receiverAddress,
        itemInfo,
        senderInfo: wx.getStorageSync('userInfo') // 发件人信息
      })
      
      wx.showToast({ title: '下单成功', icon: 'success' })
      
      // 跳转到订单详情或主页
      setTimeout(() => {
        wx.redirectTo({
          url: `/pages/send/send?orderId=${res.orderId}`
        })
      }, 1500)
      
    } catch (error) {
      console.error('下单失败:', error)
      wx.showToast({ 
        title: error.message || '下单失败', 
        icon: 'none'
      })
      
    } finally {
      this.setData({ submitting: false })
    }
  },

  onReceiverNameInput(e) {
    this.setData({ receiverName: e.detail.value })
  },
  
  onReceiverPhoneInput(e) {
    this.setData({ receiverPhone: e.detail.value })
  },

  onReceiverAddressInput(e) {
    this.setData({ receiverAddress: e.detail.value })
  },
  
  onSenderNameInput(e) {
    this.setData({ senderName: e.detail.value })
  },
  onSenderPhoneInput(e) {
    this.setData({ senderPhone: e.detail.value })
  },
  
  onSenderAddressInput(e) {
    this.setData({ senderAddress: e.detail.value })
  },
  onItemInfoInput(e) {
    this.setData({ itemInfo: e.detail.value })
  },

})