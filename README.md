# Weather On The Way

**Course:** CS 2043 — Fall 2026  
**Team:** Group 4  
**Project type:** JavaFX desktop application, BlueJ-compatible (default package, plain `.java` files, no Maven/Gradle)

## 1. What the application does

Weather On The Way plans a multi-city trip and shows weather conditions for each city at the time the traveller is expected to arrive. A trip has a start city, a destination city, intermediate stops, travel duration, time-zone change, and a variability percentage used when calculating arrival-time ranges.

## 2. Approved design — source of truth

The implementation must follow **`FinalClassDiagram.pdf`** (the approved final class diagram).

`Subm4_solution.pdf` and `MarkingSchemaSubm4CS2043_group4.docx` are background/reference only. Do **not** reintroduce classes or operations from the older submission, such as:

- `Traveller`
- `EnvCanConnector` / `WeatherNetworkConnector`
- `WebsiteConnector`
- `UI → Trip` or `UI → ForecastPlan` direct calls
- the older `addCity(...)` and `addOrigin(...)` methods
- the older `addStop(cityName, duration)` method, **except** for the temporary dummy wiring documented in section 6

Weather access goes through **`WeatherService`** only.

## 3. Architecture rule

```text
JavaFX UI  ->  Coordinator  ->  Trip / Schedule / City / RouteSegment / ForecastPlan / WeatherService
```

- The UI talks **only** to `Coordinator`.
- `Coordinator` is the single entry point and redirects calls to the correct objects.
- The UI must not create or call `Trip`, `City`, `Schedule`, `RouteSegment`, `ForecastPlan`, or `WeatherService` directly.
- Domain classes do not know about JavaFX.

## 4. Approved class contract

Signatures below are reproduced from `FinalClassDiagram.pdf`. Where the diagram gives no return type or parameter type, the type is **not specified by the diagram** and must be agreed with the class owner before implementation.

### Coordinator

| Member | Notes |
|---|---|
| `+initTrip(startCity, destCity)` | No return type shown |
| `+saveTrip(Trip, tripName)` | Listed twice in the diagram — implement it once |
| `+getTrip(tripName): Trip` | Returns a `Trip` |

### Trip

| Member | Notes |
|---|---|
| `-tripName: String` | |
| `-startCity: City` | |
| `-destCity: City` | |
| `-schedule: Schedule` | |
| `+specifyTrip(start, dest)` | Parameter types not shown |
| `+setTravelDetails(duration, timeZoneDiff)` | Parameter types not shown |
| `+addIntermediateCity(cityName)` | No `stopDuration` parameter |
| `+calculateArrivalTimes(variablity)` | Spelling follows the diagram |

### Schedule

| Member | Notes |
|---|---|
| `-travelDuration: int` | |
| `-tZDiff: int` | |
| `+setTravelDuration(duration)` | |
| `+setTimeZoneChange(timeZoneDiff)` | |

### RouteSegment

| Member | Notes |
|---|---|
| `-city: City` | |
| `-stopDuration: int` | No setter or constructor is shown in the diagram |

### City

| Member | Notes |
|---|---|
| `-cityName: String` | |
| `-isValid: boolean` | |
| `+validateCity(name): boolean` | |

### ForecastPlan

| Member | Notes |
|---|---|
| `-startDate: Date` | |
| `-startTime: Time` | |
| `variabilitiyPercentage: float` | Visibility is missing in the diagram; spelling follows the diagram |
| `+generate(Trip, startDate, startTime, variability)` | |

### WeatherService

| Member | Notes |
|---|---|
| `-envCanadaAPI: String` | |
| `-weatherNetworkAPI: String` | |
| `+getForecast(city, timeRange): ForecastData` | |

## 5. Scope owned by this branch

This work covers:

1. The initial JavaFX application window.
2. The trip-creation UI.
3. The add-stops UI.

Other owners are responsible for the forecast plan, weather service, arrival-time calculation, persistence/loading, and the complete domain logic.

## 6. UI screens and Coordinator calls

### Initial window

- Create one `Coordinator` instance for the UI session.
- Show the application title and the main actions.
- `New Trip` opens the trip-creation view.
- The initial window does not call domain classes.

### Trip-creation view

Implemented now:

- Start city.
- Destination city.

Both are required and passed to `Coordinator.initTrip(startCity, destCity)`.

Still planned from the approved contract and Submission 5:

- Trip name.
- Travel duration.
- Time-zone difference.
- Variability percentage.
- Save/load.

On submit, the intended full Coordinator interaction is:

```text
UI -> Coordinator.initTrip(startCity, destCity)
UI -> Coordinator.setTravelDetails(duration, timeZoneDiff)   [not in approved diagram - see section 7]
UI -> Coordinator.addIntermediateCity(cityName)              [not in approved diagram - see section 7]
UI -> Coordinator.saveTrip(trip, tripName)                   [Trip reference/name handling - see section 7]
```

### Add-stops view

Current implementation:

- Collects `City`, `Travel (h)`, and `Stop (min)`.
- Reads and validates all three user-entered values.
- Sends only the stop city and stop duration to `Coordinator.addStop(stopCity, stopMinutes)`, matching the older ADD STOP sequence `addStop(cityName, duration)`.
- Keeps the travel duration in the UI-only stop list, for example `Moncton | 1.5 h travel | 20 min stop`.
- Displays the Coordinator dummy response and an explicit note that travel duration is UI-only.

Missing Coordinator dependencies (reported, not invented):

- No `Coordinator.addIntermediateCity(cityName)` delegate for `Trip.addIntermediateCity(cityName)`.
- No `Coordinator.setTravelDetails(duration, timeZoneDiff)` delegate, so the travel duration cannot be committed.
- No approved setter/constructor for `RouteSegment.stopDuration`, so `Coordinator.addStop(...)` remains a temporary dummy.
- The older ADD CITY sequence uses `Coordinator.addCity(cityName, travelTime, tzChange)`, which is not part of the approved final diagram.

The add-stops screen must not bypass `Coordinator` and must not add these methods silently. Once the contract gaps in section 7 are approved, replace the UI-only travel duration and the temporary `addStop(...)` call with the approved Coordinator operations.

## 7. Blocking gaps in the approved diagram

The approved diagram is not sufficient to wire the add-stops and trip-detail use cases without breaking the “UI calls only Coordinator” rule. These points must be resolved with the Coordinator/domain owners and, where required, the instructor **before** writing the wiring code.

1. **No Coordinator delegates for trip editing.**  
   `Trip` has `addIntermediateCity`, `setTravelDetails`, and `calculateArrivalTimes`, but `Coordinator` exposes only `initTrip`, `saveTrip`, and `getTrip`. The UI therefore has no approved way to trigger these operations.

2. **No way to set a stop duration.**  
   `Trip.addIntermediateCity(cityName)` accepts only a city name, while `RouteSegment.stopDuration` exists but has no setter and no constructor is shown. If the add-stops screen must collect stop duration, the model needs an approved way to store it.

3. **No current-trip handle for the new-trip flow.**  
   `Coordinator.initTrip` has no return type and no `tripName` parameter. `saveTrip` needs a `Trip` object and a trip name. The UI has no approved way to obtain the `Trip` it just created.

4. **Minor diagram inconsistencies.**  
   Duplicate `saveTrip`, untyped parameters, `variablity` / `variabilitiyPercentage` spelling, and missing visibility for the variability field.

### Recommended minimal additions (requires approval)

These are **not** in `FinalClassDiagram.pdf` and must not be invented silently:

- `Coordinator.addIntermediateCity(cityName)` — pass-through to `Trip`
- `Coordinator.setTravelDetails(duration, timeZoneDiff)` — pass-through to `Trip`
- `Coordinator.calculateArrivalTimes(variability)` — pass-through to `Trip`
- `Coordinator.saveCurrentTrip(tripName)` — saves the current trip without exposing `Trip` to the UI
- A way to pass `stopDuration` into `Trip.addIntermediateCity(...)`, or an approved `RouteSegment` constructor/setter

Until these are resolved, the UI may collect and validate values in a UI-only draft object, but it must not bypass `Coordinator`.

## 8. Files

### Existing files

| File | Action |
|---|---|
| `README.md` | Updated with the approved design, scope, contract, gaps, and plan |
| `Weather-On-The-Way/README.TXT` | BlueJ project readme; keep aligned with this document |
| `Weather-On-The-Way/package.bluej` | Managed by BlueJ — do not hand-edit |

### UI files (owned by this branch)

All files live in `Weather-On-The-Way/` with **no `package` declaration**.

| File | Status | Responsibility |
|---|---|---|
| `MainApp.java` | Created | BlueJ-friendly launcher; calls `Application.launch(...)` |
| `WeatherOnTheWayApp.java` | Created | JavaFX `Application`; builds the initial window |
| `HomeView.java` | Created | Initial window; starting-city and destination forms, Create Trip action, and Add Stop form with a UI-only stop list; sends both cities to `Coordinator.initTrip(...)`, sends stop city and stop duration to `Coordinator.addStop(...)`, and keeps travel duration UI-only |
| `TripCreationView.java` | Planned | Remaining trip fields: trip name, travel details, variability |
| `AddStopsView.java` | Planned | May extract the stop form from `HomeView` later |
| `TripDraft.java` | Planned | UI-only form data holder; no domain logic |
| `StopRow.java` or equivalent | Planned | UI row model for one stop, if needed |

### Domain files (contract/dependency)

`Coordinator.java` is currently a minimal stub supporting `initTrip` and `addStop(String, int)` with dummy responses. `addStop` mirrors the older ADD STOP sequence and is explicitly temporary until the final-diagram gap is resolved. The remaining classes are owned by other team members and should not be implemented here:

- `Trip.java`
- `Schedule.java`
- `RouteSegment.java`
- `City.java`
- `ForecastPlan.java`
- `WeatherService.java`

Keep every public method limited to the approved contract.

## 9. BlueJ and JavaFX setup

- Use a JDK that includes JavaFX (for example, a full Liberica JDK build) or add the JavaFX SDK to BlueJ’s user libraries.
- Keep all classes in the default package. BlueJ does not require a `module-info.java`.
- Create `.java` files inside `Weather-On-The-Way/`; BlueJ updates `package.bluej` automatically.
- Run the application from `MainApp`. It is a small launcher around `WeatherOnTheWayApp`; this is required for non-modular JavaFX on the classpath.
- Do not add Maven, Gradle, or a `src/` directory; they are outside the BlueJ-compatible layout.

## 10. Incremental implementation plan

### Step 0 — Freeze the contract

- Confirm the section 7 gaps with the Coordinator/domain owners and instructor.
- Agree on concrete parameter and return types.
- Record the agreed changes in this README before coding.

**Done when:** every UI action has exactly one approved Coordinator call.

### Step 1 — BlueJ skeleton

- Create the seven domain class files with the approved signatures and empty/stub bodies.
- Create the JavaFX entry class and an empty initial window.

**Done when:** the project compiles in BlueJ and a blank JavaFX window opens.

### Step 2 — Initial window

- Layout: title, short description, `New Trip` button.
- Create the single `Coordinator` instance.
- Wire `New Trip` to open `TripCreationView`.
- Add window-close behaviour.

**Done when:** the app launches, shows the home screen, and navigation works without touching the domain.

### Step 3 — Trip-creation form

- Add fields and labels for the trip form.
- Validate required fields and integer/float input.
- Keep values in `TripDraft`.
- Add `Next` and `Cancel` actions.

**Done when:** the user can fill and validate the form; no Coordinator editing calls are made yet.

### Step 4 — Add-stops screen

- Show an ordered stop list.
- Add `Add Stop`, `Remove`, `Move Up`, `Move Down`, and `Done`.
- Validate blank/duplicate city names.
- Keep all changes in `TripDraft`.

**Done when:** stops can be managed in the UI and the draft is independently testable.

### Step 5 — Wire trip creation

- On `Create`, call the approved `Coordinator.initTrip(startCity, destCity)`.
- On `Done`, commit travel details and stops through the approved Coordinator methods.
- Display coordinator/validation errors in the UI; never call domain classes directly.

**Done when:** a complete trip can be created from the UI using only Coordinator calls.

### Step 6 — Save and return to home

- Wire `Coordinator.saveTrip(...)` or the approved save-current operation.
- Handle success/failure messages.
- Return to the initial window and reset the form.

**Done when:** a trip can be created, saved, and started again without stale UI state.

### Step 7 — Verification and cleanup

- Manual test pass: blank fields, invalid numbers, duplicate stops, cancel, close window, create/save.
- Confirm no UI import or call to domain classes other than `Coordinator`.
- Update `Weather-On-The-Way/README.TXT` and this README with the final status.

**Done when:** the UI scope is complete and the approved diagrams remain the only design reference.

## 11. Definition of done for this branch

- Initial window launches from `MainApp` in BlueJ.
- Trip creation form captures and validates all trip details.
- Stops can be added, removed, reordered, and validated.
- The UI communicates only with `Coordinator`.
- No class or method outside the approved final diagram is added without documented approval.
- README reflects the current implementation state and any approved contract changes.
