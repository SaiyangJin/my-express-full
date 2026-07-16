// pages/form/form.js
import { api,request } from '../../utils/request' // 引入你的请求封装

Page({
  data: {
    // 寄件人数据
    senderName: '',
    senderPhone: '',
    senderRegion: [],         // 存省市区数组，如 ['浙江省', '杭州市', '西湖区']
    senderDetailAddress: '',  // 存详细地址
    
    // 收件人数据
    receiverName: '',
    receiverPhone: '',
    receiverRegion: [],
    receiverDetailAddress: '',
    
    // 物品数据
    itemInfo: '',
    weight:'',
    volume:''
  },

  // ================= 1. 寄件人输入事件 =================
  onSenderNameInput(e) {
    this.setData({ senderName: e.detail.value })
  },
  onSenderPhoneInput(e) {
    this.setData({ senderPhone: e.detail.value })
  },
  // 监听寄件省市区选择
  onSenderRegionChange(e) {
    this.setData({ senderRegion: e.detail.value })
  },
  // 监听寄件详细地址输入
  onSenderDetailInput(e) {
    this.setData({ senderDetailAddress: e.detail.value })
  },

  // ================= 2. 收件人输入事件 =================
  onReceiverNameInput(e) {
    this.setData({ receiverName: e.detail.value })
  },
  onReceiverPhoneInput(e) {
    this.setData({ receiverPhone: e.detail.value })
  },
  // 监听收件省市区选择
  onReceiverRegionChange(e) {
    this.setData({ receiverRegion: e.detail.value })
  },
  // 监听收件详细地址输入
  onReceiverDetailInput(e) {
    this.setData({ receiverDetailAddress: e.detail.value })
  },

  // ================= 3. 物品输入事件 =================
  onItemInfoInput(e) {
    this.setData({ itemInfo: e.detail.value })
  },
  onWeightInput(e){
    this.setData({ weight: e.detail.value })
  },
  onVolumeInput(e){
    this.setData({ volume: e.detail.value })
  },

  // ================= 4. 提交表单 =================
  async handleSubmit() {
    const data = this.data

    // 简单的必填校验
    if (!data.senderName || !data.senderPhone || data.senderRegion.length === 0 || !data.senderDetailAddress) {
      return wx.showToast({ title: '请完善寄件人信息', icon: 'none' })
    }
    if (!data.receiverName || !data.receiverPhone || data.receiverRegion.length === 0 || !data.receiverDetailAddress) {
      return wx.showToast({ title: '请完善收件人信息', icon: 'none' })
    }
    if (!data.itemInfo||!data.weight||!data.volume) {
      return wx.showToast({ title: '请输入物品完整信息', icon: 'none' })
    }

    // 将省市区数组和详细地址拼接成完整字符串 (例如: "浙江省杭州市西湖区文一西路1号")
    const fullSenderAddress = data.senderRegion.join("") + data.senderDetailAddress
    const fullReceiverAddress = data.receiverRegion.join("") + data.receiverDetailAddress


    // 组装发给后端的数据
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
    }

    wx.showLoading({ title: '提交中...' })

    // 调用接口 (请根据你实际的接口路径修改)
    const res=await api.post('/order/mallingSave', submitData);
    wx.hideLoading()
    wx.showToast({ title: '下单成功', icon: 'success' })
      
      // 提交成功后，延时跳转回首页或订单列表页
      setTimeout(() => {
        wx.redirectTo({ url: '/pages/send/send' })
      }, 1500)
  }
})