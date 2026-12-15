package com.sms.main.students.controller;

import com.sms.main.students.entity.Student;
import com.sms.main.students.service.EnrollmentService;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import jakarta.servlet.http.HttpSession;

@RestController
@RequestMapping("/api/enrollment")
public class EnrollmentController {

    private final EnrollmentService enrollmentService;

    EnrollmentController(EnrollmentService enrollmentService) {
        this.enrollmentService = enrollmentService;
    }

    @PostMapping
    public ResponseEntity<?> enroll(@ModelAttribute Student student,
                                    @RequestParam(value = "image", required = false) MultipartFile image,
                                    HttpSession session) throws IOException {
        String userKey = (String) session.getAttribute("userKey");
        if (userKey == null) {
            return ResponseEntity.status(401).body("Unauthorized");
        }

        student.setUserKey(userKey);

        if (image != null && !image.isEmpty()) {
            // Save file to "uploads" folder
            String uploadDir = "uploads/";
            String fileName = System.currentTimeMillis() + "_" + image.getOriginalFilename();
            Path filePath = Paths.get(uploadDir, fileName);

            Files.createDirectories(filePath.getParent());
            Files.write(filePath, image.getBytes());

            // Save only the filename in DB
            student.setImagePath(fileName);
        }

        String result = enrollmentService.enroll(student, userKey);
        return ResponseEntity.ok(result);
    }

    // ✅ Serve images dynamically
    @SuppressWarnings("null")
    @GetMapping("/images/{filename}")
    public ResponseEntity<Resource> getImage(@PathVariable String filename) throws IOException {
        Path filePath = Paths.get("uploads", filename);
        Resource resource = new UrlResource(filePath.toUri());

        if (!resource.exists()) {
            Resource fallback = new ClassPathResource("static/sca/assets/images/profile.jpg");
            return ResponseEntity.ok()
                    .contentType(MediaType.IMAGE_JPEG)
                    .body(fallback);
        }

        // Detect MIME type dynamically
        String mimeType = Files.probeContentType(filePath);
        if (mimeType == null) {
            mimeType = MediaType.APPLICATION_OCTET_STREAM_VALUE;
        }

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(mimeType))
                .body(resource);
    }

}