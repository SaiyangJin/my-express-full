#nginx服务器，生产级运行前端资源
from docker.xuanyuan.run/library/nginx:1.27.5
#把conf和dist/拷贝到容器内部
#COPY指令，第一个参数是相对于构建上下文的哦
copy my-express-manager-end/dist /usr/share/nginx/html/
copy my-express-manager-end/nginx.conf /etc/nginx/conf.d/default.conf
#暴露端口即可
expose 80