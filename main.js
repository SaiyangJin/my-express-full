import App from './App'
import {createPinia} from "pinia"
// // #ifndef VUE3
// import Vue from 'vue'
// import './uni.promisify.adaptor'


// // Vue.config.productionTip = false
// // App.mpType = 'app'
// // const app = new Vue({
// //   ...App
// // })

// // app.$mount()
// // #endif

// #ifdef VUE3
import { createSSRApp } from 'vue'
import {courierInfoStore} from "./pinia/courierInfoStore.js";
export function createApp() {
  const app = createSSRApp(App)
  const pinia=createPinia();
  
  app.use(pinia);
  

  const {courierInfo,getInfo}=courierInfoStore();
  
  getInfo();
  
  return {
    app
  }
}

// #endif