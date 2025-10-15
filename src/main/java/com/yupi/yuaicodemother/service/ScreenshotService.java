package com.yupi.yuaicodemother.service;

public interface ScreenshotService {

    /**
     * 生成网页截图并上传
     *
     * @param webUrl 网页URL
     * @return 截图的URL
     */
    String generateAndUploadScreenshot(String webUrl);
}
