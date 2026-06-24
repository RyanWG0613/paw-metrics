/**
 * Picks the most prestigious NADD title to feature on the dashboard.
 */
public final class TitleHighlightHelper {

    private TitleHighlightHelper() {}

    public static FeaturedTitle getFeaturedTitle(Dog dog) {
        if (dog == null || dog.getNaddTitleProgress().isEmpty()) {
            return null;
        }

        NaddTitleProgress bestComplete = null;
        NaddTitleProgress bestInProgress = null;
        double bestProgress = -1;

        for (NaddTitleProgress tracker : dog.getNaddTitleProgress()) {
            if (tracker.isComplete()) {
                if (bestComplete == null || tracker.getLegsEarned() > bestComplete.getLegsEarned()) {
                    bestComplete = tracker;
                }
                continue;
            }

            double progress = tracker.getLegsRequired() <= 0
                    ? 0
                    : (double) tracker.getLegsEarned() / tracker.getLegsRequired();
            if (progress > bestProgress) {
                bestProgress = progress;
                bestInProgress = tracker;
            }
        }

        if (bestComplete != null) {
            return new FeaturedTitle(
                    bestComplete.getTitleName(),
                    bestComplete.getDiscipline().getDisplayName(),
                    "Earned title",
                    true
            );
        }

        if (bestInProgress != null) {
            return new FeaturedTitle(
                    bestInProgress.getTitleName(),
                    bestInProgress.getDiscipline().getDisplayName(),
                    bestInProgress.getProgressLabel(),
                    false
            );
        }

        return null;
    }

    public static final class FeaturedTitle {
        private final String titleName;
        private final String disciplineName;
        private final String subtitle;
        private final boolean earned;

        public FeaturedTitle(String titleName, String disciplineName, String subtitle, boolean earned) {
            this.titleName = titleName;
            this.disciplineName = disciplineName;
            this.subtitle = subtitle;
            this.earned = earned;
        }

        public String getTitleName() {
            return titleName;
        }

        public String getDisciplineName() {
            return disciplineName;
        }

        public String getSubtitle() {
            return subtitle;
        }

        public boolean isEarned() {
            return earned;
        }
    }
}
