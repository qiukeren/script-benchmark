package org.benchmark.model;

import lombok.Data;

@Data
public class Output {

    public Output(Language language, String runtime, ScriptFile scriptFileMeta, Long counter, Long totalNs) {
        this.hostLanguage = System.getProperty("java.vendor") + " " + System.getProperty("java.version");
        this.language = language.getLanguage();
        this.runtime = runtime;
        this.script = scriptFileMeta.getName();
        this.parameter = scriptFileMeta.getParameter();
        this.counter = counter;
        this.totalNs = totalNs;
        this.avgMicroSec = totalNs / 1000 / counter;
    }

    private String hostLanguage;
    private String language;
    private String runtime;

    private String script;

    private String parameter;

    private Long counter;

    private Long totalNs;

    private Long avgMicroSec;
}
