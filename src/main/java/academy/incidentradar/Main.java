package academy.incidentradar;

import academy.incidentradar.cli.CliArguments;
import picocli.CommandLine;

/** Точка входа в Incident Radar. */
public final class Main {

    private Main() {}

    public static void main(String[] args) {
        int exitCode = new CommandLine(new CliArguments()).execute(args);
        System.exit(exitCode);
    }
}
