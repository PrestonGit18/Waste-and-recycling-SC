# Community Waste and Recycling Manager — Part 5

Part 5 integrates the existing Part 4 waste and recycling application with an external address lookup. The integrated implementation is in the `my.subangjaya.recycling` package. The old `com.communitywaste` implementation has been removed so the repository has one clear Part 5 version.

## Run and test

Open a terminal in this folder (`Part5-Jivesh/community-waste-manager`) and run:

```bash
mvn clean test
```

To launch the application from the terminal:

```bash
mvn exec:java
```

The Maven exec configuration launches `my.subangjaya.recycling.Part5Application`. You can also open this folder in VS Code or IntelliJ IDEA, wait for Maven dependencies to load, then run that class.

## Part 5 integration

The Part 4 application remains the base of the project. Part 5 connects its waste and recycling workflow to the OpenStreetMap Nominatim search API. The integration parses the JSON response, handles successful and unsuccessful HTTP responses, and gives a user-friendly message if the address is not found or the service is unavailable.

- API: OpenStreetMap Nominatim Search API
- Endpoint: `https://nominatim.openstreetmap.org/search`
- Request: `GET /search?q=<encoded address>&format=json&limit=1`
- Success response: read the first result's `display_name` value.
- Error or unavailable API: show a clear message and keep the application usable.

## Internal integration tests

Run `mvn clean test` to execute the Part 4 and Part 5 test suites. The Part 5 integration tests cover:

1. A valid request with a successful JSON response.
2. Invalid input validation.
3. An API `404` response.
4. An API `500` response.
5. Graceful handling when the API is unavailable.

The Part 5 integration test is located under `src/test/java/my/subangjaya/recycling/Part5IntegrationTest.java`.

## Evidence to capture for the report

After running the application, capture the relevant screens and results for the report, including the normal workflow, successful address lookup, invalid or unavailable address handling, and required empty-field validation. Include the test results from `mvn clean test` as internal testing evidence.
