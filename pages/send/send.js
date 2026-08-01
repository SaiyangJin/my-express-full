// pages/form/form.js
import { api, request } from '../../utils/request'

Page({
  data: {
    // 寄件人数据
    senderName: '',
    senderPhone: '',
    senderRegion: [],
    senderDetailAddress: '',
    
    // 收件人数据
    receiverName: '',
    receiverPhone: '',
    receiverRegion: [],
    receiverDetailAddress: '',
    
    // 物品数据
    itemInfo: '',
    weight: '',
    volume: '',
    
    // ===== 新增：预估价格相关 =====
    estimatedPrice: null,
    priceLoading: false
  },

  // ================= 1. 寄件人输入事件 =================
  onSenderNameInput(e) { this.setData({ senderName: e.detail.value }) },
  onSenderPhoneInput(e) { this.setData({ senderPhone: e.detail.value }) },
  onSenderRegionChange(e) { this.setData({ senderRegion: e.detail.value }) },
  onSenderDetailInput(e) { this.setData({ senderDetailAddress: e.detail.value }) },

  // ================= 2. 收件人输入事件 =================
  onReceiverNameInput(e) { this.setData({ receiverName: e.detail.value }) },
  onReceiverPhoneInput(e) { this.setData({ receiverPhone: e.detail.value }) },
  onReceiverRegionChange(e) { this.setData({ receiverRegion: e.detail.value }) },
  onReceiverDetailInput(e) { this.setData({ receiverDetailAddress: e.detail.value }) },

  // ================= 3. 物品输入事件 =================
  onItemInfoInput(e) { 
    this.setData({ itemInfo: e.detail.value })
    // 输入变化时清空预估价格
    this.clearEstimatedPrice()
  },
  onWeightInput(e) { 
    this.setData({ weight: e.detail.value })
    this.clearEstimatedPrice()
  },
  onVolumeInput(e) { 
    this.setData({ volume: e.detail.value })
    this.clearEstimatedPrice()
  },

  // ===== 新增：清空预估价格 =====
  clearEstimatedPrice() {
    if (this.data.estimatedPrice !== null) {
      this.setData({ estimatedPrice: null })
    }
  },

  // ================= 4. 从地址簿选择 =================
  selectFromAddressBook(e) {
    const { type } = e.currentTarget.dataset
    wx.navigateTo({
      url: `/pages/addressBook/addressBook?selectMode=true&selectType=${type}`
    })
  },

  // ===== 新增：获取预估价格 =====
  async getEstimatedPrice() {
    console.log("data",this.data);
    const data = this.data
    // 1. 校验必填字段
    if (!data.senderDetailAddress) {
      return wx.showToast({ title: '请先选择寄件人地址', icon: 'none' })
    }
    if (!data.receiverDetailAddress) {
      return wx.showToast({ title: '请先选择收件人地址', icon: 'none' })
    }
    if (!data.weight || Number(data.weight) <= 0) {
      return wx.showToast({ title: '请输入有效的重量', icon: 'none' })
    }
    if (!data.volume || Number(data.volume) < 0) {
      return wx.showToast({ title: '请输入有效的体积', icon: 'none' })
    }

    // 2. 构建请求参数
    const params = {
      startAddress: data.senderDetailAddress,
      endAddress: data.receiverDetailAddress,
      weight: Number(data.weight),
      volume: Number(data.volume)
    }

    // 3. 发起请求
    this.setData({ priceLoading: true })
    
    try {
      const res = await api.post('/user/order/getPrice', params)
      console.log("res",res);
    
      // 4. 处理返回数据（分转元）

        const priceYuan = (res.price / 100).toFixed(2)
        this.setData({ 
          estimatedPrice: priceYuan,
          priceLoading: false 
        })
        
        wx.showToast({ 
          title: '价格已更新', 
          icon: 'success',
          duration: 1500
        })

    } catch (error) {
      console.error('获取预估价格失败:', error)
      this.setData({ priceLoading: false })
      
      wx.showToast({ 
        title: error.message || '获取价格失败，请重试', 
        icon: 'none',
        duration: 2000
      })
    }
  },

  // ================= 5. 提交表单 =================
  async handleSubmit() {
    const data = this.data

    // 校验寄件人
    if (!data.senderName || !data.senderPhone || !data.senderDetailAddress) {
      return wx.showToast({ title: '请从地址簿选择寄件人', icon: 'none' })
    }
    // 校验收件人
    if (!data.receiverName || !data.receiverPhone || !data.receiverDetailAddress) {
      return wx.showToast({ title: '请从地址簿选择收件人', icon: 'none' })
    }
    // 校验物品
    if (!data.itemInfo || !data.weight || !data.volume) {
      return wx.showToast({ title: '请输入物品完整信息', icon: 'none' })
    }

    // 地址拼接
    const fullSenderAddress = data.senderRegion.length > 0
      ? data.senderRegion.join('') + data.senderDetailAddress
      : data.senderDetailAddress

    const fullReceiverAddress = data.receiverRegion.length > 0
      ? data.receiverRegion.join('') + data.receiverDetailAddress
      : data.receiverDetailAddress
    const userInfo = wx.getStorageSync('userInfo');

    const submitData = {
      senderName: data.senderName,
      senderPhone: data.senderPhone,
      senderAddress: fullSenderAddress,
      receiverName: data.receiverName,
      receiverPhone: data.receiverPhone,
      receiverAddress: fullReceiverAddress,
      itemInfo: data.itemInfo,
      weight: data.weight,
      volume: data.volume,
      userId: userInfo.id
    }

    wx.showLoading({ title: '提交中...' })

    try {
      const res = await api.post('/user/order/mallingSave', submitData)
      wx.hideLoading()
      wx.showToast({ title: '下单成功', icon: 'success' })
      
      // 可选：跳转到订单详情页或订单列表
      wx.redirectTo({
        url: '/pages/home/home'
      })
    } catch (error) {
      wx.hideLoading()
      wx.showToast({ title: '提交失败，请重试', icon: 'none' })
    }
  }
})