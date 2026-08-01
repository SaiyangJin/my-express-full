import { api } from '../../utils/request'

Page({
  data: {
    orderId: '',
    order: null,
    isLoading: true,
    statusText: '',
    statusIcon: '',
    showActions: true
  },

  onLoad(options) {
    if (options.id) {
      this.setData({ orderId: options.id })
      this.loadOrderDetail()
    } else {
      wx.showToast({
        title: '订单ID不存在',
        icon: 'none'
      })
      setTimeout(() => {
        wx.navigateBack()
      }, 1500)
    }
  },

  // 加载订单详情
  async loadOrderDetail() {
    this.setData({ isLoading: true })

    try {
      const res = await api.get(`/order/getDetail/${this.data.orderId}`)
      const order = res.data

      // 处理状态显示
      const statusInfo = this.getStatusInfo(order.status)

      this.setData({
        order: order,
        statusText: statusInfo.text,
        statusIcon: statusInfo.icon,
        showActions: statusInfo.showActions,
        isLoading: false
      })

      // 根据状态设置不同的导航栏颜色
      wx.setNavigationBarColor({
        frontColor: '#ffffff',
        backgroundColor: statusInfo.color
      })
    } catch (error) {
      console.error('加载订单详情失败:', error)
      wx.showToast({
        title: '加载失败',
        icon: 'none'
      })
      this.setData({ isLoading: false })
    }
  },

  // 获取状态信息
  getStatusInfo(status) {
    const statusMap = {
      'CREATED': {
        text: '待寄出',
        icon: '📦',
        color: '#07c160',
        showActions: true
      },
      'SHIPPED': {
        text: '已寄出',
        icon: '🚚',
        color: '#1890ff',
        showActions: true
      },
      'USER_CANCELED': {
        text: '已取消',
        icon: '❌',
        color: '#999999',
        showActions: false
      },
      'ADMIN_CANCELED': {
        text: '已取消',
        icon: '❌',
        color: '#999999',
        showActions: false
      }
    }
    return statusMap[status] || {
      text: status,
      icon: '📋',
      color: '#07c160',
      showActions: false
    }
  },

  // 取消订单
  async cancelOrder() {
    wx.showModal({
      title: '确认取消',
      content: '确定要取消这个订单吗？',
      success: async (res) => {
        if (res.confirm) {
          try {
            wx.showLoading({ title: '取消中...' })
            const result = await api.post(`/order/cancelOrder/${this.data.orderId}`)
            wx.hideLoading()
            
            wx.showToast({
              title: result.data?.msg || '取消成功',
              icon: 'success'
            })

            // 重新加载订单详情
            setTimeout(() => {
              this.loadOrderDetail()
            }, 1500)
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
  viewLogistics() {
    wx.showToast({
      title: '查看物流功能开发中',
      icon: 'none'
    })
    // TODO: 实现查看物流功能
  }
})