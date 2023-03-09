package org.benchmark.model;

import lombok.Data;

import java.util.List;


@Data
public class Language {
    private String language;
    private List<ScriptFile> scripts;
}
