package com.thoyee.swing.app.utils;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

public class HttpUtil {
    private static final HttpClient httpClient = HttpClient.newHttpClient();
    public static String doGet(String url, Map<String,Object> queryParams) throws Exception {
        if (queryParams != null && !queryParams.isEmpty()) {
            url += "?"+queryParams.keySet().stream().map(key -> {
                Object o = queryParams.get(key);
                if (o != null) {
                    return key+"="+o;
                }
                return null;
            }).filter(Objects::nonNull)
                    .collect(Collectors.joining("&"));
        }
        HttpRequest request = HttpRequest.newBuilder()
                .GET().uri(URI.create(url))
                .build();
        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() == 200) {
            return response.body();
        }
        return null;
    }
}
