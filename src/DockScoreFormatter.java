/**
 * Formats dock diving scores for display. Vertical scores are stored as decimal feet
 * and shown as feet/inches.
 */
public final class DockScoreFormatter {

    private DockScoreFormatter() {}

    public static String formatRecordScore(PerformanceRecord record) {
        if (record.getSportType() != SportType.DOCK_DIVING) {
            return formatPlainScore(record.getScore(), record.getUnit());
        }

        DockDiscipline discipline = record.getEffectiveDockDiscipline();
        if (discipline == DockDiscipline.HYDRO_DASH) {
            return formatPlainScore(record.getScore(), discipline.getUnit());
        }

        return formatFeetInches(record.getScore());
    }

    public static String formatFeetInches(double feet) {
        if (feet < 0) {
            feet = 0;
        }

        int wholeFeet = (int) Math.floor(feet + 1e-9);
        int inches = (int) Math.round((feet - wholeFeet) * 12);

        if (inches == 12) {
            wholeFeet++;
            inches = 0;
        }

        return wholeFeet + "'" + inches + "\"";
    }

    public static String formatPlainScore(double score, String unit) {
        if (Math.abs(score - Math.round(score)) < 0.00001) {
            return (long) Math.round(score) + " " + unit;
        }
        return String.format("%.1f %s", score, unit);
    }
}
