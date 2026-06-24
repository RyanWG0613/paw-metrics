import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Central registry of achievement definitions and their unlock rules.
 */
public final class AchievementCatalog {

    private static final List<AchievementRule> RULES = buildRules();

    private AchievementCatalog() {}

    private static List<AchievementRule> buildRules() {
        List<AchievementRule> rules = new ArrayList<>();

        rules.add(new FirstCompetitionRule());
        rules.add(new NewPersonalBestRule());
        rules.add(new FiveEventsRule());
        rules.add(new TwoSportDogRule());
        rules.add(new SeasonStarterRule());
        rules.add(new GoalCountRule(AchievementType.FIRST_GOAL, 1));
        rules.add(new GoalCountRule(AchievementType.THREE_GOALS, 3));
        rules.add(new GoalCountRule(AchievementType.FIVE_GOALS, 5));

        addDockDivingRules(rules);
        addFastCatRules(rules);
        addFlyballRules(rules);
        addAgilityRules(rules);
        addDiscRules(rules);
        addBarnHuntRules(rules);

        return rules;
    }

    private static void addDockDivingRules(List<AchievementRule> rules) {
        SportType sport = SportType.DOCK_DIVING;
        rules.add(new SportRecordCountRule(AchievementType.FIRST_DOCK_DIVE, sport, 1, "dock dive"));
        rules.add(new SportRecordCountRule(AchievementType.THREE_DOCK_DIVES, sport, 3, "dock dive"));
        rules.add(new SportRecordCountRule(AchievementType.FIVE_DOCK_DIVES, sport, 5, "dock dive"));
        rules.add(new SportRecordCountRule(AchievementType.TEN_DOCK_DIVES, sport, 10, "dock dive"));
        rules.add(new SportMinBestScoreRule(AchievementType.TEN_FOOT_CLUB, sport, 10.0, "ft", DockDiscipline.DISTANCE));
        rules.add(new SportMinBestScoreRule(AchievementType.FIFTEEN_FOOT_CLUB, sport, 15.0, "ft", DockDiscipline.DISTANCE));
        rules.add(new SportMinBestScoreRule(AchievementType.REGIONAL_QUALIFIER, sport, 20.0, "ft", DockDiscipline.DISTANCE));
        rules.add(new SportMinBestScoreRule(AchievementType.ELITE_JUMPER, sport, 24.0, "ft", DockDiscipline.DISTANCE));

        rules.add(new SportRecordCountRule(AchievementType.FIRST_AIR_RETRIEVE, sport, 1, "retrieve", DockDiscipline.AIR_RETRIEVE));
        rules.add(new SportRecordCountRule(AchievementType.THREE_AIR_RETRIEVE, sport, 3, "retrieve", DockDiscipline.AIR_RETRIEVE));
        rules.add(new SportMinBestScoreRule(AchievementType.AIR_RETRIEVE_4FT, sport, 4.0, "ft", DockDiscipline.AIR_RETRIEVE));
        rules.add(new SportMinBestScoreRule(AchievementType.AIR_RETRIEVE_6FT, sport, 6.0, "ft", DockDiscipline.AIR_RETRIEVE));

        rules.add(new SportRecordCountRule(AchievementType.FIRST_VERTICAL, sport, 1, "vertical run", DockDiscipline.VERTICAL));
        rules.add(new SportRecordCountRule(AchievementType.THREE_VERTICAL, sport, 3, "vertical run", DockDiscipline.VERTICAL));
        rules.add(new SportMinBestScoreRule(AchievementType.VERTICAL_4FT, sport, 4.0, "ft", DockDiscipline.VERTICAL));
        rules.add(new SportMinBestScoreRule(AchievementType.VERTICAL_6FT, sport, 6.0, "ft", DockDiscipline.VERTICAL));

        rules.add(new SportRecordCountRule(AchievementType.FIRST_HYDRO_DASH, sport, 1, "hydro dash", DockDiscipline.HYDRO_DASH));
        rules.add(new SportMaxBestScoreRule(AchievementType.HYDRO_DASH_UNDER_10, sport, 10.0, "sec", DockDiscipline.HYDRO_DASH));
    }

    private static void addFastCatRules(List<AchievementRule> rules) {
        SportType sport = SportType.FASTCAT;
        rules.add(new SportRecordCountRule(AchievementType.FIRST_FASTCAT, sport, 1, "run"));
        rules.add(new SportRecordCountRule(AchievementType.THREE_FASTCAT, sport, 3, "run"));
        rules.add(new SportRecordCountRule(AchievementType.FIVE_FASTCAT, sport, 5, "run"));
        rules.add(new SportMinBestScoreRule(AchievementType.FASTCAT_DOUBLE_DIGITS, sport, 10.0, "mph"));
    }

    private static void addFlyballRules(List<AchievementRule> rules) {
        SportType sport = SportType.FLYBALL;
        rules.add(new SportRecordCountRule(AchievementType.FIRST_FLYBALL, sport, 1, "race"));
        rules.add(new SportRecordCountRule(AchievementType.THREE_FLYBALL, sport, 3, "race"));
        rules.add(new SportRecordCountRule(AchievementType.FIVE_FLYBALL, sport, 5, "race"));
        rules.add(new SportMaxBestScoreRule(AchievementType.FLYBALL_UNDER_30, sport, 30.0, "sec"));
    }

    private static void addAgilityRules(List<AchievementRule> rules) {
        SportType sport = SportType.AGILITY;
        rules.add(new SportRecordCountRule(AchievementType.FIRST_AGILITY, sport, 1, "course"));
        rules.add(new SportRecordCountRule(AchievementType.THREE_AGILITY, sport, 3, "course"));
        rules.add(new SportRecordCountRule(AchievementType.FIVE_AGILITY, sport, 5, "course"));
        rules.add(new SportMaxBestScoreRule(AchievementType.AGILITY_UNDER_60, sport, 60.0, "sec"));
    }

    private static void addDiscRules(List<AchievementRule> rules) {
        SportType sport = SportType.DISC;
        rules.add(new SportRecordCountRule(AchievementType.FIRST_DISC, sport, 1, "session"));
        rules.add(new SportRecordCountRule(AchievementType.THREE_DISC, sport, 3, "session"));
        rules.add(new SportRecordCountRule(AchievementType.FIVE_DISC, sport, 5, "session"));
        rules.add(new SportMinBestScoreRule(AchievementType.DISC_DOUBLE_DIGITS, sport, 10.0, "pts"));
    }

    private static void addBarnHuntRules(List<AchievementRule> rules) {
        SportType sport = SportType.BARN_HUNT;
        rules.add(new SportRecordCountRule(AchievementType.FIRST_BARN_HUNT, sport, 1, "hunt"));
        rules.add(new SportRecordCountRule(AchievementType.THREE_BARN_HUNT, sport, 3, "hunt"));
        rules.add(new SportRecordCountRule(AchievementType.FIVE_BARN_HUNT, sport, 5, "hunt"));
        rules.add(new SportMinBestScoreRule(AchievementType.BARN_HUNT_NOVICE, sport, 10.0, "pts"));
    }

    public static List<AchievementRule> getRules() {
        return new ArrayList<>(RULES);
    }

    public static List<AchievementType> getAllTypes() {
        return Arrays.asList(AchievementType.values());
    }

    public static AchievementType getTypeById(String id) {
        return AchievementType.fromId(id);
    }

    public static List<SportType> getSportsWithAchievements() {
        List<SportType> sports = new ArrayList<>();
        for (AchievementType type : getAllTypes()) {
            SportType sportType = type.getSportType();
            if (sportType != null && !sports.contains(sportType)) {
                sports.add(sportType);
            }
        }
        return sports;
    }
}
