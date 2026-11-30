FROM eclipse-temurin:27-jdk
WORKDIR /app
COPY src/InvoiceServer.java ./src/InvoiceServer.java
COPY web/index.html ./web/index.html
RUN javac -encoding UTF-8 -d out src/InvoiceServer.java
ENV PORT=10000
ENV BIND_ADDRESS=0.0.0.0
EXPOSE 10000
USER 10001:10001
STOPSIGNAL SIGTERM
CMD ["java", "-cp", "out", "InvoiceServer"]
