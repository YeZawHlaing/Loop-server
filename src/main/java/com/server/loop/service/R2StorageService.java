package com.server.loop.service;

import org.springframework.web.multipart.MultipartFile;

public interface R2StorageService {

    public String uploadImage(MultipartFile file, String folder);
    public void deleteByUrl(String fileUrl);
}
