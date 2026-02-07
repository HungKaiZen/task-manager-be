1. Prerequisite
   Cài đặt JDK 17+ nếu chưa thì cài đặt JDK
   Install Maven 3.5+ nếu chưa thì cài đặt Maven
   Install IntelliJ nếu chưa thì cài đặt IntelliJ
   Install Docker nếu chưa thì cài đặt Docker
2. Technical Stacks
   Java 17
   Maven 3.5+
   Spring Boot 3.4.4
   Spring Data Validation
   Spring Data JPA
   Postgres/MySQL (optional)
   Lombok
   DevTools
   Docker
   Docker compose
   …
3. Build & Run Application
    - Run in intellij
      – Run application bởi mvnw tại folder backend-service
      $ ./mvnw spring-boot:run
    - Run application bởi docker
      $ mvn clean install -P dev
      $ docker build -t backend-service:latest .
      $ docker run -it -p 8080:8080 --name backend-service backend-service:latest
4. Test
   – Check health với cURL
   curl --location 'http://localhost:8080/actuator/health'

   -- Response --
   {
       "status": "UP"
   }

   – Truy cập Backend service để test các API







// to do list
// refactor flow login, luu jti vao database
// refactor flow trusted device
//    - them filed device hash vao table : cung mot user nhung co nhieu device -> khong biet code cua device nao de xoa
//    - truoc khi tao mot verification code moi thi xoa code cu theo user va device hash
// refactor flow verify email: ten function chua dung, chua dat dung cho
// refactor re send email
