package org.benchmark.model;

import lombok.Data;

@Data
public class ScriptRuntime {
    private String language;
    private String runtime;

    private String version;

    public ScriptRuntime(String language, String runtime, String version) {
        this.language = language;
        this.runtime = runtime;
        this.version = version;
    }

    public ScriptRuntime(String language, String runtime, boolean cached) {
        this.language = language;
        this.runtime = runtime;
    }

}
