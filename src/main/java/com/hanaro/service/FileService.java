package com.hanaro.service;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

@Service
public class FileService {

    private final String BASE_DIR =
            System.getProperty("user.dir") + "/src/main/resources/static/upload/";

    public String saveFile(MultipartFile file) {

        if (file == null || file.isEmpty()) {
            return "default.jpg";
        }

        try {
            // 날짜 폴더 생성
            String date = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
            String uploadDir = BASE_DIR + date;

            File dir = new File(uploadDir);
            if (!dir.exists()) {
                dir.mkdirs();
            }

            // 파일명 생성 (UUID)
            String originalFilename = file.getOriginalFilename();
            String ext = originalFilename.substring(originalFilename.lastIndexOf("."));
            String savedName = UUID.randomUUID() + ext;

            File saveFile = new File(uploadDir, savedName);
            file.transferTo(saveFile);

            // DB에 저장될 경로
            return "/upload/" + date + "/" + savedName;

        } catch (Exception e) {
            throw new RuntimeException("파일 업로드 실패");
        }
    }
}
