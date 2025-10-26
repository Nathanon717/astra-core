package astra.lang;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.LogManager;

import astra.core.Module;

public class Logger extends Module {
    private static Map<String, java.util.logging.Level> levels = new HashMap<>();
    static {
        levels.put("OFF", Level.OFF);
        levels.put("FINEST", Level.FINEST);
        levels.put("FINER", Level.FINER);
        levels.put("FINE", Level.FINE);
        levels.put("CONFIG", Level.CONFIG);
        levels.put("INFO", Level.INFO);
        levels.put("WARNING", Level.WARNING);
        levels.put("SEVERE", Level.SEVERE);
    }

    private java.util.logging.Logger logger = null;
    private Level logLevel = Level.ALL;

    public Logger(String level) {
        logLevel = levels.get(level);
    }

    public Logger() {
        logLevel = Level.ALL;
    }

    public void setAgent(astra.core.Agent agent) {
        super.setAgent(agent);
        logger = java.util.logging.Logger.getLogger(agent.name());
        logger.setLevel(logLevel);
    }

    @TERM public String OFF() { return "OFF"; }
    @TERM public String FINEST() { return "FINEST"; }
    @TERM public String FINER() { return "FINER"; }
    @TERM public String FINE() { return "FINE"; }
    @TERM public String CONFIG() { return "CONFIG"; }
    @TERM public String INFO() { return "FINEST"; }
    @TERM public String WARNING() { return "WARNING"; }
    @TERM public String SEVERE() { return "SEVERE"; }

    @ACTION
    public boolean setLevel(String level) {
        logger.setLevel(logLevel = levels.get(level));
        return true;
    }

    @ACTION
    public boolean setLogProperties(String file) {
        try {
            LogManager.getLogManager().readConfiguration(new FileInputStream(file));
        } catch (SecurityException e) {
            e.printStackTrace();
            return false;
        } catch (FileNotFoundException e) {
            e.printStackTrace();
            return false;
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
        return true;
    }

    @ACTION
    public boolean log(String level, String message) {
        logger.log(levels.get(level), message);
        return true;
    }

    @ACTION
    public boolean finer(String message) {
        return log("FINER", message);
    }

    @ACTION
    public boolean fine(String message) {
        return log("FINE", message);
    }

    @ACTION
    public boolean config(String message) {
        return log("CONFIG", message);
    }

    @ACTION
    public boolean info(String message) {
        return log("INFO", message);
    }

    @ACTION
    public boolean warning(String message) {
        return log("WARNING", message);
    }

    @ACTION
    public boolean severe(String message) {
        return log("SEVERE", message);
    }
}
