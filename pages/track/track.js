// pages/track/track.js
import {api} from "../../utils/request"
Page({

  /**
   * 页面的初始数据
   */
  data: {
    center:{
      latitude:0,
      longitude:0
    },
    polyline:[],
    markers:[],
    orderId:"",
    trackCurrentInfoDTO:{}
  },

  /**
   * 生命周期函数--监听页面加载
   */
  onLoad(options) {
    this.setData({orderId:options.orderId})
    this.drawMap();
  },
  async drawMap(){
    const res=await api.get(`/user/order/track?orderId=${this.data.orderId}`)
    console.log("res",res);
    const routePoints = res.list;
    this.setData({trackCurrentInfoDTO:res.trackCurrentInfoDTO})
    this.setData({center:this.centerCalculate(routePoints)})
    const polyline=[{
      points:routePoints,
      width: 5,
      color:"#76af68",    
      arrowLine:true       
    }];
    const markers=[{
      id:1,
      latitude:this.data.trackCurrentInfoDTO.latitude??0,
      longitude:this.data.trackCurrentInfoDTO.longitude??0,
      iconPath:'../../static/car.png',
      width:40,
      height:40,
      anchor: { x: 0.5, y: 0.5 },
      callout: {
        content: "目前到达: " + this.data.trackCurrentInfoDTO.curCityName + "\n下一站到达: " + this.data.trackCurrentInfoDTO.nextCityName,
        color: "#333",
        fontSize: 18,
        bgColor: "#fff",
        borderRadius: 8,
        padding: 8,
        borderColor: "#73af60",
        borderWidth: 2,
        display: 'ALWAYS',      // 常显，不点击也显示
        // callout 没有 x/y 偏移，它默认就在图标正上方
      }
    },{
      id:2,
      latitude:routePoints[0]?.latitude??32.0271,
      //可选链?.不为空才调用latitude
      longitude:routePoints[0]?.longitude??120.8612,
      width:30,
      height:30,
      label:{
        content:"起点 "+res.startCityName,
        fontSize:18,
        bgColor:"#fff",
        borderRadius:8,
        padding:3,
        borderColor:"#73af60",
        borderWidth:1,
      }
    },{
      id:3,
      latitude:routePoints[routePoints.length-1]?.latitude??32.0360,
      //可选链?.不为空才调用latitude
      longitude:routePoints[routePoints.length-1]?.longitude??120.8872,
      width:30,
      height:30,
      label:{
        content:"终点 "+res.endCityName,
        fontSize:18,
        bgColor:"#fff",
        borderRadius:8,
        padding:2,
        borderColor:"#73af60",
        borderWidth:1
      }
    }]
    this.setData({polyline:polyline,markers:markers});
    //自适应缩放
    this.setFitView(routePoints);
  },
  setFitView(routePoints){
    const mapContext=wx.createMapContext("my-map-1");
    mapContext.includePoints({
      points:routePoints,
      padding:[80,80,80,80]
    })
  },
  centerCalculate(data){
    console.log("data",data)
    let latitude=0;
    let longitude=0;
    data.forEach((element,index) => {
      latitude+=element.latitude;
      longitude+=element.longitude;
    });
    return {
      latitude:(latitude/data.length).toFixed(6),
      longitude:(longitude/data.length).toFixed(6)
    }
  },


  /**
   * 生命周期函数--监听页面初次渲染完成
   */
  onReady() {

  },

  /**
   * 生命周期函数--监听页面显示
   */
  onShow() {

  },

  /**
   * 生命周期函数--监听页面隐藏
   */
  onHide() {

  },

  /**
   * 生命周期函数--监听页面卸载
   */
  onUnload() {

  },

  /**
   * 页面相关事件处理函数--监听用户下拉动作
   */
  onPullDownRefresh() {

  },

  /**
   * 页面上拉触底事件的处理函数
   */
  onReachBottom() {

  },

  /**
   * 用户点击右上角分享
   */
  onShareAppMessage() {

  }
})