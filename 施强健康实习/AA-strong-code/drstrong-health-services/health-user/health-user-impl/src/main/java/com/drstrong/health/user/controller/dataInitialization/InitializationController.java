package com.drstrong.health.user.controller.dataInitialization;

import com.drstrong.health.common.model.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2022/3/22
 */
@RequestMapping("/initialization")
@RestController
public class InitializationController {

    @Autowired
    private InitializationService initializationService;

    @GetMapping("/table")
    public Result<Void> initialization(String tableName) {
        return initializationService.initialization(tableName);
    }

}
