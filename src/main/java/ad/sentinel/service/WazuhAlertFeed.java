package ad.sentinel.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

/** A bounded, sanitized snapshot refreshed by the SSH collector. */
public final class WazuhAlertFeed {
    public record Snapshot(Instant refreshed, List<String[]> rows) {
        public boolean recent() {
            return refreshed.plusSeconds(60).isAfter(Instant.now());
        }
    }

    private final Path file;

    public WazuhAlertFeed(String filename) {
        file = Path.of(filename);
    }

    public Snapshot read() throws IOException {
        try {
            List<String> lines = Files.readAllLines(file);
            if (lines.isEmpty() || lines.size() > 51) {
                throw new IOException("Invalid Wazuh snapshot size");
            }
            var rows = new ArrayList<String[]>();
            for (String line : lines.subList(1, lines.size())) {
                String[] fields = line.split("\\t", -1);
                if (fields.length != 3 || !fields[1].matches("[0-9]{1,2}") || !fields[2].matches("[0-9]+")) {
                    throw new IOException("Invalid Wazuh event row");
                }
                Instant eventTime = Instant.parse(fields[0]);
                rows.add(new String[]{eventTime.toString().replace('T', ' '), "L" + fields[1], "4625",
                        "Windows failed sign-in · Wazuh rule " + fields[2], "Redacted", "—", "WS01"});
            }
            return new Snapshot(Instant.parse(lines.get(0)), List.copyOf(rows));
        } catch (DateTimeParseException e) {
            throw new IOException("Invalid Wazuh event timestamp", e);
        }
    }
}
