# Quiz Leaderboard Backend

A complete Java backend application that polls a quiz API, processes score events with deduplication, and submits a final leaderboard.

## Project Overview

This application simulates a real-world integration task:
1.  **Polling**: Calls the external API 10 times (poll indexes 0-9).
2.  **Delay**: Implements a mandatory 5-second delay between each request.
3.  **Deduplication**: Filters events based on `roundId` and `participant` to ensure accuracy.
4.  **Aggregation**: Computes total scores per participant.
5.  **Sorting**: Generates a leaderboard sorted in descending order of total scores.
6.  **Submission**: Sends the final result once to the submission endpoint.

## Technology Stack

- **Java 11+**: Uses `java.net.http.HttpClient` for modern, asynchronous-ready networking.
- **Maven**: For dependency management and project build.
- **org.json**: Used for parsing and generating JSON payloads.

## Project Structure

```text
bajaj_finserv_task/
├── pom.xml
├── README.md
└── src/
    └── main/
        └── java/
            └── com/
                └── quiz/
                    ├── QuizApp.java           (Main Entry Point)
                    ├── model/
                    │   ├── Event.java         (Data Model for single scores)
                    │   └── LeaderboardEntry.java (Data Model for aggregate results)
                    └── service/
                        └── QuizService.java   (Business Logic and API Interaction)
```

## How to Run

### Prerequisites

- Java JDK 11 or higher installed.
- Apache Maven installed.

### Execution Steps

1.  **Clone or Open project folder**:
    Navigate to the project directory in your terminal.

2.  **Build the project**:
    ```bash
    mvn clean compile
    ```

3.  **Run the application**:
    ```bash
    mvn exec:java -Dexec.mainClass="com.quiz.QuizApp"
    ```

### Sample Output

When running with a reachable server, you will see logs similar to:
```text
Starting Quiz Polling for RegNo: RA2311026020050
Web Dashboard available at: http://localhost:8080

Polling index 0...
Received 3 events.
...
All polls completed. Processing data...
Generated Leaderboard:
- George: 795
- Hannah: 750
- Ivan: 745

Total score across all participants: 2290

Submitting leaderboard...
Submission Response from Server:
{"regNo":"RA2311026020050","totalPollsMade":10,"submittedTotal":2290,"attemptCount":1}
```

### Web Dashboard

A premium web dashboard is included to help you visualize the results as they come in. 

![Dashboard Preview](dashboard_preview.png)

1.  Run the application.
2.  Open your browser to: `http://localhost:8080`
3.  The page auto-refreshes every 5 seconds to show the latest aggregated scores and polling status.

## Logic Highlights

- **Deduplication Strategy**: We use a `Map` with a composite key `roundId + "|" + participant`. If the same event data appears in multiple polls, it is ignored after the first occurrence.
- **Clean Structure**: Separates models, business logic (service), and orchestration (app) for maintainability.
- **Exception Handling**: Robust try-catch blocks handle networking failures and parsing errors gracefully.
