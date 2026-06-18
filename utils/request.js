// const res=await uni.request({
// 				url:BASE_URL+"/login",
// 				method:"POST",
// 				timeout:"3000",
// 				data:loginForm
// 			});

const BASE_URL="http://localhost:8080";




//接下来是获取token方法 
const getToken=async()=>{
	const token=await uni.getStorage("token");
	return token?token:"";
};
//获取header
const header={
	'content-type':'application-json',
	'Authorization': ""
};

//封装请求方法，get和post
const request={
	get:async(url,data)=>{
		header.Authorization=getToken();
		return await uni.request({
						url:BASE_URL+url,
						method:"GET",
						timeout:"3000",
						data:data,
						header
					});
	},
	post:async(url,data)=>{
		header.Authorization=getToken();
		return await uni.request({
						url:BASE_URL+url,
						method:"POST",
						timeout:"3000",
						data:data
					});
	},
};

//定义全局拦截器，拦截request请求---参数（api，拦截器参数）
uni.addInterceptor("request",{
	fail: (e) => {
		// {
		//     "data": {
		//         "timestamp": "2026-06-18T08:59:54.297+00:00",
		//         "status": 404,
		//         "error": "Not Found",
		//         "path": "/login"
		//     },
		//     "statusCode": 404,
		//     "header": {
		//         "content-type": "application/json"
		//     },
		//     "cookies": [],
		//     "errMsg": "request:ok"
		// }
		uni.showToast({
			title:"请求错误,错误码:"+e.statusCode,
			icon:"none"
		})
	},
	success: (e) => {
		const data=e.data;
		// {
		//     "code": 1001,
		//     "msg": "账号或密码错误！",
		//     "data": null
		// }
		// console.log("data的数据是",data,"data的status是",data.status);
		if(data.code!=200){
			uni.showToast({
				title:data.msg||"未知错误",
				icon:"none"
			})
			Promise.reject(new Error(data.msg||"业务错误"));
		}
		return data;
	},
	complete: (e) => {
	}
})



export default request;