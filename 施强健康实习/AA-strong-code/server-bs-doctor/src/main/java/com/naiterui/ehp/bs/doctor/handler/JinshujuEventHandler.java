package com.naiterui.ehp.bs.doctor.handler;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bs.doctor.service.IPlanService;
import com.naiterui.ehp.bs.doctor.service.impl.PlanServiceImpl;
import com.naiterui.ehp.bs.jinshuju.bean.JinshujuInfo;
import com.naiterui.ehp.bs.jinshuju.event.JinshujuEvent;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;


/**
 * 金数据保存成功后业务事件处理类
 * 宿主业务项目中自定义Event接受处理逻辑
 * 支持按照uid、formId、bizId 维度组合筛选
 * 注：
 * 实际业务处理逻辑需要异步不影响回调逻辑，务必添加@Async
 * 并在Springboot 启动类添加@EnableAsync 启动异步
 */
@Slf4j
@Data
@Builder
@Component
public class JinshujuEventHandler {

    @Autowired
    private final IPlanService planService;

    /**
     * 问卷回调
     * @param jinshujuEvent
     */
    @Async
    @EventListener(classes = JinshujuEvent.class)
    public void planCallback(JinshujuEvent jinshujuEvent) throws BusinessException, JsonProcessingException {


        JinshujuInfo jinshujuInfo = jinshujuEvent.getJinshujuInfo();

        log.info(" jinshuju callback info {}", jinshujuInfo);

        planService.planCallback(jinshujuInfo);
    }
}
