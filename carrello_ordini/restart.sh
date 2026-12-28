#ferma maven
kill $(lsof -ti:8080)
#esegue maven
./mvnw -U spring-boot:run&
