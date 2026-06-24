/**
 * Catalog of all achievements PawMetrics can award.
 * Definitions only — earned state lives on Dog.
 */
public enum AchievementType {

    FIRST_COMPETITION(
            "first_competition",
            "First Competition",
            "Logged your first performance record.",
            BadgeTier.BRONZE,
            null
    ),
    NEW_PERSONAL_BEST(
            "new_personal_best",
            "New Personal Best",
            "Beat your previous best score in a sport.",
            BadgeTier.SILVER,
            null
    ),
    FIVE_EVENTS(
            "five_events",
            "5 Events Entered",
            "Logged 5 performance records.",
            BadgeTier.BRONZE,
            null
    ),
    TWO_SPORT_DOG(
            "two_sport_dog",
            "Two-Sport Dog",
            "Logged records in two different sports.",
            BadgeTier.BRONZE,
            null
    ),
    SEASON_STARTER(
            "season_starter",
            "Season Starter",
            "Logged 3 records in one calendar year.",
            BadgeTier.BRONZE,
            null
    ),
    FIRST_GOAL(
            "first_goal",
            "Goal Getter",
            "Completed your first goal.",
            BadgeTier.BRONZE,
            null
    ),
    THREE_GOALS(
            "three_goals",
            "Hat Trick",
            "Completed 3 goals.",
            BadgeTier.SILVER,
            null
    ),
    FIVE_GOALS(
            "five_goals",
            "Overachiever",
            "Completed 5 goals.",
            BadgeTier.GOLD,
            null
    ),

    FIRST_DOCK_DIVE(
            "first_dock_dive",
            "First Splash",
            "Logged your first Dock Diving record.",
            BadgeTier.BRONZE,
            SportType.DOCK_DIVING
    ),
    THREE_DOCK_DIVES(
            "three_dock_dives",
            "3 Dock Dives",
            "Logged 3 Dock Diving records.",
            BadgeTier.BRONZE,
            SportType.DOCK_DIVING
    ),
    FIVE_DOCK_DIVES(
            "five_dock_dives",
            "5 Dock Dives",
            "Logged 5 Dock Diving records.",
            BadgeTier.BRONZE,
            SportType.DOCK_DIVING
    ),
    TEN_DOCK_DIVES(
            "ten_dock_dives",
            "10 Dock Dives",
            "Logged 10 Dock Diving records.",
            BadgeTier.SILVER,
            SportType.DOCK_DIVING
    ),
    TEN_FOOT_CLUB(
            "ten_foot_club",
            "10 ft Club",
            "Reached a best jump of 10 feet or more.",
            BadgeTier.BRONZE,
            SportType.DOCK_DIVING
    ),
    FIFTEEN_FOOT_CLUB(
            "fifteen_foot_club",
            "15 ft Club",
            "Reached a best jump of 15 feet or more.",
            BadgeTier.SILVER,
            SportType.DOCK_DIVING
    ),
    REGIONAL_QUALIFIER(
            "regional_qualifier",
            "Regional Qualifier",
            "Reached a competitive Dock Diving distance.",
            BadgeTier.GOLD,
            SportType.DOCK_DIVING
    ),
    ELITE_JUMPER(
            "elite_jumper",
            "Elite Jumper",
            "Achieved an elite Dock Diving distance.",
            BadgeTier.ELITE,
            SportType.DOCK_DIVING
    ),
    FIRST_AIR_RETRIEVE(
            "first_air_retrieve",
            "First Retrieve",
            "Logged your first Air Retrieve run.",
            BadgeTier.BRONZE,
            SportType.DOCK_DIVING
    ),
    THREE_AIR_RETRIEVE(
            "three_air_retrieve",
            "3 Air Retrieves",
            "Logged 3 Air Retrieve runs.",
            BadgeTier.BRONZE,
            SportType.DOCK_DIVING
    ),
    AIR_RETRIEVE_4FT(
            "air_retrieve_4ft",
            "4 ft Retrieve",
            "Reached a best Air Retrieve height of 4 feet or more.",
            BadgeTier.BRONZE,
            SportType.DOCK_DIVING
    ),
    AIR_RETRIEVE_6FT(
            "air_retrieve_6ft",
            "6 ft Retrieve",
            "Reached a best Air Retrieve height of 6 feet or more.",
            BadgeTier.SILVER,
            SportType.DOCK_DIVING
    ),
    FIRST_VERTICAL(
            "first_vertical",
            "First Vertical",
            "Logged your first Vertical run.",
            BadgeTier.BRONZE,
            SportType.DOCK_DIVING
    ),
    THREE_VERTICAL(
            "three_vertical",
            "3 Vertical Runs",
            "Logged 3 Vertical runs.",
            BadgeTier.BRONZE,
            SportType.DOCK_DIVING
    ),
    VERTICAL_4FT(
            "vertical_4ft",
            "4 ft Vertical",
            "Reached a best Vertical height of 4 feet or more.",
            BadgeTier.BRONZE,
            SportType.DOCK_DIVING
    ),
    VERTICAL_6FT(
            "vertical_6ft",
            "6 ft Vertical",
            "Reached a best Vertical height of 6 feet or more.",
            BadgeTier.SILVER,
            SportType.DOCK_DIVING
    ),
    FIRST_HYDRO_DASH(
            "first_hydro_dash",
            "First Hydro Dash",
            "Logged your first Hydro Dash run.",
            BadgeTier.BRONZE,
            SportType.DOCK_DIVING
    ),
    HYDRO_DASH_UNDER_10(
            "hydro_dash_under_10",
            "Hydro Under 10",
            "Recorded a best Hydro Dash time under 10 seconds.",
            BadgeTier.SILVER,
            SportType.DOCK_DIVING
    ),

    FIRST_FASTCAT(
            "first_fastcat",
            "First Sprint",
            "Logged your first FastCAT run.",
            BadgeTier.BRONZE,
            SportType.FASTCAT
    ),
    THREE_FASTCAT(
            "three_fastcat",
            "3 FastCAT Runs",
            "Logged 3 FastCAT records.",
            BadgeTier.BRONZE,
            SportType.FASTCAT
    ),
    FIVE_FASTCAT(
            "five_fastcat",
            "5 FastCAT Runs",
            "Logged 5 FastCAT records.",
            BadgeTier.SILVER,
            SportType.FASTCAT
    ),
    FASTCAT_DOUBLE_DIGITS(
            "fastcat_double_digits",
            "Double Digits",
            "Reached a best speed of 10 mph or more.",
            BadgeTier.BRONZE,
            SportType.FASTCAT
    ),

    FIRST_FLYBALL(
            "first_flyball",
            "First Race",
            "Logged your first Flyball run.",
            BadgeTier.BRONZE,
            SportType.FLYBALL
    ),
    THREE_FLYBALL(
            "three_flyball",
            "3 Flyball Races",
            "Logged 3 Flyball records.",
            BadgeTier.BRONZE,
            SportType.FLYBALL
    ),
    FIVE_FLYBALL(
            "five_flyball",
            "5 Flyball Races",
            "Logged 5 Flyball records.",
            BadgeTier.SILVER,
            SportType.FLYBALL
    ),
    FLYBALL_UNDER_30(
            "flyball_under_30",
            "Under 30",
            "Recorded a best team time under 30 seconds.",
            BadgeTier.SILVER,
            SportType.FLYBALL
    ),

    FIRST_AGILITY(
            "first_agility",
            "First Run",
            "Logged your first Agility run.",
            BadgeTier.BRONZE,
            SportType.AGILITY
    ),
    THREE_AGILITY(
            "three_agility",
            "3 Agility Courses",
            "Logged 3 Agility records.",
            BadgeTier.BRONZE,
            SportType.AGILITY
    ),
    FIVE_AGILITY(
            "five_agility",
            "5 Agility Courses",
            "Logged 5 Agility records.",
            BadgeTier.SILVER,
            SportType.AGILITY
    ),
    AGILITY_UNDER_60(
            "agility_under_60",
            "Under 60",
            "Recorded a best course time under 60 seconds.",
            BadgeTier.SILVER,
            SportType.AGILITY
    ),

    FIRST_DISC(
            "first_disc",
            "First Toss",
            "Logged your first Disc session.",
            BadgeTier.BRONZE,
            SportType.DISC
    ),
    THREE_DISC(
            "three_disc",
            "3 Disc Sessions",
            "Logged 3 Disc records.",
            BadgeTier.BRONZE,
            SportType.DISC
    ),
    FIVE_DISC(
            "five_disc",
            "5 Disc Sessions",
            "Logged 5 Disc records.",
            BadgeTier.SILVER,
            SportType.DISC
    ),
    DISC_DOUBLE_DIGITS(
            "disc_double_digits",
            "Double Digits",
            "Scored 10 points or more in a Disc round.",
            BadgeTier.BRONZE,
            SportType.DISC
    ),

    FIRST_BARN_HUNT(
            "first_barn_hunt",
            "First Hunt",
            "Logged your first Barn Hunt.",
            BadgeTier.BRONZE,
            SportType.BARN_HUNT
    ),
    THREE_BARN_HUNT(
            "three_barn_hunt",
            "3 Barn Hunts",
            "Logged 3 Barn Hunt records.",
            BadgeTier.BRONZE,
            SportType.BARN_HUNT
    ),
    FIVE_BARN_HUNT(
            "five_barn_hunt",
            "5 Barn Hunts",
            "Logged 5 Barn Hunt records.",
            BadgeTier.SILVER,
            SportType.BARN_HUNT
    ),
    BARN_HUNT_NOVICE(
            "barn_hunt_novice",
            "Novice Scorer",
            "Scored 10 points or more in a Barn Hunt.",
            BadgeTier.BRONZE,
            SportType.BARN_HUNT
    );

    private final String id;
    private final String title;
    private final String description;
    private final BadgeTier tier;
    private final SportType sportType;

    AchievementType(String id, String title, String description, BadgeTier tier, SportType sportType) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.tier = tier;
        this.sportType = sportType;
    }

    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public BadgeTier getTier() {
        return tier;
    }

    public SportType getSportType() {
        return sportType;
    }

    public static AchievementType fromId(String id) {
        if (id == null) {
            return null;
        }
        for (AchievementType type : values()) {
            if (type.id.equals(id)) {
                return type;
            }
        }
        return null;
    }
}
