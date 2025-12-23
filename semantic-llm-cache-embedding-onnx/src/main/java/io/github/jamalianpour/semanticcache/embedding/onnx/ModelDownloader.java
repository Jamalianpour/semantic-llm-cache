package io.github.jamalianpour.semanticcache.embedding.onnx;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.*;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Duration;

/**
 * Utility for downloading ONNX models from HuggingFace Hub.
 */
public class ModelDownloader {

    private static final Logger log = LoggerFactory.getLogger(ModelDownloader.class);
    private static final String HF_BASE_URL = "https://huggingface.co/%s/resolve/main/%s";

    private final HttpClient httpClient;

    /**
     * Creates a new ModelDownloader with default HTTP client settings.
     */
    public ModelDownloader() {
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(30))
                .followRedirects(HttpClient.Redirect.NORMAL)
                .build();
    }

    /**
     * Download model from HuggingFace Hub.
     *
     * @param repoId HuggingFace repo ID (e.g., "sentence-transformers/all-MiniLM-L6-v2")
     * @param targetDir Directory to save model files
     * @return Path to the model directory
     */
    public Path downloadModel(String repoId, Path targetDir) throws IOException, InterruptedException {
        Files.createDirectories(targetDir);

        // Try to download model.onnx from different locations
        // Many HuggingFace repos store ONNX models in an 'onnx/' subfolder
        String[] modelPaths = {
                "onnx/model.onnx",
                "model.onnx"
        };

        boolean modelDownloaded = false;
        for (String modelPath : modelPaths) {
            try {
                downloadFile(repoId, modelPath, targetDir, "model.onnx");
                modelDownloaded = true;
                break;
            } catch (IOException e) {
                log.debug("model.onnx not found at {}, trying next location", modelPath);
            }
        }

        if (!modelDownloaded) {
            throw new IOException("Could not find model.onnx in repository " + repoId);
        }

        // Download tokenizer - try different locations
        String[] tokenizerPaths = {
                "tokenizer.json",
                "onnx/tokenizer.json"
        };

        boolean tokenizerDownloaded = false;
        for (String tokenizerPath : tokenizerPaths) {
            try {
                downloadFile(repoId, tokenizerPath, targetDir, "tokenizer.json");
                tokenizerDownloaded = true;
                break;
            } catch (IOException e) {
                log.debug("tokenizer.json not found at {}, trying next location", tokenizerPath);
            }
        }

        if (!tokenizerDownloaded) {
            throw new IOException("Could not find tokenizer.json in repository " + repoId);
        }

        // Try to download optional files
        String[] optionalFiles = {
                "config.json",
                "tokenizer_config.json",
                "special_tokens_map.json",
                "vocab.txt"
        };

        for (String fileName : optionalFiles) {
            try {
                downloadFile(repoId, fileName, targetDir);
            } catch (Exception e) {
                log.debug("Optional file {} not found", fileName);
            }
        }

        log.info("Downloaded model {} to {}", repoId, targetDir);
        return targetDir;
    }

    /**
     * Downloads a specific file from HuggingFace Hub.
     *
     * @param repoId HuggingFace repository ID
     * @param fileName Name of the file to download
     * @param targetDir Directory to save the file
     * @throws IOException If download fails
     * @throws InterruptedException If download is interrupted
     */
    public void downloadFile(String repoId, String fileName, Path targetDir)
            throws IOException, InterruptedException {
        downloadFile(repoId, fileName, targetDir, fileName.contains("/") ? fileName.substring(fileName.lastIndexOf('/') + 1) : fileName);
    }

    /**
     * Downloads a specific file from HuggingFace Hub with a custom target filename.
     *
     * @param repoId HuggingFace repository ID
     * @param remotePath Path to the file in the repository
     * @param targetDir Directory to save the file
     * @param targetFileName Name to save the file as locally
     * @throws IOException If download fails
     * @throws InterruptedException If download is interrupted
     */
    public void downloadFile(String repoId, String remotePath, Path targetDir, String targetFileName)
            throws IOException, InterruptedException {

        String url = String.format(HF_BASE_URL, repoId, remotePath);
        Path targetPath = targetDir.resolve(targetFileName);

        log.info("Downloading {} from {}", remotePath, repoId);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .GET()
                .timeout(Duration.ofMinutes(30))
                .build();

        HttpResponse<InputStream> response = httpClient.send(request,
                HttpResponse.BodyHandlers.ofInputStream());

        if (response.statusCode() != 200) {
            throw new IOException("Failed to download " + remotePath + ": HTTP " + response.statusCode());
        }

        try (InputStream in = response.body()) {
            Files.copy(in, targetPath, StandardCopyOption.REPLACE_EXISTING);
        }

        log.info("Downloaded {} ({} bytes)", targetFileName, Files.size(targetPath));
    }

    /**
     * Checks if the required model files exist locally.
     *
     * @param modelDir The directory to check
     * @return true if model.onnx and tokenizer.json exist
     */
    public boolean modelExists(Path modelDir) {
        return Files.exists(modelDir.resolve("model.onnx")) &&
                Files.exists(modelDir.resolve("tokenizer.json"));
    }

    /**
     * Downloads the model if it doesn't exist locally.
     *
     * @param repoId HuggingFace repository ID
     * @param targetDir Directory to save model files
     * @return Path to the model directory
     * @throws IOException If download fails
     * @throws InterruptedException If download is interrupted
     */
    public Path ensureModel(String repoId, Path targetDir) throws IOException, InterruptedException {
        if (modelExists(targetDir)) {
            log.info("Model already exists at {}", targetDir);
            return targetDir;
        }
        return downloadModel(repoId, targetDir);
    }

    /**
     * Returns the HuggingFace repository ID for a pretrained model.
     *
     * @param model The pretrained model enum value
     * @return The HuggingFace repository ID
     */
    public static String getRepoId(PretrainedModel model) {
        return switch (model) {
            case ALL_MINILM_L6_V2 -> "sentence-transformers/all-MiniLM-L6-v2";
            case ALL_MPNET_BASE_V2 -> "sentence-transformers/all-mpnet-base-v2";
            case PARAPHRASE_MINILM_L6_V2 -> "sentence-transformers/paraphrase-MiniLM-L6-v2";
            case BGE_M3 -> "BAAI/bge-m3";
            case BGE_SMALL_EN -> "BAAI/bge-small-en-v1.5";
            case BGE_BASE_EN -> "BAAI/bge-base-en-v1.5";
            case BGE_LARGE_EN -> "BAAI/bge-large-en-v1.5";
            case E5_SMALL_V2 -> "intfloat/e5-small-v2";
            case E5_BASE_V2 -> "intfloat/e5-base-v2";
            case NOMIC_EMBED_TEXT_V1 -> "nomic-ai/nomic-embed-text-v1";
            case NOMIC_EMBED_TEXT_V1_5 -> "nomic-ai/nomic-embed-text-v1.5";
//            case NOMIC_EMBED_TEXT_V2_MOE -> "nomic-ai/nomic-embed-text-v2-moe";
            case GTE_SMALL -> "thenlper/gte-small";
            case GTE_BASE -> "thenlper/gte-base";
        };
    }
}