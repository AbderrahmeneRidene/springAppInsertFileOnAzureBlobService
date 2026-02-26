package com.exemple.demo.controller;

import com.azure.storage.blob.*;
import com.azure.storage.blob.models.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.InputStream;

@Controller
@RequestMapping("/images")
public class FileUploadController {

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

    // Page HTML pour le formulaire upload
    @GetMapping("/upload")
    public String uploadPage() {
        return "upload"; // Thymeleaf recherchera upload.html dans src/main/resources/templates
    }

    // Traitement du fichier uploadé
    @PostMapping("/upload")
    public String handleFileUpload(@RequestParam("file") MultipartFile file,
                                   RedirectAttributes redirectAttributes) {
        if (file.isEmpty()) {
            redirectAttributes.addFlashAttribute("message", "Veuillez sélectionner un fichier !");
            return "redirect:/images/upload";
        }

        try {
            BlobContainerClient containerClient = getContainerClient();
            BlobClient blobClient = containerClient.getBlobClient(file.getOriginalFilename());

            try (InputStream inputStream = file.getInputStream()) {
                blobClient.upload(inputStream, file.getSize(), true); // true = overwrite si existe
            }

            redirectAttributes.addFlashAttribute("message",
                    "Fichier '" + file.getOriginalFilename() + "' uploadé avec succès !");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("message",
                    "Erreur lors de l'upload : " + e.getMessage());
        }

        // Redirection vers la galerie après upload
        return "redirect:/images/gallery";
    }
}