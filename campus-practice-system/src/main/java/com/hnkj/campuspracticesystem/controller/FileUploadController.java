package com.hnkj.campuspracticesystem.controller;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@RestController
public class FileUploadController {

    @PostMapping("/upload")
    public Map<String, Object> uploadFile(@RequestParam("file") MultipartFile file) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            if (file == null || file.isEmpty()) {
                result.put("code", 400);
                result.put("msg", "文件不能为空");
                return result;
            }
            
            String originalFilename = file.getOriginalFilename();
            if (originalFilename == null || originalFilename.isEmpty()) {
                result.put("code", 400);
                result.put("msg", "文件名不能为空");
                return result;
            }
            
            // 获取扩展名
            String extension = originalFilename.substring(originalFilename.lastIndexOf("."));
            
            // 生成唯一文件名
            String fileName = UUID.randomUUID().toString() + extension;
            
            // 获取项目根目录
            String projectRoot = System.getProperty("user.dir");
            String uploadDir = projectRoot + File.separator + "uploads";
            
            // 创建上传目录
            File dir = new File(uploadDir);
            if (!dir.exists()) {
                dir.mkdirs();
            }
            
            // 保存路径
            String filePath = uploadDir + File.separator + fileName;
            File dest = new File(filePath);
            
            // 保存文件
            file.transferTo(dest);
            
            // 返回文件URL
            String fileUrl = "/uploads/" + fileName;
            
            Map<String, Object> data = new HashMap<>();
            data.put("url", fileUrl);
            
            result.put("code", 200);
            result.put("msg", "文件上传成功");
            result.put("data", data);
            
        } catch (Exception e) {
            result.put("code", 500);
            result.put("msg", "文件上传失败：" + e.getMessage());
            e.printStackTrace();
        }
        
        return result;
    }
}
