FROM amazoncorretto:25.0.5-alpine3.23 AS builder
WORKDIR /work
ARG JAR_FILE=target/order-1.0.jar
COPY ${JAR_FILE} application.jar
RUN java -Djarmode=tools -jar application.jar extract --layers --destination out

FROM amazoncorretto:25.0.5-alpine3.23
WORKDIR /app
RUN apk add --no-cache curl
COPY --from=builder /work/out/dependencies/ ./
COPY --from=builder /work/out/snapshot-dependencies/ ./
COPY --from=builder /work/out/spring-boot-loader/ ./
COPY --from=builder /work/out/application/ ./
ENTRYPOINT ["sh", "-c", "java ${JAVA_OPTS} -jar application.jar"]
EXPOSE 8081