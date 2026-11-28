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

## Section 5 evidence

### 5.1 GUI and MVC

The GUI has three distinct Swing screens, which can be captured as screenshots:

1. **Dashboard screen (View):** `PickupRequestView` home screen shows the application title, current reward points, latest request status, and the **Create Pickup Request** button.
2. **Pickup request form screen (View):** `PickupRequestView` form collects resident name, address, waste type, and pickup date.
3. **Result screen (View):** `PickupRequestView` result screen displays either the verified address and points or a friendly validation/API message.

The MVC classes are:

- **Model:** `PickupRequest` and `MaterialType` store and validate request data.
- **View:** `PickupRequestView` renders the three screens and exposes user input/output methods.
- **Controller:** `PickupRequestController` reads the form, validates and builds the model, calls the API service, calculates points, and updates the result/dashboard.

Input validation is performed in two places. The controller parses the pickup date and waste type, while `PickupRequest.Builder` rejects blank resident names, blank addresses, missing waste types, and missing dates. Invalid input is shown in the result screen using a plain-language message; no Java stack trace is displayed.

Primary use case trace: the resident selects **Create Pickup Request**, enters the four fields, and clicks **Submit Pickup Request**. The controller validates the values and builds `PickupRequest`, calls `NominatimService.lookup(address)`, parses the JSON `display_name`, calculates reward points using `DefaultRewardStrategy`, and sends the final status to `PickupRequestView`. The view displays the result screen, and the dashboard retains the points and latest verification status when the user returns home.

### 5.2 External API

- **API:** OpenStreetMap Nominatim Search API
- **Endpoint:** `https://nominatim.openstreetmap.org/search`
- **Request:** `GET /search?q=<encoded address>&format=json&limit=1`
- **JSON parsing:** Gson parses the JSON array. The first object’s `display_name` field is read and displayed as the verified location.

Response handling is deliberately user-friendly:

| Response | Application behaviour |
|---|---|
| 2xx | Parse `display_name`, show “address verified”, and show earned points. |
| 404 | Show “Address not found. Please check the address and try again.” |
| 500 | Treat the service as temporarily unavailable; save the request result locally in the current session and show a pending-verification message. |
| Network timeout/unavailable API | Use the same graceful fallback; no exception or stack trace is shown. |

The service has connection and request timeouts, sends `Accept: application/json`, and catches I/O, interruption, and malformed-response errors. The `LookupResult` retains the HTTP status code and provides `userMessage()` for safe display. If verification is unavailable, the dashboard keeps the last earned points and states that address verification is pending.

### 5.3 System integration testing — Template 1

The automated cases are in `src/test/java/com/communitywaste/service/SystemIntegrationTest.java` and cover the five required categories:

| ID | Category | Test case | Expected result |
|---|---|---|---|
| IT-01 | Successful integration | Valid pickup request with a 2xx JSON response | `display_name` is parsed and displayed; HTTP status is 200. |
| IT-02 | Input validation | Resident name is blank | Model rejects the request with a friendly validation message. |
| IT-03 | Not found response | API returns 404 | User sees an address-not-found message; no stack trace. |
| IT-04 | Server error response | API returns 500 | User sees a temporary-unavailability message; no stack trace. |
| IT-05 | Graceful degradation | API is unavailable | Request remains usable, reward points are calculated, and verification is marked pending. |

Run all evidence tests with:

```bash
mvn clean test
```
