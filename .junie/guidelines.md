Spring Web Flow Samples — Development Guidelines

Audience: Advanced contributors familiar with Maven, Java 17, Spring (MVC/WebFlow/JSF), and webapp packaging.

1. Build and Configuration
- Toolchain and Java:
  - Primary toolchain: Maven 3.8+ (3.9.x tested), JDK 17.
  - Modules booking-mvc and booking-faces compile with source/target 17.
  - Module primefaces-showcase compiles with source/target 1.8 via maven-compiler-plugin; building with JDK 17 is fine.
- Multi-module layout:
  - Parent: spring-webflow-samples (pom packaging)
  - Modules: booking-mvc (WAR), booking-faces (WAR), primefaces-showcase (WAR).
- Repositories/BOMs:
  - Spring Snapshot/Milestone repos are configured in parent pom to resolve org.springframework.webflow:3.0.1-SNAPSHOT, etc.
- Build commands (at repository root unless noted):
  - Full build with tests: mvn clean verify
  - Full build without tests: mvn -DskipTests package
  - Build a single module: mvn -pl booking-mvc -am package
  - Effective POM (for debugging): mvn -pl booking-faces help:effective-pom
- Running the webapps with Jetty 11 (Servlet 6):
  - booking-mvc: mvn -pl booking-mvc jetty:run  → http://localhost:8080/booking-mvc
  - booking-faces: mvn -pl booking-faces jetty:run  → http://localhost:8080/booking-faces
  - primefaces-showcase: mvn -pl primefaces-showcase jetty:run  → http://localhost:8080/primefaces-showcase
  - Context path is set to /${project.artifactId} in each module’s jetty-maven-plugin config.
- App servers:
  - Artifacts are standard WARs. Any Servlet 6.0 compatible container should work (Jetty 11 used in dev via plugin).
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
  - Java 17 for booking-* modules; prefer records/sealed types only if module target remains at 17. primefaces-showcase targets 1.8 language level for now—avoid Java 9+ APIs in that module unless you raise its compiler config.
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
  - WARs are produced per module. If integrating with Spring Boot, packaging and servlet container setup will need rework (not in scope for current samples).
- Common pitfalls:
  - Java version mismatches: Ensure JAVA_HOME points to JDK 17 when working on booking-*.
  - Test naming: If your test class doesn’t end with Tests, it will be skipped by current surefire include patterns.
  - JSF impl switch: If switching from Mojarra to MyFaces, update both dependencies and any initializer code paths referenced in comments.

4. Reproducibility Notes (what we verified while writing this)
- mvn test at repo root passes all existing tests in booking-mvc and booking-faces; primefaces-showcase has no tests.
- Added SampleSmokeTests to booking-mvc, ran it with mvn -pl booking-mvc -Dtest=SampleSmokeTests test (passed), then removed the file to leave the repository clean.

5. Quick Commands Reference
- Build all: mvn clean verify
- Run MVC app: mvn -pl booking-mvc jetty:run  # http://localhost:8080/booking-mvc
- Run JSF app: mvn -pl booking-faces jetty:run  # http://localhost:8080/booking-faces
- Run Showcase: mvn -pl primefaces-showcase jetty:run  # http://localhost:8080/primefaces-showcase
- Run tests:
  - All: mvn test
  - Module: mvn -pl booking-faces test
  - Single test: mvn -pl booking-mvc -Dtest=BookingFlowExecutionTests test
  - Single method: mvn -pl booking-mvc -Dtest=BookingFlowExecutionTests#testReviewBooking_Confirm test
