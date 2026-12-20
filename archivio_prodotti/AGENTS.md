# Repository Guidelines

## Project Structure & Module Organization

This repository is a small Jakarta EE web application packaged as a WAR for Apache Tomcat 10.1.

- `src/main/java/it/fufitech/`: Java servlets and application code.
- `src/main/webapp/WEB-INF/`: deployment configuration and JSP views.
- `src/main/webapp/static/`: browser assets, including CSS.
- `src/main/webapp/WEB-INF/web.xml`: servlet/web deployment configuration.
- `target/`: generated Maven build output; do not edit it manually.
- `start.sh`, `stop.sh`, and `restart.sh`: Docker-based local lifecycle scripts.

There is currently no dedicated test source tree; add tests under `src/test/java/` when introducing testable business logic.

## Build, Test, and Development Commands

Run commands from the repository root:

```bash
mvn package -DskipTests  # Build target/app.war
mvn test                 # Compile and run tests
./start.sh               # Build/start the local Docker deployment
./stop.sh                # Stop the deployment
./restart.sh             # Restart the deployment
```

The application is exposed at `http://localhost:8081/` when started through Docker. Java source and target compatibility is Java 17.

## Coding Style & Naming Conventions

Use four-space indentation for Java, JSP, and XML. Keep Java packages lowercase (`it.fufitech`) and use PascalCase for classes, camelCase for methods and variables, and descriptive lowercase kebab-case or existing names for static assets. Preserve UTF-8 encoding and the existing JSP/CSS structure. Keep presentation changes in JSP/CSS and server behavior in Java servlets; avoid editing generated files in `target/`.

## Testing Guidelines

Use Maven’s standard test lifecycle with `mvn test`. Name Java test classes with the `*Test` suffix and place them under `src/test/java/`. For UI or servlet changes, manually verify the relevant route in the running Tomcat container and include the observed behavior in the pull request.

## Commit & Pull Request Guidelines

Existing commits are short, lowercase descriptions (for example, `aggiunto foglio di stile e template`). Follow that concise style, preferably using an imperative description and keeping one logical change per commit.

Pull requests should explain the change, identify affected routes or files, include test/build commands run, and provide screenshots for visible UI changes. Mention configuration or deployment impacts explicitly.

## Security & Configuration Tips

Do not commit credentials, local secrets, or generated deployment artifacts. Keep container and application configuration reviewable, and validate user input at servlet boundaries before using it in persistence or responses.
