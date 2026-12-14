package net.testmaster7.legacy;
import java.util.*;
import java.nio.file.*;

public class Check {
    public static void main(String[] args) throws Exception {
        Path file = Files.createTempDirectory("legacy").resolve("settings");
        var prefs = new Settings(file);
        assert prefs.enabled && prefs.region.equals("NAC");
        var options = List.of(new Settings.Route("[NAE] East", 5),
            new Settings.Route("[NAC] Dallas", 37), new Settings.Route("[NAC] Central", 19),
            new Settings.Route("[NAC] Offline", -1), new Settings.Route("Random", 4));
        assert prefs.best(options) == 2;
        prefs.select("NAE");
        assert prefs.best(options) == 0;
        prefs.select("Miami");
        assert prefs.best(options) == -1;
        assert prefs.best(List.of(new Settings.Route("[MIAMI] Test", 20))) == 0;
        prefs.select("NAW");
        prefs.toggle();
        prefs = new Settings(file);
        assert !prefs.enabled && prefs.region.equals("NAW");
        assert prefs.best(List.of(new Settings.Route("[NAW] Test", 12))) == -1;
        Files.writeString(file,"region=nope\n");
        assert new Settings(file).region.equals("NAC");
        System.out.println("PASS regional selection, invalid pings, toggle, config");
    }
}
