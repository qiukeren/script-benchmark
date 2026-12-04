package org.benchmark;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import org.apache.commons.lang3.StringUtils;
import org.benchmark.model.Language;
import org.benchmark.model.Output;
import org.benchmark.model.ScriptRuntime;
import org.codehaus.groovy.tools.GroovyClass;
import org.openjdk.nashorn.api.scripting.NashornException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.script.*;
import java.io.File;
import java.io.FileNotFoundException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.List;
import java.util.Map;


public class Main {

    private static final Logger log = LoggerFactory.getLogger(Main.class);

    private static Long maxTimeout = 10L * 1000 * 1000 * 1000;
    private static Long maxRound = 1000L;

    private static final List<ScriptRuntime> SCRIPT_RUNTIMES = Arrays.asList(
            new ScriptRuntime("javascript", "nashorn", NashornException.class.getPackage().getImplementationVersion()),
            new ScriptRuntime("groovy", "groovy", GroovyClass.class.getPackage().getImplementationVersion())
    );

    private static String loadMeta() throws FileNotFoundException {
        String scriptDir = System.getProperty("scriptDir");

        if (!"".equals(scriptDir)) {
            scriptDir = System.getProperty("user.dir");
        }

        Path filePath = Paths.get(scriptDir, "./scripts/", "meta.json");

        File file = new File(filePath.toUri());

        return new java.util.Scanner(file, "UTF8").useDelimiter("\\Z").next();
    }

    private static String load(String language, String script) throws FileNotFoundException {
        String scriptDir = System.getProperty("scriptDir");

        if (!"".equals(scriptDir)) {
            scriptDir = System.getProperty("user.dir");
        }

        Path filePath = Paths.get(scriptDir, "./scripts/", language, script);

        File file = new File(filePath.toUri());

        return new java.util.Scanner(file, "UTF8").useDelimiter("\\Z").next();
    }

    public static void printEnv() {
        List<ScriptEngineFactory> factories = new ScriptEngineManager().getEngineFactories();
        factories.forEach(factory -> {
            log.info("loaded engines: {}/{}/{}/{}", factory.getEngineName(), factory.getEngineVersion(), factory.getLanguageName(), factory.getLanguageVersion());
        });
        Map<String, String> envs = System.getenv();
        envs.forEach((k, v) -> {
            log.info("ENV {} {}", k, v);
        });
    }

    public static void main(String[] args) throws FileNotFoundException {
        printEnv();
        if (!"1".equals(System.getenv("SKIP_ENGINE"))) {
            try {
                EngineBench.run();
            } catch (Throwable t) {
                log.error("engine bench failed", t);
            }
        }
        if (!"1".equals(System.getenv("SKIP_LANGUAGE_BENCH"))) {
            try {
                LanguageBench.run();
            } catch (Throwable t) {
                log.error("language bench failed", t);
            }
        }
        if (!StringUtils.isEmpty(System.getenv("MAX_SECOND"))) {
            maxTimeout = Long.parseLong(System.getenv("MAX_SECOND")) * 1000 * 1000 * 1000;
        }
        if (!StringUtils.isEmpty(System.getenv("MAX_ROUND"))) {
            maxRound = Long.parseLong(System.getenv("MAX_ROUND"));
        }

        if ("1".equals(System.getenv("SKIP_MATRIX"))) {
            return;
        }

        final ScriptEngineManager factory = new ScriptEngineManager();

        String meta = loadMeta();

        Gson g = new Gson();
        List<Language> languages = g.fromJson(meta, new TypeToken<List<Language>>() {
        }.getType());

        languages.forEach(language -> {
            language.getScripts().forEach(scriptMeta -> {
                SCRIPT_RUNTIMES.forEach(scriptRuntime -> {
                    if (language.getLanguage().equals(scriptRuntime.getLanguage())) {
                        try {
                            String scriptString = load(language.getLanguage(), scriptMeta.getScript());

                            long scriptRepeat;
                            final long scriptStart = System.nanoTime();
                            long scriptEnd;

                            for (scriptRepeat = 1; ; scriptRepeat++) {

                                ScriptEngine s = factory.getEngineByName(scriptRuntime.getRuntime());

                                s.eval(scriptString);

                                scriptEnd = System.nanoTime();
                                if ((scriptEnd - scriptStart) > maxTimeout || scriptRepeat >= maxRound) {
                                    break;
                                }
                            }
                            Output o = new Output(language, scriptRuntime, false, scriptMeta, scriptRepeat, scriptEnd - scriptStart);
                            log.info("OUTPUT {}", g.toJson(o));

                        } catch (Exception e) {
                            log.info("{} {} {}", language, scriptRuntime, scriptMeta);
                            e.printStackTrace();
                        }

                        try {
                            String script = load(language.getLanguage(), scriptMeta.getScript());

                            CompiledScript actualScript;
                            ScriptEngine s = factory.getEngineByName(scriptRuntime.getRuntime());
                            Compilable compilable = ((Compilable) s);
                            actualScript = compilable.compile(script);


                            long scriptRepeat;
                            final long scriptStart = System.nanoTime();
                            long scriptEnd;


                            for (scriptRepeat = 1; ; scriptRepeat++) {

                                actualScript.eval();

                                scriptEnd = System.nanoTime();
                                if ((scriptEnd - scriptStart) > maxTimeout || scriptRepeat >= maxRound) {
                                    break;
                                }
                            }
                            log.info("{}", s.getClass().getName());
                            Output o = new Output(language, scriptRuntime, true, scriptMeta, scriptRepeat, scriptEnd - scriptStart);
                            log.info("OUTPUT {}", g.toJson(o));
                        } catch (Exception e) {
                            log.info("{} {} {}", language, scriptRuntime, scriptMeta);
                            e.printStackTrace();
                        }
                    }
                });
            });
        });


    }
}