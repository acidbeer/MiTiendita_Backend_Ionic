package com.banckendIonic.ionicBack.controller;


import com.google.api.client.util.Value;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

@RestController
@RequestMapping("/upload")
@CrossOrigin
public class UploadController {

    @Value("${app.uploads.dir}")
    private String dir;

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE,  produces = MediaType.APPLICATION_JSON_VALUE)
    public Map<String,String> upload(@RequestPart("file") MultipartFile file) throws IOException {

        String fn = UUID.randomUUID()+"_"+
                Objects.requireNonNull(file.getOriginalFilename()).replaceAll("\\s+","_");

        Path target = Paths.get(dir).toAbsolutePath();
        Files.createDirectories(target);
        Files.copy(file.getInputStream(), target.resolve(fn), StandardCopyOption.REPLACE_EXISTING);
        return Map.of("url", "/uploads/"+fn);
    }
}
