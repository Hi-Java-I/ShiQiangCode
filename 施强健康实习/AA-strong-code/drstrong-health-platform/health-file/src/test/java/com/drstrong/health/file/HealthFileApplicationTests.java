package com.drstrong.health.file;

import com.drstrong.health.file.service.FileService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class HealthFileApplicationTests {
    @Autowired
    FileService fileService;

    @Test
    void uploadWihtUrl() {
        String url = "http://thirdwx.qlogo.cn/mmopen/84XzqT5icsib1Ld8NefwWrWtC7ODP5gO6SXrKpwnMHMvMoBscIuxhGmN27w2mpq9k6ftibCAS3ib368yrCMnPdN0kJh8egedDQqq/132";
//        fileService.uploadWithUrl(url);
    }

}
