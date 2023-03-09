package org.benchmark;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import org.benchmark.model.Language;
import org.benchmark.model.Output;
import org.benchmark.model.ScriptRuntime;
import org.python.core.Options;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.script.Compilable;
import javax.script.CompiledScript;
import javax.script.ScriptEngine;
import javax.script.ScriptEngineManager;
import java.io.File;
import java.io.FileNotFoundException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;


public class Main {

    private static final Logger log = LoggerFactory.getLogger(Main.class);

    private static final Long timeout = 10L * 1000 * 1000 * 1000;
    private static final Long repeatTime = 1000L;

    private static final List<ScriptRuntime> SCRIPT_RUNTIMES =
            Arrays.asList(
                    new ScriptRuntime("javascript", "nashorn"),
                    new ScriptRuntime("lua", "luaj"),
                    new ScriptRuntime("python", "jython")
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

    public static void main(String[] args) throws FileNotFoundException {
        List<Output> outputs = new ArrayList<>();

        Options.importSite = false;

        String meta = loadMeta();

        Gson gson = new Gson();
        List<Language> languages = gson.fromJson(meta, new TypeToken<List<Language>>() {
        }.getType());

        languages.forEach(language -> {
            language.getScripts().forEach(scriptMeta -> {
                SCRIPT_RUNTIMES.forEach(scriptRuntime -> {
                    if (language.getLanguage().equals(scriptRuntime.getLanguage())) {
                        try {
                            String scriptString = load(language.getLanguage(), scriptMeta.getScript());

                            long scriptRepeat = 1;
                            long scriptStart = System.nanoTime();
                            long scriptEnd = 0;

                            for (scriptRepeat = 1; ; scriptRepeat++) {

                                ScriptEngineManager factory = new ScriptEngineManager();
                                ScriptEngine s = factory.getEngineByName(language.getLanguage());
                                Compilable compilable = ((Compilable) s);
                                CompiledScript actualScript = compilable.compile(scriptString);

                                actualScript.eval();

                                scriptEnd = System.nanoTime();
                                if ((scriptEnd - scriptStart) > timeout || scriptRepeat >= repeatTime) {
                                    break;
                                }
                            }
                            Output o = new Output(language, scriptRuntime.getRuntime(), scriptMeta, scriptRepeat, scriptEnd - scriptStart);
                            outputs.add(o);

                        } catch (Exception e) {
                            e.printStackTrace();
                        }

                        try {
                            String script = load(language.getLanguage(), scriptMeta.getScript());

                            CompiledScript actualScript;
                            ScriptEngineManager factory = new ScriptEngineManager();
                            ScriptEngine s = factory.getEngineByName(language.getLanguage());
                            Compilable compilable = ((Compilable) s);
                            actualScript = compilable.compile(script);


                            long scriptRepeat = 1;
                            long scriptStart = System.nanoTime();
                            long scriptEnd = 0;


                            for (scriptRepeat = 1; ; scriptRepeat++) {

                                actualScript.eval();

                                scriptEnd = System.nanoTime();
                                if ((scriptEnd - scriptStart) > timeout || scriptRepeat >= repeatTime) {
                                    break;
                                }
                            }

                            Output o = new Output(language, scriptRuntime.getRuntime() + "-cache", scriptMeta, scriptRepeat, scriptEnd - scriptStart);
                            outputs.add(o);

                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                });
            });
        });

        Gson g = new Gson();
        outputs.forEach(o -> log.info("{}", g.toJson(o)));
    }
}