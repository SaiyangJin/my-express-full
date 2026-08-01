import { api } from '../../utils/request'

Page({
  data: {
    currentTab: 0,
    orderList: [],
    isLoading: false,
    isRefreshing: false,
    hasMore: true,
    page: 1,
    pageSize: 10
  },

  onLoad() {
    this.loadOrders()
  },

  onShow() {
    // 页面显示时刷新数据
    this.refreshData()
  },

  // 切换标签
  switchTab(e) {
    const tab = parseInt(e.currentTarget.dataset.tab)
    if (this.data.currentTab === tab) return

    this.setData({
      currentTab: tab,
      orderList: [],
      page: 1,
      hasMore: true
    })
    this.loadOrders()
  },

  // 加载订单列表
  async loadOrders() {
    if (this.data.isLoading || !this.data.hasMore) return

    this.setData({ isLoading: true })

    try {
      // 根据当前tab确定type参数：0->1(未寄出), 1->2(已寄出), 2->3(已取消)
      const type = this.data.currentTab + 1
      
      const res = await api.get('/user/order/getPage', {
        type: type,
        pageNum: this.data.page,
        pageSize: this.data.pageSize
      })
      console.log("res",res);
      const orders = res || []
      
      // 处理订单状态文本
      const processedOrders = orders.list.map(order => ({
        ...order,
        statusText: this.getStatusText(order.status)
      }))

      this.setData({
        orderList: [...this.data.orderList, ...processedOrders],
        page: this.data.page + 1,
        hasMore: orders.length === this.data.pageSize,
        isLoading: false,
        isRefreshing: false
      })
    } catch (error) {
      console.error('加载订单失败:', error)
      wx.showToast({
        title: '加载失败',
        icon: 'none'
      })
      this.setData({
        isLoading: false,
        isRefreshing: false
      })
    }
  },

  // 获取状态文本
  getStatusText(status) {
    const statusMap = {
      'CREATED': '待寄出',
      'SHIPPED': '已寄出',
      'USER_CANCELED': '已取消',
      'ADMIN_CANCELED': '已取消'
    }
    return statusMap[status] || status
  },

  // 下拉刷新
  onRefresh() {
    this.setData({
      isRefreshing: true,
      orderList: [],
      page: 1,
      hasMore: true
    })
    this.loadOrders()
  },

  // 刷新数据（从第一页开始）
  refreshData() {
    this.setData({
      orderList: [],
      page: 1,
      hasMore: true
    })
    this.loadOrders()
  },

  // 加载更多
  loadMore() {
    if (!this.data.isLoading && this.data.hasMore) {
      this.loadOrders()
    }
  },

  // 跳转到详情页
  goToDetail(e) {
    const id = e.currentTarget.dataset.id
    wx.navigateTo({
      url: `/pages/orderDetail/orderDetail?id=${id}`
    })
  },

  // 取消订单
  async cancelOrder(e) {
    const id = e.currentTarget.dataset.id

    wx.showModal({
      title: '确认取消',
      content: '确定要取消这个订单吗？',
      success: async (res) => {
        if (res.confirm) {
          try {
            wx.showLoading({ title: '取消中...' })
            const result = await api.post(`/user/order/cancelOrder/${id}`)
            wx.hideLoading()
            
            wx.showToast({
              title: result?.msg || '取消成功',
              icon: 'success'
            })

            // 刷新列表
            this.refreshData()
          } catch (error) {
            wx.hideLoading()
            console.error('取消订单失败:', error)
            wx.showToast({
              title: '取消失败',
              icon: 'none'
            })
          }
        }
      }
    })
  },

  // 查看物流
  viewLogistics(e) {
    const id = e.currentTarget.dataset.id
    wx.showToast({
      title: '查看物流功能开发中',
      icon: 'none'
    })
    // TODO: 实现查看物流功能
    // wx.navigateTo({
    //   url: `/pages/logistics/logistics?id=${id}`
    // })
  },

  // 阻止事件冒泡
  stopPropagation() {
    // 空函数，用于阻止按钮点击事件冒泡到父元素
  }
})