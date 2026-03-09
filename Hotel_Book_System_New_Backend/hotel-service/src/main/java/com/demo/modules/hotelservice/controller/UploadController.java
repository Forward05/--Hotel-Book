package com.demo.modules.hotelservice.controller;

import cn.hutool.core.lang.UUID;
import com.demo.modules.commoncore.domain.Result;
import com.demo.modules.commoncore.utils.AliOssUtil;
import com.demo.modules.hotelservice.servicie.HotelApplyService;
import org.hibernate.validator.constraints.URL;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/hotel/upload")
public class UploadController {
    @Autowired
    private AliOssUtil aliOssUtil;

    @PostMapping("/licenseUrl")
    public Result upload(MultipartFile file) throws Exception{
        String originalFileName= file.getOriginalFilename();
        String fileName= UUID.randomUUID().toString()+originalFileName.substring(originalFileName.lastIndexOf("."));
        String url= aliOssUtil.uploadFile(fileName,file.getInputStream());
        return Result.success(url);
    }

}
