package com.dress.rental.service;

import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 文件服务接口
 */
public interface FileService {

    /**
     * 上传文件
     */
    String upload(MultipartFile file);

    /**
     * 批量上传文件
     */
    List<String> uploadBatch(MultipartFile[] files);
}
