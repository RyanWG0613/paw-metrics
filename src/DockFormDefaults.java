/**
 * Default dock/NADD form values from dog profile and session type.
 */
import javax.swing.JComboBox;

public final class DockFormDefaults {

    private DockFormDefaults() {}

    public static DockDivision defaultDivision(Dog dog) {
        if (dog == null) {
            return null;
        }

        DockDivision division = dog.getCurrentNaddDivision();
        if (division == null || division == DockDivision.UNSPECIFIED) {
            return null;
        }
        return division;
    }

    public static DockDivision defaultDivision(Dog dog, PerformanceRecord recentDockRecord) {
        if (recentDockRecord != null && recentDockRecord.getSportType() == SportType.DOCK_DIVING) {
            DockDivision recentDivision = recentDockRecord.getDockDivision();
            if (recentDivision != null && recentDivision != DockDivision.UNSPECIFIED) {
                return recentDivision;
            }
        }
        return defaultDivision(dog);
    }

    public static String defaultSanctioningName(Dog dog, PerformanceRecord recentDockRecord) {
        if (recentDockRecord != null && recentDockRecord.getSportType() == SportType.DOCK_DIVING) {
            String recentName = recentDockRecord.getSanctioningBodyName();
            if (!recentName.isBlank()) {
                return recentName;
            }
        }

        if (dog != null && !dog.getSanctioningBodyOptions().isEmpty()) {
            return dog.getSanctioningBodyOptions().get(0);
        }

        return "";
    }

    public static void selectDivision(JComboBox<DockDivision> comboBox, DockDivision division) {
        if (division != null) {
            comboBox.setSelectedItem(division);
        } else if (comboBox.getItemCount() > 0) {
            comboBox.setSelectedIndex(0);
        }
    }
}
