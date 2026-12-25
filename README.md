# wonderLink

A small group trip planner built with Java, Spring Boot and JSP. Create or join trips, plan activities and split estimated expenses.

## Run locally

With JDK 17 or newer, run `./mvnw spring-boot:run` (Windows `mvnw.cmd spring-boot:run`). Open [localhost:8081](http://localhost:8081) and create an account.

Trips are saved in a local H2 database under `data/`. To use a separate MySQL database, set `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME` and `SPRING_DATASOURCE_PASSWORD` in your environment.

Run the tests with `./mvnw test`.
