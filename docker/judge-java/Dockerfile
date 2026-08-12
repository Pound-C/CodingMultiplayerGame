FROM eclipse-temurin:21-jdk-alpine

RUN adduser -D -u 10001 judge
COPY run.sh /run.sh
RUN chmod +x /run.sh

USER judge
WORKDIR /box

ENTRYPOINT ["/run.sh"]
