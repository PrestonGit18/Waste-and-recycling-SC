# Community Waste and Recycling Manager

Part 5 implementation for CSC61204. The application follows MVC and uses the
Builder Pattern for pickup requests and the Strategy Pattern for reward points.

## Run

```bash
mvn clean test
mvn compile
```

Run `com.communitywaste.Application` from IntelliJ IDEA or VS Code.

## Part 5 evidence to collect

Capture screenshots of the following states for the report:

1. The pickup request form.
2. A successful address lookup and reward-point confirmation.
3. An invalid or unavailable address message.
4. Empty-field validation.

The five system integration cases are documented in Section 5.3 of the report.

The application uses Java Swing for the GUI and the OpenStreetMap Nominatim API for address lookup. The API request includes a User-Agent as required for public Nominatim usage.
