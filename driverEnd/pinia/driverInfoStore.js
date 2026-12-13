import {defineStore} from "pinia";
import {reactive, ref} from "vue";
export const driverInfoStore=defineStore("driverInfo",()=>{
	const driverInfo=reactive({
		"id": null,
		"account": "登录后显示",
		"userName": "未登录",
		"phoneNumber": "登录后显示",
		"image": "data:image/jpeg;base64,/9j/4AAQSkZJRgABAQAAAQABAAD/2wCEABsbGxscGx4hIR4qLSgtKj04MzM4PV1CR0JHQl2NWGdYWGdYjX2Xe3N7l33gsJycsOD/2c7Z//////////////8BGxsbGxwbHiEhHiotKC0qPTgzMzg9XUJHQkdCXY1YZ1hYZ1iNfZd7c3uXfeCwnJyw4P/Zztn////////////////CABEIAIAAbgMBIgACEQEDEQH/xAAZAAEAAwEBAAAAAAAAAAAAAAAAAQIDBAX/2gAIAQEAAAAA98AAAABEkJAilrMtJApTLeuXRMyMLQCL6IY62BnXYjDZS7PWlNyMNcdNIym9NiMNyk2VpsRhrYFabEYlUk62EMspvl1pA5ckx13kFeOBt0gZcoW7Ev/EABUBAQEAAAAAAAAAAAAAAAAAAAAB/9oACgICEAMQAAAApAAAAAUQAAAAAAAAAAAA/8QAJxAAAgEDAwIHAQEAAAAAAAAAAAECAxExEiAhEEETIjBCUWFiUlD/2gAIAQEAAT8A/wA6VRRItS6yqpOxf0NcPkk6b7ilpZ4sXlk6itwyCjmTPEp/IpxeN13ObSNCfY0fk0fRp/Jo+jR9Gj8jjZcEJalsfCKeZMW3Bc7yKXfY8Mp5kRwSlGORVYvAictKI1ovImmf0Ue+x4ZSzMs3CyPBk8sjBR6Oz4ZKjEhCSPkpZex4ZSzIWOjXwWn8i1df6KWXsZT4lMTsuS8RuInFGqJeJeJx5ikndvZYlFp3Q59tA5pe0VRS9p4iWYjn30iqKXtNfbQcyVrEVZJbrFThFNpMqWckTktPBCVmWWS3oVZea3Ru5fpTd16EuItjd3cWyjKz9CrJqO6DtIWz/8QAFBEBAAAAAAAAAAAAAAAAAAAAUP/aAAgBAgEBPwBj/8QAFBEBAAAAAAAAAAAAAAAAAAAAUP/aAAgBAwEBPwBj/9k="		
		// "organName":"登录后显示"
	});
	//不能重新赋值
	const setInfo=(info)=>{
		console.log("setInfo executed!",info);
		// courierInfo=info;
		driverInfo.id=info.id;
		driverInfo.account=info.account;
		driverInfo.userName=info.name;
		driverInfo.phoneNumber=info.phone;
		driverInfo.image=info.image;
	}
	const getInfo=async ()=>{
		const storage=await uni.getStorage({key:'userInfo'});
		const token=await uni.getStorage({key:'token'});
		
		if(storage==null||token==null){
			uni.showToast({
			  title: '登录过期,请重新登录',
			  icon: 'fail'
			});
			loginOut();
		}
		const userInfo= JSON.parse(storage.data);
		setInfo(userInfo);
	}
	const isUserInfoEmpty=()=>{
	  return driverInfo.id==null;
	}
	const loginOut=()=>{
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
	return {driverInfo,setInfo,getInfo,isUserInfoEmpty,loginOut};
})