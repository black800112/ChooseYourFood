# 後端的 Docker 設定:告訴 Render 怎麼「打包」和「啟動」Spring Boot 後端。
# 分成兩個階段:
#   第 1 階段(build):用有 JDK 的環境,把程式編譯、打包成一個 .jar 檔
#   第 2 階段(run):只用有 JRE 的精簡環境來執行 .jar,最後的映像檔比較小、啟動比較快

# ---------- 第 1 階段:打包 ----------
FROM eclipse-temurin:21-jdk AS build
WORKDIR /app

# 先只複製 Maven 相關檔案,下載套件。
# 這樣只改程式碼(src)時,下載套件這一步可以沿用上次的結果,不用每次重新下載
COPY mvnw pom.xml ./
COPY .mvn .mvn
RUN chmod +x mvnw && ./mvnw -q dependency:go-offline

# 再複製程式碼並打包。-DskipTests:打包時不跑測試
# (DemoApplicationTests 要連資料庫,打包的環境裡沒有資料庫)
COPY src src
RUN ./mvnw -q package -DskipTests

# ---------- 第 2 階段:執行 ----------
FROM eclipse-temurin:21-jre
WORKDIR /app

# 只從第 1 階段拿打包好的 .jar,原始碼和 Maven 都不會放進最後的映像檔
COPY --from=build /app/target/*.jar app.jar

# Render 免費方案只有 512MB 記憶體:讓 Java 最多用 75%,避免用太多被強制關掉
ENV JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=75"

# 說明後端用的埠號(實際埠號由 Render 的 PORT 環境變數決定,見 application.properties)
EXPOSE 8080

CMD ["java", "-jar", "app.jar"]
