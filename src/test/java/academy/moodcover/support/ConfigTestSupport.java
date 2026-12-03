package academy.moodcover.support;

import academy.moodcover.config.CliOptions;
import academy.moodcover.config.ConfigResolver;
import academy.moodcover.render.RenderConfig;
import picocli.CommandLine;

public final class ConfigTestSupport {

    private ConfigTestSupport() {}

    public static RenderConfig load(String... args) {
        CliOptions options = new CliOptions();
        new CommandLine(options).parseArgs(args);
        return ConfigResolver.resolve(options);
    }
}
