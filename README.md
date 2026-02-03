[![CI](https://github.com/JoaoGabrielCarvalhoL/audiopulse/actions/workflows/ci.yml/badge.svg)](https://github.com/JoaoGabrielCarvalhoL/audiopulse/actions/workflows/ci.yml)

## About AudioPulse

**AudioPulse** is a lightweight, containerized backend application built with **Spring Boot** designed for on-demand audio processing and extraction.  
It provides a robust foundation for handling audio content by integrating **FFmpeg**, **Python 3**, and **yt-dlp** directly inside a Docker container.

### Purpose & Motivation
The project aims to simplify audio content handling:
- Download audio/video/shorts sources from YouTube
- Expose APIs for integration with other services

By containerizing the application, AudioPulse ensures that **all environment dependencies are preinstalled**, making deployment, CI, and production setups seamless.

### Features
- 🚀 Ready-to-use Docker environment with FFmpeg, Python 3, and yt-dlp installed
- 🛠 Clean architecture leveraging Spring Boot services, controllers, and domain layers
- 🔄 Portable and reproducible: works identically in local development, CI pipelines, or production
- 🔧 Extensible: easily add endpoints for downloading, converting, streaming, or processing audio.

## Setup / Contributing

1. Clone the repository
2. Build the project with Maven
3. Build Docker image: `docker build --no-cache -t audiopulse:latest .`
4. Run Docker container: `docker run -p 8080:8080 audiopulse:latest`