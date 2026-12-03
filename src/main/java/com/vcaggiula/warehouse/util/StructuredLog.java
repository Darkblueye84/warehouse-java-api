package com.vcaggiula.warehouse.util;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

public final class StructuredLog {
    private static final Logger LOG = Logger.getLogger("warehouse-api");

    private StructuredLog() {}

    public static void info(String event, Map<String, Object> fields) {
        LOG.log(Level.INFO, Jsons.toJson(merge(event, fields)));
    }

    public static void warn(String event, Map<String, Object> fields) {
        LOG.log(Level.WARNING, Jsons.toJson(merge(event, fields)));
    }

    public static void error(String event, Map<String, Object> fields) {
        LOG.log(Level.SEVERE, Jsons.toJson(merge(event, fields)));
    }

    private static Map<String, Object> merge(String event, Map<String, Object> fields) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("ts", Instant.now().toString());
        m.put("event", event);
        if (fields != null) {
            m.putAll(fields);
        }
        return m;
    }
}