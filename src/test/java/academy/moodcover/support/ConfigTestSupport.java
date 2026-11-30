package academy.moodcover.support;

import academy.moodcover.config.ConfigLoader;
import academy.moodcover.render.RenderConfig;
import picocli.CommandLine;

public final class ConfigTestSupport {

    private ConfigTestSupport() {}

    public static RenderConfig load(String... args) {
        ConfigLoader loader = new ConfigLoader();
        new CommandLine(loader).parseArgs(args);
        return loader.resolve();
    }
}
