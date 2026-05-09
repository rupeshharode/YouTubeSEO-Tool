package com.youtudeseo.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import com.youtudeseo.model.Video;

@Service
public class VideoDetailService {
    
    private WebClient webClient = WebClient.create();
    
    @Value("${youtube.api.key}")
    private String apiKey;
    
    @Value("${youtube.api.baseurl}")
    private String apiBaseUrl;
    
    public Video getVideoDetails(String videoId) {
        if (videoId == null || apiKey == null) {
            return null;
        }
        
        try {
            String url = apiBaseUrl + "?part=snippet,statistics&id=" + videoId + "&key=" + apiKey;
            String response = webClient.get()
                .uri(url)
                .retrieve()
                .bodyToMono(String.class)
                .block();
            
            return parseVideoResponse(response, videoId);
        } catch (Exception e) {
            System.err.println("Error fetching video details: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }
    
    private Video parseVideoResponse(String response, String videoId) {
        try {
            // Parse JSON response
            String title = extractJsonValue(response, "\"title\"");
            String description = extractJsonValue(response, "\"description\"");
            String channelTitle = extractJsonValue(response, "\"channelTitle\"");
            String publishedAt = extractJsonValue(response, "\"publishedAt\"");
            
            return Video.builder()
                .id(videoId)
                .title(title != null && !title.isEmpty() ? title : "Untitled")
                .description(description != null && !description.isEmpty() ? description : "No description available")
                .channelTitle(channelTitle != null && !channelTitle.isEmpty() ? channelTitle : "Unknown Channel")
                .publishedAt(publishedAt)
                .thumbnailUrl("https://img.youtube.com/vi/" + videoId + "/maxresdefault.jpg")
                .build();
        } catch (Exception e) {
            System.err.println("Error parsing video response: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }
    
    private String extractJsonValue(String json, String key) {
        try {
            int keyIndex = json.indexOf(key);
            if (keyIndex == -1) return "";
            
            int colonIndex = json.indexOf(":", keyIndex);
            int startIndex = json.indexOf("\"", colonIndex) + 1;
            int endIndex = json.indexOf("\"", startIndex);
            
            if (startIndex > 0 && endIndex > startIndex) {
                String value = json.substring(startIndex, endIndex);
                // Unescape JSON string
                return value.replace("\\\"", "\"").replace("\\n", "\n").replace("\\r", "\r").replace("\\\\", "\\");
            }
        } catch (Exception e) {
            System.err.println("Error extracting JSON value for key: " + key);
        }
        return "";
    }
}
