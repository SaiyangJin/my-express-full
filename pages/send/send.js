// pages/form/form.js
import { api, request } from '../../utils/request'

Page({
  data: {
    // 寄件人数据
    senderName: '',
    senderPhone: '',
    senderRegion: [],         // 保留字段兼容原逻辑，但不再使用 picker
    senderDetailAddress: '',  // 现在直接存完整地址
    
    // 收件人数据
    receiverName: '',
    receiverPhone: '',
    receiverRegion: [],
    receiverDetailAddress: '',
    
    // 物品数据
    itemInfo: '',
    weight: '',
    volume: ''
  },

  // ================= 1. 寄件人输入事件（保留，虽然 input 已 disabled）=================
  onSenderNameInput(e) { this.setData({ senderName: e.detail.value }) },
  onSenderPhoneInput(e) { this.setData({ senderPhone: e.detail.value }) },
  onSenderRegionChange(e) { this.setData({ senderRegion: e.detail.value }) },
  onSenderDetailInput(e) { this.setData({ senderDetailAddress: e.detail.value }) },

  // ================= 2. 收件人输入事件（保留）=================
  onReceiverNameInput(e) { this.setData({ receiverName: e.detail.value }) },
  onReceiverPhoneInput(e) { this.setData({ receiverPhone: e.detail.value }) },
  onReceiverRegionChange(e) { this.setData({ receiverRegion: e.detail.value }) },
  onReceiverDetailInput(e) { this.setData({ receiverDetailAddress: e.detail.value }) },

  // ================= 3. 物品输入事件（保持原样）=================
  onItemInfoInput(e) { this.setData({ itemInfo: e.detail.value }) },
  onWeightInput(e) { this.setData({ weight: e.detail.value }) },
  onVolumeInput(e) { this.setData({ volume: e.detail.value }) },

  // ================= 4. 从地址簿选择（新增）=================
  selectFromAddressBook(e) {
    const { type } = e.currentTarget.dataset
    wx.navigateTo({
      url: `/pages/addressBook/addressBook?selectMode=true&selectType=${type}`
    })
  },

  // ================= 5. 提交表单（修改了地址拼接逻辑）=================
  async handleSubmit() {
    const data = this.data

    // 校验寄件人（现在直接判断完整地址字段）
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

    // 地址拼接：如果 region 有值就拼，没有就直接用 detailAddress（从地址簿选的就是完整地址）
    const fullSenderAddress = data.senderRegion.length > 0
      ? data.senderRegion.join('') + data.senderDetailAddress
      : data.senderDetailAddress

    const fullReceiverAddress = data.receiverRegion.length > 0
      ? data.receiverRegion.join('') + data.receiverDetailAddress
      : data.receiverDetailAddress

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

    const res = await api.post('/order/mallingSave', submitData)
    wx.hideLoading()
    wx.showToast({ title: '下单成功', icon: 'success' })
  }
})