package org.example;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;

public class Main {
    public static final Logger LOGGER = LoggerFactory.getLogger("neoscripts");

    public static void main(String[] args) {
        LuaManager manager = new LuaManager();
        //TIP Press <shortcut actionId="ShowIntentionActions"/> with your caret at the highlighted text
        // to see how IntelliJ IDEA suggests fixing it.
        for (String arg : args) {
            manager.executeScript(new File(arg));
        }
    }
}