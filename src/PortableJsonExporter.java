import java.io.File;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

/**
 * Builds portable dogs.json for backup export (Swift-friendly).
 */
public class PortableJsonExporter {

    private final BackupPhotoRegistry photoRegistry;

    public PortableJsonExporter(BackupPhotoRegistry photoRegistry) {
        this.photoRegistry = photoRegistry;
    }

    public String toJson(ArrayList<Dog> dogs) {
        StringBuilder json = new StringBuilder();
        json.append("{\n  \"dogs\": [\n");

        for (int i = 0; i < dogs.size(); i++) {
            appendDog(json, dogs.get(i));
            if (i < dogs.size() - 1) {
                json.append(",\n");
            } else {
                json.append("\n");
            }
        }

        json.append("  ]\n}");
        return json.toString();
    }

    public static String buildManifest(int dogCount) {
        String date = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE);
        return "{\n"
                + "  \"formatVersion\": 1,\n"
                + "  \"appName\": \"PawMetrics\",\n"
                + "  \"exportedAt\": \"" + date + "\",\n"
                + "  \"dogCount\": " + dogCount + ",\n"
                + "  \"notes\": \"Portable backup for PawMetrics desktop and future imports.\"\n"
                + "}";
    }

    private void appendDog(StringBuilder json, Dog dog) {
        json.append("    {\n");
        appendStringField(json, "dogName", dog.getDogName(), 3);
        appendStringField(json, "breed", dog.getBreed(), 3);
        appendNumberField(json, "age", dog.getAge(), 3);
        appendStringField(json, "photoPath", photoRegistry.register(dog.getPhotoPath()), 3);
        appendStringField(json, "sex", dog.getSex(), 3);
        appendStringField(json, "birthday", dog.getBirthday(), 3);
        appendStringField(json, "height", dog.getHeight(), 3);
        appendStringField(json, "about", dog.getAbout(), 3);
        appendStringField(json, "registeredName", dog.getRegisteredName(), 3);
        appendStringField(json, "teamName", dog.getTeamName(), 3);
        appendDogStatusField(json, "status", dog.getStatus(), 3);
        appendDockDivisionField(json, "currentNaddDivision", dog.getCurrentNaddDivision(), 3);

        appendFavoriteIds(json, dog);
        appendExtraPhotos(json, dog);
        appendSanctioningBodyOptions(json, dog);
        appendRecords(json, dog);
        appendAchievements(json, dog);
        appendGoals(json, dog);
        appendNaddTitleProgress(json, dog);

        json.append("    }");
    }

    private void appendFavoriteIds(StringBuilder json, Dog dog) {
        json.append("      \"favoriteAchievementIds\": [");
        ArrayList<String> ids = dog.getFavoriteAchievementIds();
        for (int i = 0; i < ids.size(); i++) {
            json.append("\"").append(JsonEscape.escape(ids.get(i))).append("\"");
            if (i < ids.size() - 1) {
                json.append(", ");
            }
        }
        json.append("],\n");
    }

    private void appendExtraPhotos(StringBuilder json, Dog dog) {
        json.append("      \"extraPhotoPaths\": [");
        ArrayList<String> paths = dog.getExtraPhotoPaths();
        for (int i = 0; i < paths.size(); i++) {
            String zipPath = photoRegistry.register(paths.get(i));
            json.append("\"").append(JsonEscape.escape(zipPath)).append("\"");
            if (i < paths.size() - 1) {
                json.append(", ");
            }
        }
        json.append("],\n");
    }

    private void appendRecords(StringBuilder json, Dog dog) {
        json.append("      \"records\": [\n");
        ArrayList<PerformanceRecord> records = dog.getListOfRecords();
        for (int i = 0; i < records.size(); i++) {
            PerformanceRecord record = records.get(i);
            json.append("        {\n");
            appendStringField(json, "date", record.getDate(), 5);
            appendSportField(json, "sportType", record.getSportType(), 5);
            appendNumberField(json, "score", record.getScore(), 5);
            appendStringField(json, "eventName", record.getEventName(), 5);
            appendStringField(json, "location", record.getLocation(), 5);
            appendStringField(json, "sessionType", record.getSessionType().name(), 5);
            appendDockDisciplineField(json, "dockDiscipline", record.getDockDiscipline(), 5);
            appendDockDivisionField(json, "dockDivision", record.getDockDivision(), 5);
            appendStringField(json, "sanctioningBody", record.getSanctioningBodyName(), 5);
            appendBooleanField(json, "titleLegEarned", record.isTitleLegEarned(), 5, false);
            appendStringField(json, "notes", record.getNotes(), 5, true);
            json.append("        }");
            if (i < records.size() - 1) {
                json.append(",\n");
            } else {
                json.append("\n");
            }
        }
        json.append("      ],\n");
    }

    private void appendAchievements(StringBuilder json, Dog dog) {
        json.append("      \"achievements\": [\n");
        ArrayList<Achievement> achievements = dog.getListOfAchievements();
        for (int i = 0; i < achievements.size(); i++) {
            Achievement achievement = achievements.get(i);
            json.append("        {\n");
            appendStringField(json, "achievementId", achievement.getAchievementId(), 5);
            appendStringField(json, "title", achievement.getTitle(), 5);
            appendStringField(json, "description", achievement.getDescription(), 5);
            appendStringField(json, "dateEarned", achievement.getDateEarned(), 5);
            appendSportField(json, "sportType", achievement.getSportType(), 5, true);
            json.append("        }");
            if (i < achievements.size() - 1) {
                json.append(",\n");
            } else {
                json.append("\n");
            }
        }
        json.append("      ],\n");
    }

    private void appendGoals(StringBuilder json, Dog dog) {
        json.append("      \"goals\": [\n");
        ArrayList<Goal> goals = dog.getGoals();
        for (int i = 0; i < goals.size(); i++) {
            Goal goal = goals.get(i);
            json.append("        {\n");
            appendStringField(json, "id", goal.getId(), 5);
            appendStringField(json, "description", goal.getDescription(), 5);
            appendSportField(json, "sportType", goal.getSportType(), 5);
            appendDockDisciplineField(json, "dockDiscipline", goal.getDockDiscipline(), 5);
            appendNumberField(json, "targetScore", goal.getTargetScore(), 5);
            appendBooleanField(json, "completed", goal.isCompleted(), 5, true);
            json.append("        }");
            if (i < goals.size() - 1) {
                json.append(",\n");
            } else {
                json.append("\n");
            }
        }
        json.append("      ],\n");
    }

    private void appendNaddTitleProgress(StringBuilder json, Dog dog) {
        json.append("      \"naddTitleProgress\": [\n");
        ArrayList<NaddTitleProgress> trackers = dog.getNaddTitleProgress();
        for (int i = 0; i < trackers.size(); i++) {
            NaddTitleProgress tracker = trackers.get(i);
            json.append("        {\n");
            appendStringField(json, "id", tracker.getId(), 5);
            appendDockDisciplineField(json, "discipline", tracker.getDiscipline(), 5);
            appendStringField(json, "titleName", tracker.getTitleName(), 5);
            appendNumberField(json, "legsEarned", tracker.getLegsEarned(), 5);
            appendNumberField(json, "legsRequired", tracker.getLegsRequired(), 5);
            appendStringField(json, "notes", tracker.getNotes(), 5, true);
            json.append("        }");
            if (i < trackers.size() - 1) {
                json.append(",\n");
            } else {
                json.append("\n");
            }
        }
        json.append("      ]\n");
    }

    private void appendStringField(StringBuilder json, String key, String value, int indent) {
        appendStringField(json, key, value, indent, false);
    }

    private void appendStringField(StringBuilder json, String key, String value, int indent, boolean last) {
        json.append(spaces(indent))
                .append("\"")
                .append(key)
                .append("\": \"")
                .append(JsonEscape.escape(value == null ? "" : value))
                .append("\"");
        json.append(last ? "\n" : ",\n");
    }

    private void appendNumberField(StringBuilder json, String key, double value, int indent) {
        appendNumberField(json, key, value, indent, false);
    }

    private void appendNumberField(StringBuilder json, String key, double value, int indent, boolean last) {
        json.append(spaces(indent)).append("\"").append(key).append("\": ");
        if (value == (long) value) {
            json.append((long) value);
        } else {
            json.append(value);
        }
        json.append(last ? "\n" : ",\n");
    }

    private void appendBooleanField(StringBuilder json, String key, boolean value, int indent, boolean last) {
        json.append(spaces(indent)).append("\"").append(key).append("\": ").append(value);
        json.append(last ? "\n" : ",\n");
    }

    private void appendSportField(StringBuilder json, String key, SportType sport, int indent) {
        appendSportField(json, key, sport, indent, false);
    }

    private void appendSportField(StringBuilder json, String key, SportType sport, int indent, boolean last) {
        json.append(spaces(indent)).append("\"").append(key).append("\": ");
        if (sport == null) {
            json.append("null");
        } else {
            json.append("\"").append(JsonEscape.escape(sport.name())).append("\"");
        }
        json.append(last ? "\n" : ",\n");
    }

    private void appendDockDisciplineField(StringBuilder json, String key, DockDiscipline discipline, int indent) {
        appendDockDisciplineField(json, key, discipline, indent, false);
    }

    private void appendDockDisciplineField(StringBuilder json, String key, DockDiscipline discipline, int indent, boolean last) {
        json.append(spaces(indent)).append("\"").append(key).append("\": ");
        if (discipline == null) {
            json.append("null");
        } else {
            json.append("\"").append(JsonEscape.escape(discipline.name())).append("\"");
        }
        json.append(last ? "\n" : ",\n");
    }

    private void appendDockDivisionField(StringBuilder json, String key, DockDivision division, int indent) {
        appendDockDivisionField(json, key, division, indent, false);
    }

    private void appendDockDivisionField(StringBuilder json, String key, DockDivision division, int indent, boolean last) {
        json.append(spaces(indent)).append("\"").append(key).append("\": ");
        if (division == null) {
            json.append("null");
        } else {
            json.append("\"").append(JsonEscape.escape(division.name())).append("\"");
        }
        json.append(last ? "\n" : ",\n");
    }

    private void appendSanctioningBodyOptions(StringBuilder json, Dog dog) {
        json.append("      \"sanctioningBodyOptions\": [");
        ArrayList<String> options = dog.getSanctioningBodyOptions();
        for (int i = 0; i < options.size(); i++) {
            json.append("\"").append(JsonEscape.escape(options.get(i))).append("\"");
            if (i < options.size() - 1) {
                json.append(", ");
            }
        }
        json.append("],\n");
    }

    private void appendDogStatusField(StringBuilder json, String key, DogStatus status, int indent) {
        json.append(spaces(indent)).append("\"").append(key).append("\": ");
        if (status == null) {
            json.append("null");
        } else {
            json.append("\"").append(JsonEscape.escape(status.name())).append("\"");
        }
        json.append(",\n");
    }

    private String spaces(int count) {
        return " ".repeat(Math.max(0, count * 2));
    }
}
