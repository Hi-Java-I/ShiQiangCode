package com.drstrong.health.file.gateway;

import com.drstrong.health.file.gateway.chain.DynamicChainRouter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2025/5/15 10:17
 */
@RestController
@RequestMapping("/chain-admin")
public class ChainAdminController {
    @Autowired
    private DynamicChainRouter chainRouter;


    @GetMapping("/current-config")
    public Map<String, List<String>> getCurrentConfig() {
        return chainRouter.getChainConfig();
    }
}