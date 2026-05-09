# YouTube SEO Tool

A Spring Boot web application that helps with YouTube video SEO analysis and optimization. This tool allows users to extract video details, thumbnails, tags, and related videos using the YouTube Data API v3.

## Features

- **Video Details Extraction**: Get comprehensive information about any YouTube video including title, description, view count, like count, and more.
- **Thumbnail Preview**: Extract and preview high-quality thumbnails from YouTube video URLs.
- **Tag Analysis**: Analyze and suggest relevant tags for better video discoverability.
- **Related Videos**: Find related videos to understand competition and trends.

## Prerequisites

- Java 21 or higher
- Maven 3.6+
- YouTube Data API v3 Key (from Google Developers Console)

## Installation

1. Clone the repository:
   ```bash
   git clone https://github.com/rupeshharode/youtubeseo.git
   cd youtubeseo
   ```

2. Configure your YouTube API Key:
   - Copy `.env.example` to `.env`
   - Add your YouTube Data API v3 key to the `.env` file:
     ```
     YOUTUBE_API_KEY=your_actual_api_key_here
     ```

3. Build the project:
   ```bash
   mvn clean install
   ```

## Configuration

The application uses the following configuration properties (defined in `src/main/resources/application.properties`):

- `spring.application.name=youtubeseo`
- `youtube.api.key=${YOUTUBE_API_KEY}` (loaded from environment variable)
- `youtube.api.baseurl=https://www.googleapis.com/youtube/v3/videos`
- `youtube.api.max.related.videos=5`
- `server.port=8888`

## Running the Application

1. Start the application:
   ```bash
   mvn spring-boot:run
   ```

2. Open your browser and navigate to `http://localhost:8888`

## Usage

1. **Home Page**: Overview of the application
2. **Thumbnails**: Enter a YouTube video URL to extract and preview thumbnails
3. **Video Details**: Enter a YouTube video URL to get detailed analytics and SEO information

## API Key Setup

To use this application, you need a YouTube Data API v3 key:

1. Go to the [Google Developers Console](https://console.developers.google.com/)
2. Create a new project or select an existing one
3. Enable the YouTube Data API v3
4. Create credentials (API Key)
5. Add the API key to your `.env` file as `YOUTUBE_API_KEY`

## Project Structure

```
src/
├── main/
│   ├── java/com/youtudeseo/
│   │   ├── YoutubeseoApplication.java
│   │   ├── controller/
│   │   │   ├── pageController.java
│   │   │   └── videoDetailController.java
│   │   ├── model/
│   │   │   ├── searchVideo.java
│   │   │   └── Video.java
│   │   └── service/
│   │       ├── tagService.java
│   │       ├── thumbnailService.java
│   │       └── VideoDetailService.java
│   └── resources/
│       ├── application.properties
│       ├── static/css/
│       └── templates/
└── test/
    └── java/com/youtudeseo/
        └── YoutubeseoApplicationTests.java
```

## Technologies Used

- **Spring Boot 4.0.6**: Framework for building the web application
- **Thymeleaf**: Server-side Java template engine
- **Spring WebFlux**: For reactive web programming and HTTP client
- **Jackson**: JSON processing library
- **Lombok**: Java library to reduce boilerplate code
- **Maven**: Dependency management and build tool

## Contributing

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/AmazingFeature`)
3. Commit your changes (`git commit -m 'Add some AmazingFeature'`)
4. Push to the branch (`git push origin feature/AmazingFeature`)
5. Open a Pull Request

## Security

- API keys and sensitive credentials are externalized using environment variables
- Never commit API keys or sensitive data to version control
- Use `.env` files for local development (already in `.gitignore`)

## License

This project is licensed under the MIT License - see the LICENSE file for details.

## Acknowledgments

- YouTube Data API v3 for providing video data
- Spring Boot community for excellent documentation and support