//package org.benchmark;
//
//import javax.script.*;
//
//public class Main2 {
//    public static void main(String[] args) throws ScriptException {
//        ScriptEngineManager factory = new ScriptEngineManager();
//        ScriptEngine s = factory.getEngineByName("groovy");
//        Compilable compilable = ((Compilable) s);
//        CompiledScript actualScript = compilable.compile("1");
//        System.out.println(actualScript.eval());
//    }
//}
