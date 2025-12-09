package com.sesothogame.utils;

import javafx.scene.control.Button;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.scene.media.MediaView;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.control.Label;
import javafx.geometry.Pos;
import java.io.InputStream;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * MediaLoader - Handles loading and caching of images, videos, and other media
 * for the Sesotho Learning Game with support for async loading and caching
 */
public class MediaLoader {

    // Singleton instance
    private static MediaLoader instance;

    // Caches for performance
    private final Map<String, Image> imageCache;
    private final Map<String, Media> mediaCache;

    // Thread pool for async loading
    private final ExecutorService executorService;

    // Settings
    private boolean cachingEnabled = true;
    private boolean asyncLoadingEnabled = true;
    private int maxCacheSize = 100;

    // File paths
    private static final String IMAGES_DIR = "/images/i1";
    private static final String VIDEOS_DIR = "/videos/v1";
    private static final String DEFAULT_IMAGE = "/images/i1.jpg";

    // Default media settings
    private static final double DEFAULT_IMAGE_WIDTH = 400;
    private static final double DEFAULT_IMAGE_HEIGHT = 300;
    private static final double DEFAULT_VIDEO_WIDTH = 400;
    private static final double DEFAULT_VIDEO_HEIGHT = 300;

    private MediaLoader() {
        imageCache = new HashMap<>();
        mediaCache = new HashMap<>();
        executorService = Executors.newFixedThreadPool(4); // 4 threads for loading

        // Preload common media
        preloadCommonMedia();
    }

    /**
     * Get the singleton instance
     */
    public static MediaLoader getInstance() {
        if (instance == null) {
            instance = new MediaLoader();
        }
        return instance;
    }

    /**
     * Preload commonly used media
     */
    private void preloadCommonMedia() {
        // Preload default image
        loadImageAsync(DEFAULT_IMAGE).thenAccept(image -> {
            System.out.println("Default image preloaded");
        });

        // Preload category icons
        String[] categoryIcons = {
                "images/i1.jpg",

        };

        for (String icon : categoryIcons) {
            loadImageAsync(IMAGES_DIR + icon).exceptionally(e -> {
                // Ignore missing icons - they'll be loaded on demand
                return null;
            });
        }
    }

    /**
     * Load an image synchronously
     */
    public Image loadImage(String path) {
        if (path == null || path.isEmpty()) {
            return loadDefaultImage();
        }

        // Check cache first
        if (cachingEnabled && imageCache.containsKey(path)) {
            return imageCache.get(path);
        }

        try {
            // Try to load from resources
            InputStream is = getClass().getResourceAsStream(path);
            if (is != null) {
                Image image = new Image(is);

                // Cache the image
                if (cachingEnabled) {
                    addToImageCache(path, image);
                }

                return image;
            } else {
                System.err.println("Image not found: " + path);
                return loadDefaultImage();
            }
        } catch (Exception e) {
            System.err.println("Error loading image " + path + ": " + e.getMessage());
            return loadDefaultImage();
        }
    }

    /**
     * Load an image asynchronously
     */
    public CompletableFuture<Image> loadImageAsync(String path) {
        if (!asyncLoadingEnabled) {
            return CompletableFuture.completedFuture(loadImage(path));
        }

        return CompletableFuture.supplyAsync(() -> loadImage(path), executorService);
    }

    /**
     * Create an ImageView with the specified image
     */
    public ImageView createImageView(String imagePath, double width, double height) {
        ImageView imageView = new ImageView();
        imageView.setFitWidth(width);
        imageView.setFitHeight(height);
        imageView.setPreserveRatio(true);

        loadImageAsync(imagePath).thenAccept(image -> {
            if (image != null) {
                imageView.setImage(image);
            }
        }).exceptionally(e -> {
            System.err.println("Failed to load image for ImageView: " + e.getMessage());
            return null;
        });

        return imageView;
    }

    /**
     * Create a default ImageView for questions
     */
    public ImageView createQuestionImageView(String imagePath) {
        return createImageView(imagePath, DEFAULT_IMAGE_WIDTH, DEFAULT_IMAGE_HEIGHT);
    }

    /**
     * Load a video Media object
     */
    public Media loadVideo(String path) {
        if (path == null || path.isEmpty()) {
            return null;
        }

        // Check cache first
        if (cachingEnabled && mediaCache.containsKey(path)) {
            return mediaCache.get(path);
        }

        try {
            URL videoUrl = getClass().getResource(path);
            if (videoUrl != null) {
                Media media = new Media(videoUrl.toString());

                // Cache the media
                if (cachingEnabled) {
                    addToMediaCache(path, media);
                }

                return media;
            } else {
                System.err.println("Video not found: " + path);
                return null;
            }
        } catch (Exception e) {
            System.err.println("Error loading video " + path + ": " + e.getMessage());
            return null;
        }
    }

    /**
     * Load a video asynchronously
     */
    public CompletableFuture<Media> loadVideoAsync(String path) {
        if (!asyncLoadingEnabled) {
            return CompletableFuture.completedFuture(loadVideo(path));
        }

        return CompletableFuture.supplyAsync(() -> loadVideo(path), executorService);
    }

    /**
     * Create a MediaView with loading indicator
     */
    public MediaView createMediaView(String videoPath, double width, double height) {
        MediaView mediaView = new MediaView();
        mediaView.setFitWidth(width);
        mediaView.setFitHeight(height);
        mediaView.setPreserveRatio(true);

        if (videoPath != null && !videoPath.isEmpty()) {
            loadVideoAsync(videoPath).thenAccept(media -> {
                if (media != null) {
                    MediaPlayer player = new MediaPlayer(media);
                    mediaView.setMediaPlayer(player);
                }
            }).exceptionally(e -> {
                System.err.println("Failed to load video for MediaView: " + e.getMessage());
                return null;
            });
        }

        return mediaView;
    }

    /**
     * Create a default MediaView for questions
     */
    public MediaView createQuestionMediaView(String videoPath) {
        return createMediaView(videoPath, DEFAULT_VIDEO_WIDTH, DEFAULT_VIDEO_HEIGHT);
    }

    /**
     * Load media for a question (image or video)
     */
    public CompletableFuture<VBox> loadQuestionMedia(String imagePath, String videoPath) {
        return CompletableFuture.supplyAsync(() -> {
            VBox mediaContainer = new VBox(10);
            mediaContainer.setAlignment(Pos.CENTER);
            mediaContainer.setStyle("-fx-padding: 20; -fx-background-color: rgba(0,0,0,0.2); -fx-background-radius: 10;");

            // Add loading indicator
            ProgressIndicator loadingIndicator = new ProgressIndicator();
            loadingIndicator.setVisible(true);
            mediaContainer.getChildren().add(loadingIndicator);

            // Determine what to load
            if (videoPath != null && !videoPath.isEmpty()) {
                loadVideoAsync(videoPath).thenAccept(media -> {
                    if (media != null) {
                        mediaContainer.getChildren().clear();
                        MediaView mediaView = createQuestionMediaView(videoPath);
                        mediaContainer.getChildren().add(mediaView);
                    } else {
                        // Fall back to image if video fails
                        loadImageMedia(imagePath, mediaContainer);
                    }
                }).exceptionally(e -> {
                    // Fall back to image on error
                    loadImageMedia(imagePath, mediaContainer);
                    return null;
                });
            } else if (imagePath != null && !imagePath.isEmpty()) {
                loadImageMedia(imagePath, mediaContainer);
            } else {
                // No media, show placeholder
                mediaContainer.getChildren().clear();
                Label placeholder = new Label("🚀 Ho Lokile! Ready to Play!");
                placeholder.setStyle("-fx-text-fill: white; -fx-font-size: 18px;");
                mediaContainer.getChildren().add(placeholder);
            }

            return mediaContainer;
        }, executorService);
    }

    /**
     * Helper method to load image media
     */
    private void loadImageMedia(String imagePath, VBox container) {
        loadImageAsync(imagePath).thenAccept(image -> {
            container.getChildren().clear();
            if (image != null) {
                ImageView imageView = new ImageView(image);
                imageView.setFitWidth(DEFAULT_IMAGE_WIDTH);
                imageView.setFitHeight(DEFAULT_IMAGE_HEIGHT);
                imageView.setPreserveRatio(true);
                container.getChildren().add(imageView);
            } else {
                // Show default image
                ImageView defaultView = createQuestionImageView(DEFAULT_IMAGE);
                container.getChildren().add(defaultView);
            }
        });
    }

    /**
     * Load a category icon
     */
    public Image loadCategoryIcon(String categoryName) {
        String iconPath = IMAGES_DIR + categoryName.toLowerCase() + "/images/i1.jpg";
        Image icon = loadImage(iconPath);

        if (icon.isError()) {
            // Try alternative naming
            iconPath = IMAGES_DIR + categoryName.toLowerCase() + ".png,.jpg";
            icon = loadImage(iconPath);

            if (icon.isError()) {
                // Use default icon
                return loadDefaultIcon();
            }
        }

        return icon;
    }

    /**
     * Create a loading placeholder
     */
    public StackPane createLoadingPlaceholder(double width, double height) {
        StackPane placeholder = new StackPane();
        placeholder.setPrefSize(width, height);
        placeholder.setStyle("-fx-background-color: #2c3e50; -fx-background-radius: 10;");

        ProgressIndicator loadingIndicator = new ProgressIndicator();
        loadingIndicator.setStyle("-fx-progress-color: #3498db;");

        placeholder.getChildren().add(loadingIndicator);
        StackPane.setAlignment(loadingIndicator, Pos.CENTER);

        return placeholder;
    }

    /**
     * Load the default image
     */
    private Image loadDefaultImage() {
        try {
            InputStream is = getClass().getResourceAsStream(DEFAULT_IMAGE);
            if (is != null) {
                return new Image(is);
            } else {
                // Create a simple colored image as fallback
                return createColorImage("#3498db", 400, 300);
            }
        } catch (Exception e) {
            return createColorImage("#3498db", 400, 300);
        }
    }

    /**
     * Load the default icon
     */
    private Image loadDefaultIcon() {
        // Create a simple default icon
        return createColorImage("#e74c3c", 64, 64);
    }

    /**
     * Create a simple colored image (for fallbacks)
     */
    private Image createColorImage(String color, int width, int height) {
        // In a real implementation, you might use Canvas to create an image
        // For now, we'll use a placeholder approach
        try {
            // Try to load a built-in placeholder
            InputStream is = getClass().getResourceAsStream(IMAGES_DIR + "/images/i1.jpg");
            if (is != null) {
                return new Image(is);
            }
        } catch (Exception e) {
            // Ignore
        }

        // Return null - caller should handle this
        return null;
    }

    /**
     * Add image to cache with size limit
     */
    private synchronized void addToImageCache(String key, Image image) {
        if (imageCache.size() >= maxCacheSize) {
            // Remove oldest entry (simple implementation)
            String oldestKey = imageCache.keySet().iterator().next();
            imageCache.remove(oldestKey);
        }
        imageCache.put(key, image);
    }

    /**
     * Add media to cache with size limit
     */
    private synchronized void addToMediaCache(String key, Media media) {
        if (mediaCache.size() >= maxCacheSize) {
            // Remove oldest entry
            String oldestKey = mediaCache.keySet().iterator().next();
            mediaCache.remove(oldestKey);
        }
        mediaCache.put(key, media);
    }

    /**
     * Clear all caches
     */
    public void clearCache() {
        imageCache.clear();
        mediaCache.clear();
        System.gc(); // Suggest garbage collection
    }

    /**
     * Clear specific cache entries
     */
    public void clearCache(String path) {
        imageCache.remove(path);
        mediaCache.remove(path);
    }

    /**
     * Enable or disable caching
     */
    public void setCachingEnabled(boolean enabled) {
        this.cachingEnabled = enabled;
        if (!enabled) {
            clearCache();
        }
    }

    /**
     * Enable or disable async loading
     */
    public void setAsyncLoadingEnabled(boolean enabled) {
        this.asyncLoadingEnabled = enabled;
    }

    /**
     * Set maximum cache size
     */
    public void setMaxCacheSize(int size) {
        this.maxCacheSize = Math.max(10, size);
    }

    /**
     * Preload media for a specific category
     */
    public void preloadCategoryMedia(String category, String level) {
        // This would preload all media for a category
        // In a real implementation, you'd fetch media paths from database
        System.out.println("Preloading media for " + category + " - " + level);

        // Example paths to preload
        String[] mediaPaths = {
                IMAGES_DIR + category.toLowerCase() + "/" + level + "/images/i1.jpg",
                IMAGES_DIR + category.toLowerCase() + "/" + level + "/images/i1.jpg",
                VIDEOS_DIR + category.toLowerCase() + "/" + level + "/videos/v1.mp4"
        };

        for (String path : mediaPaths) {
            if (path.endsWith(".jpg") || path.endsWith(".png")) {
                loadImageAsync(path).exceptionally(e -> null);
            } else if (path.endsWith(".mp4")) {
                loadVideoAsync(path).exceptionally(e -> null);
            }
        }
    }

    /**
     * Check if media exists
     */
    public boolean mediaExists(String path) {
        if (path == null || path.isEmpty()) return false;

        try {
            URL url = getClass().getResource(path);
            return url != null;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Get media file size (for progress tracking)
     */
    public CompletableFuture<Long> getMediaSize(String path) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                URL url = getClass().getResource(path);
                if (url != null) {
                    return url.openConnection().getContentLengthLong();
                }
            } catch (Exception e) {
                // Ignore errors
            }
            return -1L;
        }, executorService);
    }

    /**
     * Create a media container with retry button
     */
    public VBox createMediaContainerWithRetry(String imagePath, String videoPath, Runnable retryAction) {
        VBox container = new VBox(10);
        container.setAlignment(Pos.CENTER);

        // Initial loading
        loadQuestionMedia(imagePath, videoPath).thenAccept(mediaBox -> {
            container.getChildren().setAll(mediaBox);
        }).exceptionally(e -> {
            // Show error and retry button
            container.getChildren().clear();

            Label errorLabel = new Label("❌ Ho na le bothata ha ho looa media");
            errorLabel.setStyle("-fx-text-fill: #e74c3c; -fx-font-size: 14px;");

            Button retryButton = new Button("Leka hape");
            retryButton.setStyle("-fx-background-color: #3498db; -fx-text-fill: white;");
            retryButton.setOnAction(event -> retryAction.run());

            container.getChildren().addAll(errorLabel, retryButton);
            return null;
        });

        return container;
    }

    /**
     * Shutdown the executor service
     */
    public void shutdown() {
        if (executorService != null && !executorService.isShutdown()) {
            executorService.shutdown();
        }
    }

    /**
     * Get cache statistics
     */
    public Map<String, Object> getCacheStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("images_cached", imageCache.size());
        stats.put("videos_cached", mediaCache.size());
        stats.put("max_cache_size", maxCacheSize);
        stats.put("caching_enabled", cachingEnabled);
        stats.put("async_loading_enabled", asyncLoadingEnabled);
        return stats;
    }

    /**
     * Utility method to create resource directories
     */
    public static void createMediaDirectories() {
        System.out.println("Media directories should be at:");
        System.out.println("  Images: src/main/resources/images/");
        System.out.println("  Videos: src/main/resources/videos/");
        System.out.println("\nSubdirectories suggestion:");
        System.out.println("  images/");
        System.out.println("  images/");
        System.out.println("  images/");
        System.out.println("  videos/");
        System.out.println("  videos/");
    }

    /**
     * Load image from URL (for external resources)
     */
    public CompletableFuture<Image> loadImageFromUrl(String url) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                return new Image(url);
            } catch (Exception e) {
                System.err.println("Error loading image from URL: " + e.getMessage());
                return loadDefaultImage();
            }
        }, executorService);
    }
}