import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

/**
 * Reads portable dogs.json from a backup zip and builds Dog objects with restored photos.
 */
public class PortableJsonImporter {

    private final BackupPhotoImporter photoImporter;

    public PortableJsonImporter(BackupPhotoImporter photoImporter) {
        this.photoImporter = photoImporter;
    }

    public ArrayList<Dog> importDogs(ZipFile zipFile) throws IOException {
        ZipEntry dogsEntry = zipFile.getEntry("dogs.json");
        if (dogsEntry == null) {
            throw new IOException("Backup zip is missing dogs.json.");
        }

        String json = new String(zipFile.getInputStream(dogsEntry).readAllBytes(), StandardCharsets.UTF_8);
        Map<String, Object> root = SimpleJsonParser.parseObject(json);
        Object dogsValue = root.get("dogs");
        if (!(dogsValue instanceof List<?> dogList)) {
            throw new IOException("dogs.json must contain a \"dogs\" array.");
        }

        ArrayList<Dog> dogs = new ArrayList<>();
        for (Object item : dogList) {
            if (!(item instanceof Map<?, ?> rawMap)) {
                throw new IOException("Each dog entry must be a JSON object.");
            }
            @SuppressWarnings("unchecked")
            Map<String, Object> dogMap = (Map<String, Object>) rawMap;
            dogs.add(parseDog(zipFile, dogMap));
        }

        return dogs;
    }

    public static void validateManifest(ZipFile zipFile) throws IOException {
        ZipEntry manifestEntry = zipFile.getEntry("manifest.json");
        if (manifestEntry == null) {
            throw new IOException("Backup zip is missing manifest.json.");
        }

        String json = new String(zipFile.getInputStream(manifestEntry).readAllBytes(), StandardCharsets.UTF_8);
        Map<String, Object> manifest = SimpleJsonParser.parseObject(json);
        Number formatVersion = asNumber(manifest.get("formatVersion"));
        if (formatVersion == null || formatVersion.intValue() != 1) {
            throw new IOException("Unsupported backup format version.");
        }
    }

    private Dog parseDog(ZipFile zipFile, Map<String, Object> map) throws IOException {
        String dogName = asString(map.get("dogName"));
        if (dogName.isBlank()) {
            throw new IOException("A dog entry is missing dogName.");
        }

        Dog dog = new Dog(
                dogName,
                asString(map.get("breed")),
                asInt(map.get("age")),
                photoImporter.importPhoto(zipFile, asString(map.get("photoPath"))),
                asString(map.get("sex")),
                asString(map.get("birthday")),
                asString(map.get("height")),
                asString(map.get("about"))
        );

        for (String extraPhoto : asStringList(map.get("extraPhotoPaths"))) {
            String localPath = photoImporter.importPhoto(zipFile, extraPhoto);
            if (!localPath.isBlank()) {
                dog.addExtraPhotoPath(localPath);
            }
        }

        for (Map<String, Object> recordMap : asObjectList(map.get("records"))) {
            dog.addRecord(parseRecord(recordMap));
        }

        for (PerformanceRecord record : dog.getListOfRecords()) {
            String sanctioningName = record.getSanctioningBodyName();
            if (!sanctioningName.isBlank()) {
                dog.ensureSanctioningBodyOption(sanctioningName);
            }
        }

        for (Map<String, Object> achievementMap : asObjectList(map.get("achievements"))) {
            dog.addAchievement(parseAchievement(achievementMap));
        }

        for (Map<String, Object> goalMap : asObjectList(map.get("goals"))) {
            dog.addGoal(parseGoal(goalMap));
        }

        for (Map<String, Object> titleMap : asObjectList(map.get("naddTitleProgress"))) {
            dog.addNaddTitleProgress(parseNaddTitleProgress(titleMap));
        }

        for (String option : asStringList(map.get("sanctioningBodyOptions"))) {
            dog.ensureSanctioningBodyOption(option);
        }

        dog.setFavoriteAchievements(asStringList(map.get("favoriteAchievementIds")));
        dog.setCurrentNaddDivision(parseDockDivision(map.get("currentNaddDivision")));
        dog.setStatus(parseDogStatus(map.get("status")));
        dog.setRegisteredName(asString(map.get("registeredName")));
        dog.setTeamName(asString(map.get("teamName")));
        return dog;
    }

    private PerformanceRecord parseRecord(Map<String, Object> map) {
        SportType sportType = parseSportType(map.get("sportType"));

        return new PerformanceRecord(
                asString(map.get("date")),
                sportType,
                asDouble(map.get("score")),
                asString(map.get("eventName")),
                asString(map.get("location")),
                asString(map.get("notes")),
                parseSessionType(map.get("sessionType")),
                parseDockDiscipline(map.get("dockDiscipline")),
                parseDockDivision(map.get("dockDivision")),
                parseSanctioningBodyName(map.get("sanctioningBody")),
                asBoolean(map.get("titleLegEarned"))
        );
    }

    private NaddTitleProgress parseNaddTitleProgress(Map<String, Object> map) {
        return new NaddTitleProgress(
                asString(map.get("id")),
                parseDockDiscipline(map.get("discipline")),
                asString(map.get("titleName")),
                asInt(map.get("legsEarned")),
                asInt(map.get("legsRequired")),
                asString(map.get("notes"))
        );
    }

    private Achievement parseAchievement(Map<String, Object> map) {
        return new Achievement(
                asString(map.get("achievementId")),
                asString(map.get("title")),
                asString(map.get("description")),
                asString(map.get("dateEarned")),
                parseSportType(map.get("sportType"))
        );
    }

    private Goal parseGoal(Map<String, Object> map) {
        return new Goal(
                asString(map.get("id")),
                asString(map.get("description")),
                parseSportType(map.get("sportType")),
                parseDockDiscipline(map.get("dockDiscipline")),
                asDouble(map.get("targetScore")),
                asBoolean(map.get("completed"))
        );
    }

    private SportType parseSportType(Object value) {
        if (value == null) {
            return null;
        }
        String name = asString(value);
        if (name.isBlank()) {
            return null;
        }
        try {
            return SportType.valueOf(name);
        } catch (IllegalArgumentException ex) {
            return null;
        }
    }

    private RecordSessionType parseSessionType(Object value) {
        if (value == null) {
            return RecordSessionType.COMPETITION;
        }
        String name = asString(value);
        if (name.isBlank()) {
            return RecordSessionType.COMPETITION;
        }
        try {
            return RecordSessionType.valueOf(name);
        } catch (IllegalArgumentException ex) {
            return RecordSessionType.COMPETITION;
        }
    }

    private DockDiscipline parseDockDiscipline(Object value) {
        if (value == null) {
            return null;
        }
        String name = asString(value);
        if (name.isBlank()) {
            return null;
        }
        try {
            return DockDiscipline.valueOf(name);
        } catch (IllegalArgumentException ex) {
            return DockDiscipline.fromName(name);
        }
    }

    private DockDivision parseDockDivision(Object value) {
        if (value == null) {
            return null;
        }
        String name = asString(value);
        if (name.isBlank()) {
            return null;
        }
        try {
            return DockDivision.valueOf(name);
        } catch (IllegalArgumentException ex) {
            return DockDivision.fromName(name);
        }
    }

    private DogStatus parseDogStatus(Object value) {
        if (value == null) {
            return DogStatus.ACTIVE;
        }
        return DogStatus.fromName(asString(value));
    }

    private String parseSanctioningBodyName(Object value) {
        if (value == null) {
            return "";
        }

        String name = SanctioningBodyNames.normalize(asString(value));
        if (name.isEmpty()) {
            return "";
        }

        if (name.equalsIgnoreCase("OTHER") || name.equalsIgnoreCase("UNSPECIFIED")) {
            return "";
        }

        SanctioningBody legacy = SanctioningBody.fromName(name);
        if (legacy == SanctioningBody.NADD) {
            return legacy.getDisplayName();
        }

        return name;
    }

    private static String asString(Object value) {
        return value == null ? "" : String.valueOf(value);
    }

    private static boolean asBoolean(Object value) {
        if (value instanceof Boolean bool) {
            return bool;
        }
        return false;
    }

    private static int asInt(Object value) {
        Number number = asNumber(value);
        return number == null ? 0 : number.intValue();
    }

    private static double asDouble(Object value) {
        Number number = asNumber(value);
        return number == null ? 0.0 : number.doubleValue();
    }

    private static Number asNumber(Object value) {
        if (value instanceof Number number) {
            return number;
        }
        return null;
    }

    private static ArrayList<String> asStringList(Object value) {
        ArrayList<String> strings = new ArrayList<>();
        if (!(value instanceof List<?> list)) {
            return strings;
        }
        for (Object item : list) {
            strings.add(asString(item));
        }
        return strings;
    }

    @SuppressWarnings("unchecked")
    private static ArrayList<Map<String, Object>> asObjectList(Object value) {
        ArrayList<Map<String, Object>> objects = new ArrayList<>();
        if (!(value instanceof List<?> list)) {
            return objects;
        }
        for (Object item : list) {
            if (item instanceof Map<?, ?> rawMap) {
                objects.add((Map<String, Object>) rawMap);
            }
        }
        return objects;
    }
}
