package com.quiz;

import com.quiz.model.Event;
import com.quiz.model.LeaderboardEntry;
import com.quiz.service.QuizService;
import com.quiz.service.DashboardService;
import com.sun.net.httpserver.HttpServer;

import java.net.InetSocketAddress;
import java.util.ArrayList;
import java.util.List;

/**
 * Main application to orchestrate the polling and leaderboard generation.
 */
public class QuizApp {

    // User's specific Registration Number
    private static final String REG_NO = "RA2311026020050";
    private static final int TOTAL_POLLS = 10;
    private static final int DELAY_MS = 5000; // 5 seconds

    public static void main(String[] args) {
        QuizService quizService = new QuizService(REG_NO);
        DashboardService dashboard = new DashboardService();
        List<Event> allEvents = new ArrayList<>();

        try {
            // Start Web Dashboard Server on port 8080
            HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);
            server.createContext("/", dashboard);
            server.setExecutor(null);
            server.start();

            System.out.println("Starting Quiz Polling for RegNo: " + REG_NO);
            System.out.println("Web Dashboard available at: http://localhost:8080");

            // Requirement 1: Call GET API exactly 10 times
            for (int i = 0; i < TOTAL_POLLS; i++) {
                String status = "Polling index " + i + "...";
                dashboard.update(quizService.createLeaderboard(allEvents), i, status);
                System.out.println(status);
                
                try {
                    List<Event> pollResults = quizService.pollEvents(i);
                    allEvents.addAll(pollResults);
                    System.out.println("Received " + pollResults.size() + " events.");
                } catch (Exception e) {
                    System.err.println("Error during poll index " + i + ": " + e.getMessage());
                }

                // Update UI with latest leaderboard after poll
                List<LeaderboardEntry> currentLeaderboard = quizService.createLeaderboard(allEvents);
                dashboard.update(currentLeaderboard, i, "Waiting for next poll...");

                // Requirement 2: Maintain a mandatory delay of 5 seconds between requests
                if (i < TOTAL_POLLS - 1) {
                    Thread.sleep(DELAY_MS);
                }
            }

            System.out.println("\nAll polls completed. Processing data...");
            List<LeaderboardEntry> finalLeaderboard = quizService.createLeaderboard(allEvents);
            dashboard.update(finalLeaderboard, 9, "All polls completed. Submitting...");

            System.out.println("Generated Leaderboard:");
            int grandTotal = 0;
            for (LeaderboardEntry entry : finalLeaderboard) {
                System.out.println("- " + entry.getParticipant() + ": " + entry.getTotalScore());
                grandTotal += entry.getTotalScore();
            }

            System.out.println("Total score across all participants: " + grandTotal);

            System.out.println("\nSubmitting leaderboard...");
            String submissionResponse = quizService.submitLeaderboard(finalLeaderboard);
            dashboard.update(finalLeaderboard, 9, "Final Results Submitted.");

            System.out.println("Submission Response from Server:");
            System.out.println(submissionResponse);

        } catch (InterruptedException e) {
            System.err.println("Process interrupted: " + e.getMessage());
            Thread.currentThread().interrupt();
        } catch (Exception e) {
            // Requirement 10: Handle exceptions properly
            System.err.println("Critical application error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
