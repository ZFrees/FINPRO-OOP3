package com.Vanguard.frontend.systems;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Net;
import com.badlogic.gdx.utils.JsonReader;
import com.badlogic.gdx.utils.JsonValue;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Klien HTTP sederhana untuk backend Spring Boot.
 *
 * Semua request berjalan asynchronous. Callback dipanggil dari thread lain,
 * jadi class ini hanya menyimpan hasilnya di field volatile dan TIDAK
 * menyentuh objek grafis (texture, batch, dll).
 */
public class ScoreApi {

    // Ganti dengan alamat backend yang sudah di-deploy saat publish ke web
    public static final String BASE_URL = "http://localhost:8080";

    private static final int TIMEOUT_MS = 5000;
    private static final int MAX_SCORE = 10_000_000;
    private static final int MAX_NAME_LENGTH = 20;
    private static final int LEADERBOARD_SIZE = 5;

    public static class Entry {
        public final String name;
        public final int score;

        public Entry(String name, int score) {
            this.name = name;
            this.score = score;
        }
    }

    private volatile List<Entry> leaderboard = Collections.emptyList();
    private volatile String status = "Memuat skor...";

    public List<Entry> getLeaderboard() {
        return leaderboard;
    }

    /** Teks status untuk ditampilkan (kosong kalau leaderboard siap). */
    public String getStatus() {
        return status;
    }

    public void submitScore(String playerName, int score) {

        String name = sanitizeName(playerName);
        int safeScore = Math.max(0, Math.min(score, MAX_SCORE));

        Net.HttpRequest request = new Net.HttpRequest(Net.HttpMethods.POST);
        request.setUrl(BASE_URL + "/api/scores");
        request.setHeader("Content-Type", "application/json");
        request.setContent(
            "{\"playerName\":\"" + escapeJson(name) + "\",\"score\":" + safeScore + "}"
        );
        request.setTimeOut(TIMEOUT_MS);

        Gdx.net.sendHttpRequest(request, new Net.HttpResponseListener() {

            @Override
            public void handleHttpResponse(Net.HttpResponse response) {
                int code = response.getStatus().getStatusCode();

                if (code >= 200 && code < 300) {
                    Gdx.app.log("ScoreApi", "Skor terkirim: " + name + " = " + safeScore);
                    refreshLeaderboard();
                } else {
                    Gdx.app.error("ScoreApi", "Gagal kirim skor, HTTP " + code);
                    status = "Gagal kirim skor";
                }
            }

            @Override
            public void failed(Throwable t) {
                Gdx.app.error("ScoreApi", "Gagal kirim skor", t);
                status = "Server tidak terhubung";
            }

            @Override
            public void cancelled() {
                Gdx.app.log("ScoreApi", "Kirim skor dibatalkan");
            }
        });
    }

    public void refreshLeaderboard() {

        Net.HttpRequest request = new Net.HttpRequest(Net.HttpMethods.GET);
        request.setUrl(BASE_URL + "/api/leaderboard?limit=" + LEADERBOARD_SIZE);
        request.setTimeOut(TIMEOUT_MS);

        Gdx.net.sendHttpRequest(request, new Net.HttpResponseListener() {

            @Override
            public void handleHttpResponse(Net.HttpResponse response) {
                int code = response.getStatus().getStatusCode();

                if (code < 200 || code >= 300) {
                    Gdx.app.error("ScoreApi", "Gagal ambil leaderboard, HTTP " + code);
                    status = "Gagal memuat skor";
                    return;
                }

                try {
                    JsonValue root = new JsonReader().parse(response.getResultAsString());
                    List<Entry> result = new ArrayList<>();

                    for (JsonValue item = root.child; item != null; item = item.next) {
                        result.add(new Entry(
                            item.getString("playerName", "?"),
                            item.getInt("score", 0)
                        ));
                    }

                    leaderboard = result;
                    status = result.isEmpty() ? "Belum ada skor" : "";

                } catch (Exception e) {
                    Gdx.app.error("ScoreApi", "Respon leaderboard tidak valid", e);
                    status = "Gagal memuat skor";
                }
            }

            @Override
            public void failed(Throwable t) {
                Gdx.app.error("ScoreApi", "Gagal ambil leaderboard", t);
                status = "Server tidak terhubung";
            }

            @Override
            public void cancelled() {
                Gdx.app.log("ScoreApi", "Ambil leaderboard dibatalkan");
            }
        });
    }

    private static String sanitizeName(String raw) {

        String name = raw == null ? "" : raw.trim();

        if (name.isEmpty()) {
            name = "Player";
        }

        if (name.length() > MAX_NAME_LENGTH) {
            name = name.substring(0, MAX_NAME_LENGTH);
        }

        return name;
    }

    private static String escapeJson(String text) {

        StringBuilder sb = new StringBuilder();

        for (char c : text.toCharArray()) {
            switch (c) {
                case '\\': sb.append("\\\\"); break;
                case '"':  sb.append("\\\""); break;
                default:
                    if (c >= 32) {
                        sb.append(c);
                    }
            }
        }

        return sb.toString();
    }
}
