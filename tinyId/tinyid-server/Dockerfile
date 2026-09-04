#//基础环境
#FROM docker.xuanyuan.run/library/eclipse-temurin:17.0.20_8-jre-ubi10-minimal
FROM docker.xuanyuan.run/library/eclipse-temurin:8-jre-ubi10-minimal

#//工作目录
WORKDIR /app

#作者和描述
LABEL maintainer="computer114514"
LABEL description="tinyid-server"

#//把程序放到容器里面
copy target/tinyid-server-0.1.0-SNAPSHOT.jar app.jar

#暴露的端口
EXPOSE 9999

#启动命令
ENTRYPOINT ["java", "-jar" ,"app.jar"]