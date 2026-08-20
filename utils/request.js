import {driverInfoStore} from "../pinia/driverInfoStore.js";
const {driverInfo,isUserInfoEmpty,loginOut} = driverInfoStore();

const BASE_URL="http://localhost:8080";
//白名单
const white_list=["/driver/login","/auth/login"];


//接下来是获取token方法 
const getToken=async()=>{
	console.log("本地");
	try{		
		console.log("本地的tokne");
		const token=await uni.getStorage({key:"token"});
		console.log("本地的tokne",token);
		header.Authorization=token.data;
	}catch(e){
	}
	
};
//获取header
const header={
	'content-type':'application/json',
	//内容类型传的是json类型的数据(前端)
	'Authorization': ""
};

//封装请求方法，get和post
const request={
	get:async(url,data)=>{
		console.log("get");
		await getToken();
		return await uni.request({
						url:BASE_URL+url,
						method:"GET",
						timeout:"15000",
						data:data,
						header
					});
	},
	post:async(url,data)=>{
		await getToken();
		return await uni.request({
						url:BASE_URL+url,
						method:"POST",
						timeout:"15000",
						data:data,
						header
					});
	},
};

//定义全局拦截器，拦截request请求---参数（api，拦截器参数）
uni.addInterceptor("request",{
	invoke: (e) => {
		const path=e.url.substring(BASE_URL.length);
		console.log("path",path);
		if(white_list.includes(path)||path.startsWith("/driver/captcha")){
			return ;
		}
		//检查token
		if(isUserInfoEmpty()){
			//如果信息为空，强迫你去登录，不管你本地存储了
			loginOut();
			return Promise.reject(new Error(""));
		}
	},
	fail: (e) => {
		uni.showToast({
			title:"请求错误,错误码:"+e.statusCode,
			icon:"none"
		})
	},
	success: (e) => {
		
		const data=e.data;
		console.log(data);
		if(data.code!=200){
			uni.showToast({
				title:data.msg||"未知错误",
				icon:"none"
			})
			if(data.code==401){
				uni.reLaunch({
					url:"/pages/login/login"
				})
				uni.removeStorage({
					key:"token",
				})
				uni.removeStorage({
					key:"userInfo",
				})
			}
			return Promise.reject(new Error(data.msg||"业务错误"));
			
		}
		return data;
	},
	complete: (e) => {
	}
})



export default request;