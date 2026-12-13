##1，先下载编译需要的maven+jdk镜像(jdk包含编译器，这边用完就扔，不然体积过大)
#FROM docker.xuanyuan.run/library/maven:3.9-eclipse-temurin-17-alpine AS build
##（起个别名叫 build）用完就扔
##2，工作目录，开始编辑出jar包
#WORKDIR /app
##2.1把整个项目都复制到/app上。
#COPY . .
##2.2定义参数，后面传入
#ARG MODULE
##2.3编译jar包(pl只构建指定模块防止全构建，am就是编译依赖的模块，-T 1C就是让CPU并行加速构建)
##注意，pl要求相对路径，这边不书写/就代表是相对
#RUN #mvn package -pl ${MODULE} -am -DskipTests -T 1C
#
#
##3，下载轻量jre，用于java应用运行（运行不需要jdk）
#FROM docker.xuanyuan.run/library/eclipse-temurin:17.0.20_8-jre-ubi10-minimal
##4，开始启动java应用
#
#ARG MODULE
##这边防止module失效，所以用ARG再次定义一下
#
##4.1把jar包拿过程
#COPY --from=build /app/${MODULE}/target/*.jar /app.jar
##4.2暴露端口开始运行
#EXPOSE 8080
#ENTRYPOINT ["java", "-jar", "/app.jar"]

FROM docker.xuanyuan.run/library/eclipse-temurin:17.0.20_8-jre-ubi10-minimal
ARG MODULE
WORKDIR /app
#copy是从构建上下文拷贝的，前面的永远是相对路径，而这边的app.jar，如果写了/就是绝对路径，如果没写/就是相对路径，这边是绝对
COPY ${MODULE}/target/*.jar /app.jar
EXPOSE 8080
#ENTRYPOINT ["java", "-jar", "/app.jar"]
ENTRYPOINT ["sh","-c","exec java $JAVA_OPTS -jar /app.jar"]