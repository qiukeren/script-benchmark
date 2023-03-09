package org.benchmark.model;

import lombok.Data;

@Data
public class ScriptRuntime {
    private String language;
    private String runtime;

    private boolean cached;

    public ScriptRuntime(String language, String runtime) {
        this.language = language;
        this.runtime = runtime;
        this.cached = false;
    }

    public ScriptRuntime(String language, String runtime, boolean cached) {
        this.language = language;
        this.runtime = runtime;
        this.cached = cached;
    }

}
