package com.exemple.demo.controller;

import com.azure.storage.blob.*;
import com.azure.storage.blob.models.BlobItem;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.List;

@Controller // On change RestController en Controller pour Thymeleaf
@RequestMapping("/images")
public class ImageController {

    @Value("${azure.storage.account-name}")
    private String accountName;

    @Value("${azure.storage.account-key}")
    private String accountKey;

    @Value("${azure.storage.container-name}")
    private String containerName;

    private BlobContainerClient getContainerClient() {
        String connectionString = String.format(
                "DefaultEndpointsProtocol=https;AccountName=%s;AccountKey=%s;EndpointSuffix=core.windows.net",
                accountName, accountKey
        );
        BlobServiceClient blobServiceClient = new BlobServiceClientBuilder()
                .connectionString(connectionString)
                .buildClient();
        return blobServiceClient.getBlobContainerClient(containerName);
    }

    public List<String> listImages() {
        List<String> blobs = new ArrayList<>();
        getContainerClient().listBlobs().forEach(blobItem -> blobs.add(blobItem.getName()));
        return blobs;
    }

    // Récupérer un fichier spécifique (pour afficher l'image)
    @GetMapping("/{filename}")
    public ResponseEntity<ByteArrayResource> getImage(@PathVariable String filename) {
        try {
            BlobClient blobClient = getContainerClient().getBlobClient(filename);
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            blobClient.download(outputStream);
            ByteArrayResource resource = new ByteArrayResource(outputStream.toByteArray());

            MediaType mediaType = filename.toLowerCase().endsWith(".png") ?
                    MediaType.IMAGE_PNG : MediaType.IMAGE_JPEG;

            return ResponseEntity.ok()
                    .contentType(mediaType)
                    .body(resource);

        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    // Afficher la galerie via Thymeleaf
    @GetMapping("/gallery")
    public String gallery(Model model) {
        List<String> blobs = listImages();
        model.addAttribute("images", blobs); // On passe la liste à la page Thymeleaf
        return "gallery"; // Thymeleaf va chercher templates/gallery.html
    }
    
 // Supprimer un fichier spécifique
    @DeleteMapping("/{filename}")
    public ResponseEntity<String> deleteImage(@PathVariable String filename) {
        try {
            BlobClient blobClient = getContainerClient().getBlobClient(filename);
            if (blobClient.exists()) {
                blobClient.delete();
                return ResponseEntity.ok("Image supprimée : " + filename);
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Erreur : " + e.getMessage());
        }
    }
}