package br.com.audiopulse.util;

import br.com.audiopulse.exception.BusinessException;

import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;

public class URLSanitizer {

    private static final String YOUTUBE_WATCH_URL =
            "https://www.youtube.com/watch?v=";

    private URLSanitizer() {}

    public static String sanitize(String url) {
        if (url == null || url.isBlank()) {
            throw new BusinessException("The url cannot be null or blank.");
        }

        URI uri;

        try {
            uri = URI.create(url);
        } catch (IllegalArgumentException exception) {
            throw new BusinessException("Invalid URL.");
        }

        String videoId = extractVideoId(uri);

        if (videoId == null || videoId.isBlank()) {
            throw new BusinessException("YouTube video id not found.");
        }

        if (videoId.length() != 11) {
            throw new BusinessException("Invalid YouTube video id.");
        }

        return String.format("%s%s", YOUTUBE_WATCH_URL, videoId);
    }

    private static String extractVideoId(URI uri) {
        String host = uri.getHost();
        if (host == null) return null;

        if (host.equals("youtu.be")) {
            String path = uri.getPath();
            return path != null && path.length() > 1 ? path.substring(1) : null;
        }

        if (uri.getPath() != null && uri.getPath().startsWith("/shorts/")) {
            String shortsId = uri.getPath().substring("/shorts/".length());
            int q = shortsId.indexOf('?');
            return q > 0 ? shortsId.substring(0, q) : shortsId;
        }

        if (!isYoutubeHost(host)) return null;

        String query = uri.getQuery();
        if (query == null) return null;

        for (String param : query.split("&")) {
            String[] pair = param.split("=", 2);
            if (pair.length == 2 && "v".equals(pair[0])) {
                return URLDecoder.decode(pair[1], StandardCharsets.UTF_8);
            }
        }
        return null;
    }

    private static boolean isYoutubeHost(String host) {
        return host.equals("youtube.com")
                || host.equals("www.youtube.com")
                || host.equals("m.youtube.com");
    }
}
