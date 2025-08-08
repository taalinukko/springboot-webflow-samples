Spring Web Flow Samples
=======================

This is the official samples repository for the [Spring Web Flow](https://github.com/SpringSource/spring-webflow) project.

You can now run each sample under Spring Boot or build a WAR:

- Run with Spring Boot (embedded Tomcat):
  - booking-mvc: `mvn -pl booking-mvc spring-boot:run`
  - booking-faces: `mvn -pl booking-faces spring-boot:run`
  - primefaces-showcase: `mvn -pl primefaces-showcase spring-boot:run`
- Or build a WAR: `mvn -DskipTests package`
- Legacy Jetty plugin is still configured and can be used, but Spring Boot is the recommended way.

