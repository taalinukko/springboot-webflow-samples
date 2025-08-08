Spring Web Flow Samples — Development Guidelines

Audience: Advanced contributors familiar with Maven, Java 17, Spring (MVC/WebFlow/JSF), and webapp packaging.

1. Build and Configuration
- Toolchain and Java:
  - Primary toolchain: Maven 3.8+ (3.9.x tested), JDK 17.
  - All modules compile with source/target 17.
- Multi-module layout:
  - Parent: spring-webflow-samples (pom packaging)
  - Modules: booking-mvc (WAR), booking-faces (WAR), primefaces-showcase (WAR).
- Repositories/BOMs:
  - Spring Snapshot/Milestone repos are configured in parent pom to resolve org.springframework.webflow:3.0.1-SNAPSHOT, etc.
  - Spring Boot BOM (spring-boot-dependencies 3.3.x) is imported in the parent POM to manage versions for Boot-compatible dependencies.
- Build commands (at repository root unless noted):
  - Full build with tests: mvn clean verify
  - Full build without tests: mvn -DskipTests package
  - Build a single module: mvn -pl booking-mvc -am package
  - Effective POM (for debugging): mvn -pl booking-faces help:effective-pom
- Running the webapps:
  - Preferred (Spring Boot, embedded Tomcat):
    - booking-mvc: mvn -pl booking-mvc spring-boot:run
    - booking-faces: mvn -pl booking-faces spring-boot:run
    - primefaces-showcase: mvn -pl primefaces-showcase spring-boot:run
  - Alternative (Jetty 11 plugin, Servlet 6):
    - booking-mvc: mvn -pl booking-mvc jetty:run  → http://localhost:8080/booking-mvc
    - booking-faces: mvn -pl booking-faces jetty:run  → http://localhost:8080/booking-faces
    - primefaces-showcase: mvn -pl primefaces-showcase jetty:run  → http://localhost:8080/primefaces-showcase
  - Context path is set to /${project.artifactId} in each module’s jetty-maven-plugin config.
- App servers:
  - Artifacts are standard WARs and also runnable as Spring Boot apps with embedded Tomcat. Any Servlet 6.0 compatible container should work for WAR deployment (Jetty 11 remains available via the plugin for dev).
- JSF implementations:
  - booking-faces and primefaces-showcase default to Mojarra (org.glassfish:jakarta.faces). MyFaces dependency is present but commented; if switching, you may need to adjust any JSF bootstrap/initializer as hinted in comments (e.g., a DispatcherServletInitializer for MyFaces).

2. Testing
- Frameworks and conventions:
  - JUnit 4.13.2 (JUnit 3-style tests are also used via Web Flow’s AbstractXmlFlowExecutionTests).
  - Surefire 2.22.2 (booking-* modules) is configured to include classes matching **/*Tests.java. Keep this suffix when adding new tests.
  - Spring Test is available on test classpath in booking-* modules.
- Existing tests (verified running):
  - booking-mvc: org.springframework.webflow.samples.booking.BookingFlowExecutionTests (3 tests).
  - booking-faces: BookingFlowExecutionTests (3) and MainFlowExecutionTests (4).
  - primefaces-showcase: no tests currently.
- Running tests:
  - All modules: mvn test
  - One module only: mvn -pl booking-faces test
  - One test class: mvn -pl booking-mvc -Dtest=BookingFlowExecutionTests test
  - One test method: mvn -pl booking-mvc -Dtest=BookingFlowExecutionTests#testReviewBooking_Confirm test
- Flow tests specifics:
  - Tests extend AbstractXmlFlowExecutionTests and point to flow XML under src/main/webapp/WEB-INF/...
  - MockExternalContext is used to simulate user and events; FacesConversionService is set where JSF conversions are needed.
- Adding a new test (example used and verified during this documentation):
  - Create a class under src/test/java with a name ending in Tests and package consistent with the module.
  - Minimal example for booking-mvc (JUnit 4):
    package org.springframework.webflow.samples.booking;
    
    import org.junit.Test;
    import static org.junit.Assert.*;
    
    public class SampleSmokeTests {
        @Test
        public void trivialAssertionHolds() {
            assertTrue(true);
        }
    }
  - Run just this test: mvn -pl booking-mvc -Dtest=SampleSmokeTests test
  - Notes:
    - booking-* surefire explicitly sets junitArtifactName=junit:junit. Keep tests on JUnit 4 unless you refactor plugin/deps for JUnit 5.
    - Test discovery relies on the *Tests suffix; otherwise, include patterns must be updated.

3. Additional Development Notes
- Code style and language level:
  - Java 17 for all modules; prefer records/sealed types judiciously. All modules target 17.
- Logging:
  - Log4j 2.x is used with bridges for SLF4J and JUL. Prefer org.slf4j.Logger in new code; it routes via log4j-slf4j-impl.
- Persistence and DB:
  - HSQLDB is a runtime dependency for samples; no external DB is required to start apps.
- Validation:
  - Hibernate Validator 8 (Jakarta Validation) is used; annotate beans with jakarta.validation constraints.
- JSF and CDI:
  - CDI API is present with weld-servlet-shaded at runtime for CDI in JSF flows; be mindful of scopes when adding new JSF backing beans.
- Spring Web Flow SNAPSHOT:
  - Parent pom includes Spring Snapshot/Milestone repos. Builds require network access to https://repo.spring.io.
- Packaging:
  - WARs are produced per module, and each module is runnable as a Spring Boot application using embedded Tomcat. Legacy servlet container deployment remains supported.
- Common pitfalls:
  - Java version mismatches: Ensure JAVA_HOME points to JDK 17 when working on booking-*.
  - Test naming: If your test class doesn’t end with Tests, it will be skipped by current surefire include patterns.
  - JSF impl switch: If switching from Mojarra to MyFaces, update both dependencies and any initializer code paths referenced in comments.

4. Reproducibility Notes (what we verified while writing this)
- mvn test at repo root passes all existing tests in booking-mvc and booking-faces; primefaces-showcase has no tests.
- Added SampleSmokeTests to booking-mvc, ran it with mvn -pl booking-mvc -Dtest=SampleSmokeTests test (passed), then removed the file to leave the repository clean.

5. Quick Commands Reference
- Build all: mvn clean verify
- Run with Spring Boot:
  - booking-mvc: mvn -pl booking-mvc spring-boot:run
  - booking-faces: mvn -pl booking-faces spring-boot:run
  - primefaces-showcase: mvn -pl primefaces-showcase spring-boot:run
- Run with Jetty (alternative):
  - booking-mvc: mvn -pl booking-mvc jetty:run  # http://localhost:8080/booking-mvc
  - booking-faces: mvn -pl booking-faces jetty:run  # http://localhost:8080/booking-faces
  - primefaces-showcase: mvn -pl primefaces-showcase jetty:run  # http://localhost:8080/primefaces-showcase
- Run tests:
  - All: mvn test
  - Module: mvn -pl booking-faces test
  - Single test: mvn -pl booking-mvc -Dtest=BookingFlowExecutionTests test
  - Single method: mvn -pl booking-mvc -Dtest=BookingFlowExecutionTests#testReviewBooking_Confirm test
