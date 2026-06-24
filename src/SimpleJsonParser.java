import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Minimal JSON parser for PawMetrics backup files (objects, arrays, strings, numbers, booleans, null).
 */
public final class SimpleJsonParser {

    private SimpleJsonParser() {}

    public static Object parse(String json) throws IOException {
        if (json == null) {
            throw new IOException("JSON content is missing.");
        }
        Parser parser = new Parser(json);
        Object value = parser.parseValue();
        parser.skipWhitespace();
        if (!parser.isEnd()) {
            throw new IOException("Unexpected content after JSON value.");
        }
        return value;
    }

    @SuppressWarnings("unchecked")
    public static Map<String, Object> parseObject(String json) throws IOException {
        Object value = parse(json);
        if (!(value instanceof Map)) {
            throw new IOException("Expected JSON object.");
        }
        return (Map<String, Object>) value;
    }

    private static final class Parser {
        private final String text;
        private int index;

        private Parser(String text) {
            this.text = text;
        }

        private boolean isEnd() {
            return index >= text.length();
        }

        private char peek() {
            return text.charAt(index);
        }

        private char next() {
            return text.charAt(index++);
        }

        private void skipWhitespace() {
            while (!isEnd()) {
                char c = peek();
                if (c == ' ' || c == '\n' || c == '\r' || c == '\t') {
                    index++;
                } else {
                    break;
                }
            }
        }

        private Object parseValue() throws IOException {
            skipWhitespace();
            if (isEnd()) {
                throw new IOException("Unexpected end of JSON.");
            }

            char c = peek();
            if (c == '{') {
                return parseObject();
            }
            if (c == '[') {
                return parseArray();
            }
            if (c == '"') {
                return parseString();
            }
            if (c == 't' || c == 'f') {
                return parseBoolean();
            }
            if (c == 'n') {
                return parseNull();
            }
            if (c == '-' || (c >= '0' && c <= '9')) {
                return parseNumber();
            }

            throw new IOException("Invalid JSON at position " + index + ".");
        }

        private Map<String, Object> parseObject() throws IOException {
            Map<String, Object> object = new LinkedHashMap<>();
            expect('{');
            skipWhitespace();

            if (peek() == '}') {
                index++;
                return object;
            }

            while (true) {
                skipWhitespace();
                String key = parseString();
                skipWhitespace();
                expect(':');
                Object value = parseValue();
                object.put(key, value);
                skipWhitespace();

                char c = next();
                if (c == '}') {
                    break;
                }
                if (c != ',') {
                    throw new IOException("Expected ',' or '}' in object at position " + index + ".");
                }
            }

            return object;
        }

        private ArrayList<Object> parseArray() throws IOException {
            ArrayList<Object> array = new ArrayList<>();
            expect('[');
            skipWhitespace();

            if (peek() == ']') {
                index++;
                return array;
            }

            while (true) {
                array.add(parseValue());
                skipWhitespace();

                char c = next();
                if (c == ']') {
                    break;
                }
                if (c != ',') {
                    throw new IOException("Expected ',' or ']' in array at position " + index + ".");
                }
            }

            return array;
        }

        private String parseString() throws IOException {
            expect('"');
            StringBuilder sb = new StringBuilder();

            while (!isEnd()) {
                char c = next();
                if (c == '"') {
                    return sb.toString();
                }
                if (c == '\\') {
                    if (isEnd()) {
                        throw new IOException("Unterminated escape sequence.");
                    }
                    char escaped = next();
                    switch (escaped) {
                        case '"' -> sb.append('"');
                        case '\\' -> sb.append('\\');
                        case '/' -> sb.append('/');
                        case 'b' -> sb.append('\b');
                        case 'f' -> sb.append('\f');
                        case 'n' -> sb.append('\n');
                        case 'r' -> sb.append('\r');
                        case 't' -> sb.append('\t');
                        case 'u' -> {
                            if (index + 4 > text.length()) {
                                throw new IOException("Invalid unicode escape.");
                            }
                            String hex = text.substring(index, index + 4);
                            index += 4;
                            sb.append((char) Integer.parseInt(hex, 16));
                        }
                        default -> throw new IOException("Invalid escape character: " + escaped);
                    }
                } else {
                    sb.append(c);
                }
            }

            throw new IOException("Unterminated string.");
        }

        private Boolean parseBoolean() throws IOException {
            if (matchLiteral("true")) {
                return Boolean.TRUE;
            }
            if (matchLiteral("false")) {
                return Boolean.FALSE;
            }
            throw new IOException("Invalid boolean at position " + index + ".");
        }

        private Object parseNull() throws IOException {
            if (matchLiteral("null")) {
                return null;
            }
            throw new IOException("Invalid null literal at position " + index + ".");
        }

        private Number parseNumber() throws IOException {
            int start = index;
            if (peek() == '-') {
                index++;
            }
            consumeDigits();
            if (!isEnd() && peek() == '.') {
                index++;
                consumeDigits();
            }
            if (!isEnd() && (peek() == 'e' || peek() == 'E')) {
                index++;
                if (!isEnd() && (peek() == '+' || peek() == '-')) {
                    index++;
                }
                consumeDigits();
            }

            String numberText = text.substring(start, index);
            if (numberText.contains(".") || numberText.contains("e") || numberText.contains("E")) {
                return Double.parseDouble(numberText);
            }
            return Long.parseLong(numberText);
        }

        private void consumeDigits() throws IOException {
            if (isEnd() || !Character.isDigit(peek())) {
                throw new IOException("Invalid number at position " + index + ".");
            }
            while (!isEnd() && Character.isDigit(peek())) {
                index++;
            }
        }

        private boolean matchLiteral(String literal) {
            if (!text.startsWith(literal, index)) {
                return false;
            }
            index += literal.length();
            return true;
        }

        private void expect(char expected) throws IOException {
            skipWhitespace();
            if (isEnd() || next() != expected) {
                throw new IOException("Expected '" + expected + "' at position " + index + ".");
            }
        }
    }
}
