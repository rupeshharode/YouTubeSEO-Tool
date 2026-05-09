package com.youtudeseo.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.youtudeseo.model.Video;
import com.youtudeseo.service.thumbnailService;
import com.youtudeseo.service.VideoDetailService;

@Controller
public class videoDetailController {
    
    @Autowired
    private thumbnailService thumbnailService;
    
    @Autowired
    private VideoDetailService videoDetailService;
    
    @Value("${youtube.api.key}")
    private String apiKey;
    
    private boolean isApiKeyValid() {
        return apiKey != null && !apiKey.isBlank();
    }
    
    @GetMapping("/getvideodetails")
    public String getVideoDetails(
            @RequestParam(name = "videoUrl", required = false) String videoUrl, 
            Model model) {
        
        // Validate input
        if (videoUrl == null || videoUrl.isBlank()) {
            model.addAttribute("error", "Please enter a YouTube video URL.");
            return "videodetail";
        }
        
        // Check API key
        if (!isApiKeyValid()) {
            model.addAttribute("error", "API key is not configured. Please set youtube.api.key in application.properties.");
            return "videodetail";
        }
        
        try {
            // Extract video ID from URL
            String videoId = thumbnailService.extractvedioId(videoUrl);
            if (videoId == null) {
                model.addAttribute("error", "Invalid YouTube URL. Please check and try again.");
                return "videodetail";
            }
            
            // Fetch video details using VideoDetailService
            Video videoDetails = videoDetailService.getVideoDetails(videoId);
            
            if (videoDetails != null) {
                model.addAttribute("video", videoDetails);
                model.addAttribute("success", true);
            } else {
                model.addAttribute("error", "Could not fetch video details. Video may not exist or API limit reached.");
            }
            
        } catch (Exception e) {
            System.err.println("Error fetching video details: " + e.getMessage());
            e.printStackTrace();
            model.addAttribute("error", "An error occurred: " + e.getMessage());
        }
        
        return "videodetail";
    }
}
