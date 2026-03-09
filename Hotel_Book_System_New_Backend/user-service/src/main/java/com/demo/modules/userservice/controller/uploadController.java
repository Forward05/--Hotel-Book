package com.demo.modules.userservice.controller;

import com.demo.modules.commoncore.utils.AliOssUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import com.demo.modules.commoncore.domain.Result;

import java.util.UUID;

@CrossOrigin
@RestController
@RequestMapping("/upload")
public class uploadController {

    @Autowired
    private AliOssUtil aliOssUtil;
    /**
     *  上传头像到阿里云OSS
     */
    @PostMapping("/avatar")
    public Result uploadAvatar(MultipartFile file) throws Exception{
        String originalFileName = file.getOriginalFilename();
        String fileName = UUID.randomUUID().toString() + originalFileName.substring(originalFileName.lastIndexOf("."));
        String url = aliOssUtil.uploadFile(fileName, file.getInputStream());
        return Result.success().put("url", url);
    }
}