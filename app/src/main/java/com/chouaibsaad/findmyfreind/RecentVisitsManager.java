package com.chouaibsaad.findmyfreind;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Helper class to manage recent visited locations using SharedPreferences
 */
public class RecentVisitsManager {

    private static final String PREFS_NAME = "findmyfriend_prefs";
    private static final String KEY_RECENT_VISITS = "recent_visits";
    private static final int MAX_RECENT_ITEMS = 5;

    private final SharedPreferences prefs;

    public RecentVisitsManager(Context context) {
        this.prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    /**
     * Data class for a recent visit
     */
    public static class RecentVisit {
        public int idposition;
        public String pseudo;
        public String numero;
        public String latitude;
        public String longitude;
        public long timestamp;

        public RecentVisit(int idposition, String pseudo, String numero,
                String latitude, String longitude, long timestamp) {
            this.idposition = idposition;
            this.pseudo = pseudo;
            this.numero = numero;
            this.latitude = latitude;
            this.longitude = longitude;
            this.timestamp = timestamp;
        }

        public String getFormattedDate() {
            SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, HH:mm", Locale.getDefault());
            return sdf.format(new Date(timestamp));
        }

        public String getFormattedCoordinates() {
            try {
                double lat = Double.parseDouble(latitude);
                double lng = Double.parseDouble(longitude);
                return String.format(Locale.getDefault(), "%.4f, %.4f", lat, lng);
            } catch (NumberFormatException e) {
                return latitude + ", " + longitude;
            }
        }

        public JSONObject toJson() throws JSONException {
            JSONObject obj = new JSONObject();
            obj.put("idposition", idposition);
            obj.put("pseudo", pseudo);
            obj.put("numero", numero);
            obj.put("latitude", latitude);
            obj.put("longitude", longitude);
            obj.put("timestamp", timestamp);
            return obj;
        }

        public static RecentVisit fromJson(JSONObject obj) throws JSONException {
            return new RecentVisit(
                    obj.getInt("idposition"),
                    obj.getString("pseudo"),
                    obj.getString("numero"),
                    obj.getString("latitude"),
                    obj.getString("longitude"),
                    obj.getLong("timestamp"));
        }
    }

    /**
     * Add a new visit to recent history
     */
    public void addVisit(Position position) {
        List<RecentVisit> visits = getRecentVisits();

        // Remove if already exists (to update timestamp)
        visits.removeIf(v -> v.idposition == position.idposition);

        // Add new visit at the beginning
        RecentVisit newVisit = new RecentVisit(
                position.idposition,
                position.pseudo,
                position.numero,
                position.latitude,
                position.longitude,
                System.currentTimeMillis());
        visits.add(0, newVisit);

        // Limit to max items
        while (visits.size() > MAX_RECENT_ITEMS) {
            visits.remove(visits.size() - 1);
        }

        // Save
        saveVisits(visits);
    }

    /**
     * Get list of recent visits
     */
    public List<RecentVisit> getRecentVisits() {
        List<RecentVisit> visits = new ArrayList<>();
        String json = prefs.getString(KEY_RECENT_VISITS, "[]");

        try {
            JSONArray array = new JSONArray(json);
            for (int i = 0; i < array.length(); i++) {
                visits.add(RecentVisit.fromJson(array.getJSONObject(i)));
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }

        return visits;
    }

    /**
     * Save visits to SharedPreferences
     */
    private void saveVisits(List<RecentVisit> visits) {
        try {
            JSONArray array = new JSONArray();
            for (RecentVisit visit : visits) {
                array.put(visit.toJson());
            }
            prefs.edit().putString(KEY_RECENT_VISITS, array.toString()).apply();
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    /**
     * Clear all recent visits
     */
    public void clearAll() {
        prefs.edit().remove(KEY_RECENT_VISITS).apply();
    }
}
