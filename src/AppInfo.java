import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * App metadata and feedback email helpers.
 */
public final class AppInfo {

    public static final String APP_NAME = "PawMetrics";
    public static final String VERSION = "1.0.0";

    /** Update this to the inbox that should receive bug reports and feature ideas. */
    public static final String FEEDBACK_EMAIL = "RyanWG613@gmail.com";

    private AppInfo() {}

    public static String buildDiagnosticFooter(int dogCount) {
        StringBuilder footer = new StringBuilder();
        footer.append("\n\n---\n");
        footer.append("App: ").append(APP_NAME).append(" ").append(VERSION).append('\n');
        footer.append("Java: ").append(System.getProperty("java.version")).append('\n');
        footer.append("OS: ").append(System.getProperty("os.name"))
                .append(" ").append(System.getProperty("os.version"))
                .append(" (").append(System.getProperty("os.arch")).append(")\n");
        footer.append("Dogs in app: ").append(dogCount).append('\n');
        return footer.toString();
    }

    public static URI buildMailtoUri(String to, String subject, String body) {
        String encodedSubject = encodeMailtoComponent(subject);
        String encodedBody = encodeMailtoComponent(body);
        String uri = "mailto:" + to + "?subject=" + encodedSubject + "&body=" + encodedBody;
        return URI.create(uri);
    }

    private static String encodeMailtoComponent(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8).replace("+", "%20");
    }
}
