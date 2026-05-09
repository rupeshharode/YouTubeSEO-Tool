package com.youtudeseo.service;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.springframework.stereotype.Service;

@Service
public class thumbnailService {
 public String extractvedioId(String url){
    if(url.matches("^[a-zA-Z-0-9_-]{11}$")) {
        return url;
    }
    String pattern[]={
        "https?://(?:www\\.)?youtube\\.com/watch\\?v=([a-zA-Z0-9_-]{11})",
        "https?://youtu\\.be/([a-zA-Z0-9_-]{11})",
        "https?://(?:www\\.)?youtube\\.com/embed/([a-zA-Z0-9_-]{11})"
    };
    for(String p:pattern){
       Matcher m= Pattern.compile(p).matcher(url);
        if(m.find()){
            return m.group(1);
        }
    }
    return null;
 }
 
}
