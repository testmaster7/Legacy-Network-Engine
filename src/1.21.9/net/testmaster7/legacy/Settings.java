package net.testmaster7.legacy;

import java.io.IOException;
import java.nio.file.*;
import java.util.*;

final class Settings {
    static final List<String> REGIONS = List.of("NAC","NAE","NAW","Miami");
    record Route(String name, long ping) {}
    private final Path file;
    boolean enabled = true;
    String region = "NAC";
    String warning = "";

    Settings(Path file) {
        this.file = file;
        if (!Files.exists(file)) return;
        var p = new Properties();
        try (var in = Files.newInputStream(file)) {
            p.load(in);
            enabled = Boolean.parseBoolean(p.getProperty("enabled", "true"));
            if (REGIONS.contains(p.getProperty("region",""))) region = p.getProperty("region");
        } catch (IOException | IllegalArgumentException e) {
            warning = "Could not read settings";
        }
    }

    int best(List<Route> options) {
        if (!enabled) return -1;
        String tag = "[" + region + "]";
        int best = -1;
        for (int i=0; i<options.size(); i++) {
            Route r = options.get(i);
            if (r.ping < 0 || !r.name.regionMatches(true,0,tag,0,tag.length())) continue;
            if (best < 0 || r.ping < options.get(best).ping) best = i;
        }
        return best;
    }

    void toggle() { enabled = !enabled; save(); }
    void select(String value) {
        if (REGIONS.contains(value)) { region = value; save(); }
    }
    private void save() {
        try {
            Files.createDirectories(file.getParent());
            Path tmp = file.resolveSibling(file.getFileName()+".tmp");
            Files.writeString(tmp, "enabled="+enabled+"\nregion="+region+"\n");
            Files.move(tmp,file,StandardCopyOption.REPLACE_EXISTING);
            warning = "";
        } catch (IOException e) {
            warning = "Could not save settings";
        }
    }
}
