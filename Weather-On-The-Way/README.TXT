PROJECT TITLE: Weather On The Way

PURPOSE OF PROJECT:
Plan a multi-city trip and show weather conditions for each city at the
expected arrival time. The project is a JavaFX desktop application built
as a BlueJ-compatible project (default package, plain .java files).

VERSION or DATE:
CS 2043 - Fall 2026, Group 4
Approved design: FinalClassDiagram.pdf (repository root)

HOW TO START THIS PROJECT:
1. Open the Weather-On-The-Way folder in BlueJ.
2. Use a JDK that includes JavaFX, or add the JavaFX SDK to BlueJ's user
   libraries.
3. Run MainApp.
The domain classes are created by the other team members. This branch owns
the initial JavaFX window, the trip-creation UI, and the add-stops UI.

AUTHORS:
Group 4

USER INSTRUCTIONS:
- Start the application from MainApp.
- In Trip Creation, enter the starting city and destination city, then
  click Create Trip.
- In Stops, enter a stop city, travel time in hours, and stop duration in
  minutes, then click Add Stop.
- The UI talks only to Coordinator. It must not call Trip, City, Schedule,
  RouteSegment, ForecastPlan, or WeatherService directly.

IMPLEMENTATION NOTES:
- Trip name, travel-detail commit, save/load, and the weather-plan request
  are not implemented yet.
- Travel duration is currently UI-only because the approved Coordinator
  contract has no method for it.
- Follow FinalClassDiagram.pdf exactly. Subm4_solution.pdf and the marking
  schema are reference material only.
- See ../README.md for the full class contract, Coordinator interaction
  points, known diagram gaps, and the incremental plan.
