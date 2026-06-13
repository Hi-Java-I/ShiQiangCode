package com.drstrong.health.third.party.route.controller;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.third.party.model.route.request.RouteMappingRequest;
import com.drstrong.health.third.party.route.service.IRouteService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequestMapping("/inner/mq/third-party")
@Slf4j
public class RouteMQController {
    @Autowired
    private IRouteService routeService;

    @PostMapping("/recordMapping")
    Result<Void> recordMapping(@RequestBody RouteMappingRequest request) {
        routeService.recordMapping(request);
        return Result.success();
    }


}
