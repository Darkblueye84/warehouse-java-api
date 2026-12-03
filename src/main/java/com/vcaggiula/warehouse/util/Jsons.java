package com.vcaggiula.warehouse.util;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonSyntaxException;

public final class Jsons {
    private static final Gson GSON = new GsonBuilder().serializeNulls().create();

    private Jsons() {}

    public static Gson gson() {
        return GSON;
    }

    public static String toJson(Object value) {
        return GSON.toJson(value);
    }

    public static <T> T fromJson(String json, Class<T> type) {
        try {
            return GSON.fromJson(json, type);
        } catch (JsonSyntaxException e) {
            throw new IllegalArgumentException("Invalid JSON body: " + e.getMessage());
        }
    }
}