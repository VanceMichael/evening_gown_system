package com.dress.rental.controller;

import com.dress.rental.common.Result;
import com.dress.rental.service.FileService;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import jakarta.annotation.Resource;
import java.util.List;

/**
 * 文件控制器
 */
@RestController
@RequestMapping("/api/file")
public class FileController {

    @Resource
    private FileService fileService;

    /**
     * 上传文件
     */
    @PostMapping("/upload")
    public Result<String> upload(@RequestParam("file") MultipartFile file) {
        return Result.success(fileService.upload(file));
    }

    /**
     * 批量上传文件
     */
    @PostMapping("/uploads")
    public Result<List<String>> uploadBatch(@RequestParam("files") MultipartFile[] files) {
        return Result.success(fileService.uploadBatch(files));
    }
}
