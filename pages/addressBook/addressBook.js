// pages/addressBook/addressBook.js
import { api } from '../../utils/request'

Page({
  data: {
    addressList: [],
    loading: true,
    pageNum: 1,
    pageSize: 10,
    hasMore: true,
    totalCount: 0,
    editingId: null,
    showEditModal: false,
    
    formData: {
      name: '',
      phone: '',
      region: [],         // 省市区（仅在弹窗中使用）
      detailAddress: '',  // 详细地址（编辑时存放完整地址）
      isDefault: 0
    },
    
    selectMode: false,
    selectType: ''
  },

  onLoad(options) {
    if (options.selectMode === 'true') {
      this.setData({
        selectMode: true,
        selectType: options.selectType || ''
      })
      wx.setNavigationBarTitle({ title: '选择地址' })
    } else {
      wx.setNavigationBarTitle({ title: '地址簿' })
    }
    this.loadAddressList()
  },

  onReachBottom() {
    if (this.data.hasMore && !this.data.loading) {
      this.loadAddressList(true)
    }
  },

  onPullDownRefresh() {
    this.setData({ pageNum: 1, addressList: [], hasMore: true })
    this.loadAddressList().then(() => wx.stopPullDownRefresh())
  },

  // ================= 加载地址列表 =================
  async loadAddressList(isLoadMore = false) {
    if (this.data.loading && isLoadMore) return
    this.setData({ loading: true })
    
    try {
      const res = await api.get('/user/addressBook/getPage', {
        pageNum: this.data.pageNum,
        pageSize: this.data.pageSize
      })
      
        const newList = res.list || []
        const totalCount = parseInt(res.count) || 0
        const currentList = isLoadMore ? [...this.data.addressList, ...newList] : newList
        
        this.setData({
          addressList: currentList,
          totalCount: totalCount,
          hasMore: currentList.length < totalCount,
          pageNum: this.data.pageNum + 1,
          loading: false
        })
    } catch (error) {
      console.error('加载地址列表失败:', error)
      wx.showToast({ title: '加载失败', icon: 'none' })
      this.setData({ loading: false })
    }
  },

  // ================= 显示新增弹窗 =================
  showAddModal() {
    this.setData({
      editingId: null,
      showEditModal: true,
      formData: { name: '', phone: '', region: [], detailAddress: '', isDefault: 0 }
    })
  },

  // ================= 显示编辑弹窗 =================
  showEditModal(e) {
    const { id } = e.currentTarget.dataset
    const address = this.data.addressList.find(item => item.id === id)
    if (!address) return
    
    // 编辑时：后端只存了完整地址字符串，无法精确拆分省市区
    // 所以将完整地址放入 detailAddress，region 留空让用户重新选（或手动修改）
    this.setData({
      editingId: id,
      showEditModal: true,
      formData: {
        name: address.name,
        phone: address.phone,
        region: [],
        detailAddress: address.address, // 完整地址放入此处
        isDefault: address.isDefault
      }
    })
  },

  closeEditModal() {
    this.setData({ showEditModal: false })
  },

  // ================= 弹窗表单输入事件 =================
  onNameInput(e) { this.setData({ 'formData.name': e.detail.value }) },
  onPhoneInput(e) { this.setData({ 'formData.phone': e.detail.value }) },
  onRegionChange(e) { 
    this.setData({ 'formData.region': e.detail.value })
  },
  onDetailAddressInput(e) { this.setData({ 'formData.detailAddress': e.detail.value }) },
  onDefaultChange(e) { this.setData({ 'formData.isDefault': e.detail.value ? 1 : 0 }) },

  // ================= 保存地址（新增/编辑）- 只拼装完整地址发请求 =================
  async handleSaveAddress() {
    const { formData, editingId } = this.data
    
    if (!formData.name.trim()) {
      return wx.showToast({ title: '请输入姓名', icon: 'none' })
    }
    if (!/^1[3-9]\d{9}$/.test(formData.phone)) {
      return wx.showToast({ title: '请输入正确的手机号', icon: 'none' })
    }
    if (!formData.detailAddress.trim()) {
      return wx.showToast({ title: '请输入详细地址', icon: 'none' })
    }
    
    // 拼装完整地址：省市区 + 详细地址
    const fullAddress = formData.region.join('') + formData.detailAddress
    
    const submitData = {
      name: formData.name,
      phone: formData.phone,
      address: fullAddress, // 发请求时只传完整地址
      userId: wx.getStorageSync('userId') || '121231122332123',
      isDefault: formData.isDefault
    }
    
    wx.showLoading({ title: '保存中...' })
    
    try {
      if (editingId) {
        await api.post('/user/addressBook/update', { id: editingId, ...submitData })
        wx.showToast({ title: '修改成功', icon: 'success' })
      } else {
        await api.post('/addressBook/create', submitData)
        wx.showToast({ title: '添加成功', icon: 'success' })
      }
      
      this.setData({ showEditModal: false })
      // 刷新列表
      this.setData({ pageNum: 1, addressList: [], hasMore: true })
      await this.loadAddressList()
    } catch (error) {
      console.error('保存地址失败:', error)
      wx.showToast({ title: '保存失败', icon: 'none' })
    } finally {
      wx.hideLoading()
    }
  },

  // ================= 删除地址 =================
  handleDeleteAddress(e) {
    const { id } = e.currentTarget.dataset
    wx.showModal({
      title: '确认删除',
      content: '确定要删除这个地址吗？',
      success: async (res) => {
        if (res.confirm) {
          wx.showLoading({ title: '删除中...' })
          try {
            await api.post(`/user/addressBook/delete/${id}`)
            wx.showToast({ title: '删除成功', icon: 'success' })
            const newList = this.data.addressList.filter(item => item.id !== id)
            this.setData({
              addressList: newList,
              totalCount: this.data.totalCount - 1
            })
          } catch (error) {
            wx.showToast({ title: '删除失败', icon: 'none' })
          } finally {
            wx.hideLoading()
          }
        }
      }
    })
  },

  // ================= 选择地址回填到表单页 =================
  handleSelectAddress(e) {
    if (!this.data.selectMode) return
    
    const { id } = e.currentTarget.dataset
    const address = this.data.addressList.find(item => item.id === id)
    if (!address) return
    
    const pages = getCurrentPages()
    const prevPage = pages[pages.length - 2]
    
    if (prevPage) {
      const type = this.data.selectType
      
      if (type === 'sender') {
        prevPage.setData({
          senderName: address.name,
          senderPhone: address.phone,
          senderRegion: [],                    // 清空 region
          senderDetailAddress: address.address  // 直接存完整地址
        })
      } else if (type === 'receiver') {
        prevPage.setData({
          receiverName: address.name,
          receiverPhone: address.phone,
          receiverRegion: [],
          receiverDetailAddress: address.address
        })
      }
    }
    
    wx.navigateBack()
  }
})