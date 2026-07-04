<script>

	export default {
		onLaunch: function() {
			console.log('App Launch')
		},
		onShow: function() {
			console.log('App Show')
		},
		onHide: function() {
			console.log('App Hide')
		}
	}
	//启动就加载用户数据。只加载一次

	// onBeforeMount(()=>{
	// 	console.log("onbeforeMounted")
	// 	getInfo();
	// })
</script>

<style>
	@import "static/iconfont/iconfont.css";
	/*每个页面公共css */
	*{
		margin:0;
		padding: 0;
	}
</style>
