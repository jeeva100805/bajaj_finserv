package com.quiz.service;

import com.quiz.model.Event;
import com.quiz.model.LeaderboardEntry;
import org.json.JSONArray;
import org.json.JSONObject;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Service to handle quiz data polling, deduplication, and submission.
 */
public class QuizService {

    private final HttpClient httpClient;
    private final String baseUrl = "https://devapigw.vidalhealthtpa.com/srm-quiz-task";
    private final String regNo;

    public QuizService(String regNo) {
        this.regNo = regNo;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
    }

    /**
     * Poll the API for messages at a specific index.
     */
    public List<Event> pollEvents(int pollIndex) throws Exception {
        String url = String.format("%s/quiz/messages?regNo=%s&poll=%d", baseUrl, regNo, pollIndex);
        
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            throw new RuntimeException("Failed to fetch events. HTTP Code: " + response.statusCode());
        }

        JSONObject json = new JSONObject(response.body());
        JSONArray eventsArray = json.getJSONArray("events");
        List<Event> events = new ArrayList<>();

        for (int i = 0; i < eventsArray.length(); i++) {
            JSONObject eventObj = eventsArray.getJSONObject(i);
            events.add(new Event(
                    eventObj.getString("roundId"),
                    eventObj.getString("participant"),
                    eventObj.getInt("score")
            ));
        }

        return events;
    }

    /**
     * Deduplicates events and aggregates scores into a sorted leaderboard.
     */
    public List<LeaderboardEntry> createLeaderboard(List<Event> allEvents) {
        // Step 1: Deduplicate using (roundId + participant)
        Map<String, Event> uniqueEventsMap = new HashMap<>();
        for (Event event : allEvents) {
            String key = event.getUniqueKey();
            // We only keep the first occurrence of an event key
            if (!uniqueEventsMap.containsKey(key)) {
                uniqueEventsMap.put(key, event);
            }
        }

        // Step 2: Aggregate total score per participant
        Map<String, Integer> scoringMap = new HashMap<>();
        for (Event event : uniqueEventsMap.values()) {
            scoringMap.put(event.getParticipant(), 
                scoringMap.getOrDefault(event.getParticipant(), 0) + event.getScore());
        }

        // Step 3: Convert to LeaderboardEntry list and sort descending by score
        return scoringMap.entrySet().stream()
                .map(e -> new LeaderboardEntry(e.getKey(), e.getValue()))
                .sorted(Comparator.comparingInt(LeaderboardEntry::getTotalScore).reversed())
                .collect(Collectors.toList());
    }

    /**
     * Submit the final leaderboard via POST.
     */
    public String submitLeaderboard(List<LeaderboardEntry> leaderboard) throws Exception {
        JSONObject payload = new JSONObject();
        payload.put("regNo", regNo);

        JSONArray lbArray = new JSONArray();
        for (LeaderboardEntry entry : leaderboard) {
            JSONObject lbEntry = new JSONObject();
            lbEntry.put("participant", entry.getParticipant());
            lbEntry.put("totalScore", entry.getTotalScore());
            lbArray.put(lbEntry);
        }
        payload.put("leaderboard", lbArray);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/quiz/submit"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(payload.toString()))
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        return response.body();
    }
}
