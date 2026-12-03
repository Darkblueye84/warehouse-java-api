package com.vcaggiula.warehouse.api;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class Router {
    private static final String ATTR_PARAMS = "router.pathParams";

    private final ConcurrentHashMap<Pattern, Route> routes = new ConcurrentHashMap<>();

    public void get(String path, HttpHandler handler) {
        register("GET", path, handler);
    }

    public void put(String path, HttpHandler handler) {
        register("PUT", path, handler);
    }

    public void post(String path, HttpHandler handler) {
        register("POST", path, handler);
    }

    public void delete(String path, HttpHandler handler) {
        register("DELETE", path, handler);
    }

    public void attach(HttpServer server) {
        server.createContext("/", exchange -> {
            String method = exchange.getRequestMethod();
            String path = exchange.getRequestURI().getPath();
            if (path.endsWith("/") && path.length() > 1) {
                path = path.substring(0, path.length() - 1);
            }
            for (var entry : routes.entrySet()) {
                Route route = entry.getValue();
                if (!route.method.equalsIgnoreCase(method)) {
                    continue;
                }
                Matcher m = entry.getKey().matcher(path);
                if (m.matches()) {
                    Map<String, String> params = route.extractParams(m);
                    exchange.setAttribute(ATTR_PARAMS, params);
                    route.handler.handle(exchange);
                    return;
                }
            }
            HttpSupport.sendJson(exchange, 404, Map.of("error", "Not Found", "path", path));
        });
    }

    private void register(String method, String pathTemplate, HttpHandler handler) {
        Pattern pattern = Pattern.compile(templateToRegex(pathTemplate));
        routes.put(pattern, new Route(method, handler, pathTemplate));
    }

    private static String templateToRegex(String template) {
        StringBuilder sb = new StringBuilder("^");
        for (int i = 0; i < template.length(); i++) {
            char c = template.charAt(i);
            if (c == '{') {
                int end = template.indexOf('}', i);
                String name = template.substring(i + 1, end);
                sb.append("(?<").append(name).append(">[^/]+)");
                i = end;
            } else if ("/".indexOf(c) >= 0 || c == '-' || c == '.') {
                sb.append(Pattern.quote(String.valueOf(c)));
            } else {
                sb.append(c);
            }
        }
        sb.append("$");
        return sb.toString();
    }

  @SuppressWarnings("unchecked")
  public static String pathParam(HttpExchange exchange, String name) {
    Map<String, String> params = (Map<String, String>) exchange.getAttribute(ATTR_PARAMS);
    if (params == null || !params.containsKey(name)) {
      throw new IllegalStateException("Missing path param: " + name);
    }
    return params.get(name);
  }

    private record Route(String method, HttpHandler handler, String template) {
        Map<String, String> extractParams(Matcher m) {
            Map<String, String> params = new java.util.HashMap<>();
            Pattern namePattern = Pattern.compile("\\{(\\w+)\\}");
            Matcher nm = namePattern.matcher(template);
            while (nm.find()) {
                String key = nm.group(1);
                params.put(key, m.group(key));
            }
            return params;
        }
    }
}