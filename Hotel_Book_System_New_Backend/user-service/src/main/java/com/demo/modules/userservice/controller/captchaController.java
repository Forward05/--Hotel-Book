package com.demo.modules.userservice.controller;


import com.demo.modules.commoncore.domain.Result;
import com.google.code.kaptcha.Producer;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.bind.annotation.*;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

/**
 * 验证码控制器
 */
@CrossOrigin
@RestController
@RequiredArgsConstructor
@RequestMapping("/captcha")
public class captchaController {

    private final Producer producer;

    private final StringRedisTemplate stringRedisTemplate;

    /**
     * 生成验证码
     */
    @GetMapping("/generate")
    public Result generateCaptcha() {

        // 生成验证码
        String captchaKey = UUID.randomUUID().toString();
        String code = producer.createText();

        stringRedisTemplate.opsForValue().set("captcha:" + captchaKey, code, 5, TimeUnit.MINUTES);

        // 生成图片并转为 Base64
        BufferedImage image = producer.createImage(code);
        ByteArrayOutputStream os = new ByteArrayOutputStream();
        try {
            ImageIO.write(image, "jpg", os);
        } catch (IOException e) {
            throw new RuntimeException("验证码生成失败", e);
        }

        String base64Image = java.util.Base64.getEncoder().encodeToString(os.toByteArray());
        String dataUri = "data:image/jpeg;base64," + base64Image;

        return Result.success()
                .put("captchaId", captchaKey)
                .put("captchaImage", dataUri);
    }

    @GetMapping("/hello")
    public String hello(){
        return "hello";
    }
}