package com.youtudeseo.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.youtudeseo.model.Video;
import com.youtudeseo.model.searchVideo;
import com.youtudeseo.service.tagService;
import com.youtudeseo.service.thumbnailService;

import org.springframework.ui.Model;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Controller
public class pageController {
    @GetMapping("/")
 public String index(){
     return "home";
 }
    @GetMapping("/thumbnail")
    public String thumbnails(){
        return "thumbnails";
    }
    @GetMapping("/videodetail")   
     public String video(){
        return "videodetail";

     }
     //to get thumbnail from youtube video url
     @Autowired
     thumbnailService thumbnailService;
    @GetMapping("/getthumbnail") 
    public String getthumbnail(@RequestParam(name = "videoUrl", required = false) String videoUrl, Model model){
        if (videoUrl == null || videoUrl.isBlank()) {
            model.addAttribute("error", "Please enter a YouTube video URL.");
            return "thumbnails";
        }

        String videoId = thumbnailService.extractvedioId(videoUrl);
        if (videoId != null) {
            String thumbnailUrl = "https://img.youtube.com/vi/" + videoId + "/maxresdefault.jpg";
            model.addAttribute("thumbnailresult", thumbnailUrl);
        } else {
            model.addAttribute("error", "Could not extract a valid YouTube video ID from the URL.");
        }
        return "thumbnails";
    }
    //to generate tags from video title and description
     @Value("${youtube.api.key}")
    private String apiKey; 
    public boolean isApiKeyValid() {
        return apiKey != null && !apiKey.isBlank();
    }
    @Autowired
    tagService tagService;

     @PostMapping("/generatetags")
 
    public String generatetags(@RequestParam(name="videoTitle", required = false) String videoTitle, Model model){
   if(videoTitle == null || videoTitle.isBlank()){
    model.addAttribute("error", "Please enter a video title.");
    return "home";
   }
    if (!isApiKeyValid()) {
     model.addAttribute("error", "API key is not configured. Please set the API key in application.properties.");
     return "home";
    }
    try {
        searchVideo result = tagService.searchvideo(videoTitle);
        System.out.println("Search result: " + result);
        if (result != null) {
            System.out.println("Primary video: " + result.getPrimaryVideo());
            System.out.println("Related videos: " + result.getRelatedVideos());
            model.addAttribute("primaryVideo", result.getPrimaryVideo());
            model.addAttribute("relatedVideos", result.getRelatedVideos());
            // Collect all tags from primary and related videos
            List<String> allTags = new ArrayList<>();
            if (result.getPrimaryVideo() != null && result.getPrimaryVideo().getTags() != null) {
                allTags.addAll(result.getPrimaryVideo().getTags());
            }
            if (result.getRelatedVideos() != null) {
                for (Video video : result.getRelatedVideos()) {
                    if (video != null && video.getTags() != null) {
                        allTags.addAll(video.getTags());
                    }
                }
            }
            // Remove duplicates
            List<String> uniqueTags = allTags.stream().distinct().collect(Collectors.toList());
            System.out.println("Unique tags: " + uniqueTags);
            model.addAttribute("tagsresult", uniqueTags);
        } else {
            model.addAttribute("error", "No results found for the given video title.");
        }
         return "home";
    } catch (Exception e) {
        System.out.println("Exception: " + e.getMessage());
        e.printStackTrace();
        model.addAttribute("error", "An error occurred while generating tags: " + e.getMessage());
    
        return "home";
    }
    
}


    
}
