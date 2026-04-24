package com.quiz.service;

import com.quiz.model.LeaderboardEntry;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.io.OutputStream;
import java.util.List;

/**
 * Handles the web dashboard presentation.
 */
public class DashboardService implements HttpHandler {

    private List<LeaderboardEntry> currentLeaderboard;
    private String status = "Initialising...";
    private int currentPoll = 0;

    public void update(List<LeaderboardEntry> leaderboard, int pollIndex, String status) {
        this.currentLeaderboard = leaderboard;
        this.currentPoll = pollIndex;
        this.status = status;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        String response = getHtmlContent();
        exchange.getResponseHeaders().set("Content-Type", "text/html");
        exchange.sendResponseHeaders(200, response.getBytes().length);
        OutputStream os = exchange.getResponseBody();
        os.write(response.getBytes());
        os.close();
    }

    private String getHtmlContent() {
        StringBuilder tableRows = new StringBuilder();
        if (currentLeaderboard != null) {
            int rank = 1;
            for (LeaderboardEntry entry : currentLeaderboard) {
                tableRows.append(String.format(
                    "<tr><td>%d</td><td>%s</td><td>%d</td></tr>",
                    rank++, entry.getParticipant(), entry.getTotalScore()
                ));
            }
        }

        return "<!DOCTYPE html>\n" +
                "<html lang=\"en\">\n" +
                "<head>\n" +
                "    <meta charset=\"UTF-8\">\n" +
                "    <meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">\n" +
                "    <title>Quiz Leaderboard Dashboard</title>\n" +
                "    <link href=\"https://fonts.googleapis.com/css2?family=Inter:wght@400;600;800&display=swap\" rel=\"stylesheet\">\n" +
                "    <style>\n" +
                "        :root {\n" +
                "            --bg: #0f172a;\n" +
                "            --card: #1e293b;\n" +
                "            --accent: #38bdf8;\n" +
                "            --text: #f8fafc;\n" +
                "        }\n" +
                "        body {\n" +
                "            font-family: 'Inter', sans-serif;\n" +
                "            background-color: var(--bg);\n" +
                "            color: var(--text);\n" +
                "            display: flex;\n" +
                "            flex-direction: column;\n" +
                "            align-items: center;\n" +
                "            padding: 40px;\n" +
                "            margin: 0;\n" +
                "        }\n" +
                "        .container {\n" +
                "            width: 100%;\n" +
                "            max-width: 800px;\n" +
                "            background: var(--card);\n" +
                "            padding: 30px;\n" +
                "            border-radius: 20px;\n" +
                "            box-shadow: 0 10px 30px rgba(0,0,0,0.5);\n" +
                "            border: 1px solid rgba(255,255,255,0.1);\n" +
                "            animation: fadeIn 0.8s ease-out;\n" +
                "        }\n" +
                "        @keyframes fadeIn { from { opacity: 0; transform: translateY(20px); } to { opacity: 1; transform: translateY(0); } }\n" +
                "        h1 { font-weight: 800; font-size: 2.5rem; margin-bottom: 10px; color: var(--accent); }\n" +
                "        .status-bar {\n" +
                "            background: rgba(56, 189, 248, 0.1);\n" +
                "            padding: 15px;\n" +
                "            border-radius: 10px;\n" +
                "            margin-bottom: 30px;\n" +
                "            border-left: 4px solid var(--accent);\n" +
                "        }\n" +
                "        table {\n" +
                "            width: 100%;\n" +
                "            border-collapse: collapse;\n" +
                "            margin-top: 20px;\n" +
                "        }\n" +
                "        th { text-align: left; padding: 15px; border-bottom: 2px solid rgba(255,255,255,0.1); color: #94a3b8; }\n" +
                "        td { padding: 15px; border-bottom: 1px solid rgba(255,255,255,0.05); }\n" +
                "        tr:hover { background: rgba(255,255,255,0.02); }\n" +
                "        .badge { background: var(--accent); color: #000; padding: 4px 12px; border-radius: 20px; font-weight: bold; font-size: 0.8rem; }\n" +
                "        .refresh-note { margin-top: 20px; font-size: 0.8rem; color: #64748b; text-align: center; }\n" +
                "    </style>\n" +
                "    <script>setTimeout(() => location.reload(), 5000);</script>\n" +
                "</head>\n" +
                "<body>\n" +
                "    <div class=\"container\">\n" +
                "        <h1>Quiz Leaderboard</h1>\n" +
                "        <div class=\"status-bar\">\n" +
                "            <strong>Status:</strong> " + status + " | \n" +
                "            <strong>Poll:</strong> " + (currentPoll + 1) + " / 10\n" +
                "        </div>\n" +
                "        <table>\n" +
                "            <thead>\n" +
                "                <tr><th>Rank</th><th>Participant</th><th>Total Score</th></tr>\n" +
                "            </thead>\n" +
                "            <tbody>\n" +
                "                " + (tableRows.length() > 0 ? tableRows.toString() : "<tr><td colspan='3' style='text-align:center;'>Waiting for scores...</td></tr>") + "\n" +
                "            </tbody>\n" +
                "        </table>\n" +
                "        <div class=\"refresh-note\">Dashboard auto-refreshes every 5 seconds</div>\n" +
                "    </div>\n" +
                "</body>\n" +
                "</html>";
    }
}
