package com.youtudeseo.service;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import com.youtudeseo.model.Video;
import com.youtudeseo.model.searchVideo;

import lombok.Data;

@Service
public class tagService {
    private WebClient webClient = WebClient.create();
     @Value("${youtube.api.key}")
    private String apiKey;
    @Value("${youtube.api.baseurl}")
    private  String apiBaseUrl;
    @Value("${youtube.api.max.related.videos}")
    private int maxRelatedVideos ;


    public searchVideo searchvideo(String videoTitle) {
        List<String> vedioid = searchforvideo(videoTitle);
        if (vedioid.isEmpty()) {
            return searchVideo.builder()
                .primaryVideo(null)
                .relatedVideos(null)
                .build();
        }
        String primaryVideoId = vedioid.get(0);
        List<String> relatedVideoIds = vedioid.subList(1, Math.min(vedioid.size(), maxRelatedVideos + 1));
        Video primaryVideo = getvideoById(primaryVideoId);
        List<Video> relatedVideos = new ArrayList<>();
        for(String videoId : relatedVideoIds){
            Video relatedVideo = getvideoById(videoId);
            if(relatedVideo != null){
                relatedVideos.add(relatedVideo);
            }
        }



        return searchVideo.builder()
            .primaryVideo(primaryVideo)
            .relatedVideos(relatedVideos)
            .build();
    }

    private List<String> searchforvideo(String videoTitle) {
        System.out.println("Searching for: " + videoTitle);
        searchapiResponse response = WebClient.builder().baseUrl(apiBaseUrl).build()
            .get()
            .uri(uriBuilder -> uriBuilder
                .path("/search")
                .queryParam("part", "snippet")
                .queryParam("q", videoTitle)
                .queryParam("type", "video")
                .queryParam("maxResults", maxRelatedVideos)
                .queryParam("key", apiKey)
                .build())
            .retrieve()
            .bodyToMono(searchapiResponse.class)
            .block();

        System.out.println("Search response: " + response);
        if (response == null || response.getItems() == null) {
            return Collections.emptyList();
        }
        List<String> videoIds = new ArrayList<>();
        for (searchVideoItem item : response.getItems()) {
            if (item != null && item.getId() != null) {
                videoIds.add(item.getId().getVideoId());
            }
        }
        System.out.println("Video IDs: " + videoIds);
        return videoIds;
    }
    private Video getvideoById(String videoId) {
        videoApiResponse response = WebClient.builder().baseUrl(apiBaseUrl).build()
            .get()
            .uri(uriBuilder -> uriBuilder
                .path("/videos")
                .queryParam("part", "snippet")
                .queryParam("id", videoId)
                .queryParam("key", apiKey)
                .build())
            .retrieve()
            .bodyToMono(videoApiResponse.class)
            .block();

        if (response == null || response.getItems() == null || response.getItems().isEmpty()) {
            return null;
        }
        Snippet snippet = response.getItems().get(0).getSnippet();
        return Video.builder()
            .id(videoId)
            .title(snippet.getTitle())
            .description(snippet.getDescription())
            .channelTitle(snippet.getChannelTitle())
            .publishedAt(snippet.getPublishedAt())
            .tags(snippet.getTags())
            .thumbnailUrl(getBestThumbnailUrl(snippet.getThumbnail()))
            .build();
       
    }
    @Data 
     static class searchapiResponse {
     List<searchVideoItem> items;
    }
    @Data
    static  class searchVideoItem {
        searchVideoId id;
    }
        @Data
     static class searchVideoId {
        String videoId;
    }
        @Data
     static class videoApiResponse {
     List<videoitem> items;

    }
    @Data
   static class videoitem{
        Snippet snippet;
    }
 @Data
  static  class Snippet {
        String title;
        String description;
        String channelTitle;
        String publishedAt;
        List<String> tags;
        Thumbnail thumbnail;
    }
    @Data
    static class Thumbnail {
        ThumbnailDetails maxres;
        ThumbnailDetails high;
        ThumbnailDetails medium;
        ThumbnailDetails _default;
    }
    @Data
   static  class ThumbnailDetails {
        String url;
    }

    private String getBestThumbnailUrl(Thumbnail thumbnail) {
        if (thumbnail == null) return null;
        if (thumbnail.getMaxres() != null) return thumbnail.getMaxres().getUrl();
        if (thumbnail.getHigh() != null) return thumbnail.getHigh().getUrl();
        if (thumbnail.getMedium() != null) return thumbnail.getMedium().getUrl();
        if (thumbnail.get_default() != null) return thumbnail.get_default().getUrl();
        return null;
    }

}
