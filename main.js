import App from './App'
import {createPinia} from "pinia"

// #ifdef VUE3
import { createSSRApp } from 'vue'
import {driverInfoStore} from "./pinia/driverInfoStore";
export function createApp() {
  const app = createSSRApp(App)
  const pinia=createPinia();
  
  app.use(pinia);
  

  const {getInfo} = driverInfoStore();
  
  getInfo();
  
  return {
    app
  }
}

// #endif