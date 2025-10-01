package com.duong.LMS.shared.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class UploadResponse {
    private boolean success;
    private String message;
    private FileInfo fileInfo;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class FileInfo {
        private String filename;
        private String originalFilename;
        private String contentType;
        private long size;
        private String filePath;
    }
}


