package com.naiterui.ehp.bs.patient.service.backLog;

import cn.hutool.core.collection.CollectionUtil;
import com.drstrong.health.common.exception.BusinessException;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.Optional;


/**
 * @author huangpeng
 * @description 待办业务工厂类
 * @since 2025/8/1
 */
@Slf4j
@Service
public class BackLogBusinessStrategyFactory {

    @Resource
    private List<BackLogBaseFacade> backLogBaseFacadeList;

    /**
     * 待办业务实现类
     */
    private static final Map<Integer, BackLogBaseFacade> ENUM_OPERATE_MAP = Maps.newHashMapWithExpectedSize(16);

    @PostConstruct
    public void postConstruct() {
        if (CollectionUtil.isEmpty(backLogBaseFacadeList)) {
            log.info("未声明任何待办处理类！");
            return;
        }
        for (BackLogBaseFacade backLogBaseFacade : backLogBaseFacadeList) {
            Integer type = Optional.ofNullable(backLogBaseFacade.getBacklogBusinessType())
                    .orElseThrow(() -> new BusinessException(String.format("该处理类{}未声明对应的待办类型", backLogBaseFacade.getClass())))
                    .getValue();
            ENUM_OPERATE_MAP.put(type, backLogBaseFacade);
        }
    }

    /**
     * 根据待办类型获取对应实现类
     *
     * @param backlogBusinessType
     * @return
     */
    public BackLogBaseFacade getBacklogBaseFacade(Integer backlogBusinessType) {
        return Optional.ofNullable(ENUM_OPERATE_MAP.get(backlogBusinessType)).orElseThrow(() -> new BusinessException(String.format("未找到value为{}的待办处理类!", backlogBusinessType)));
    }
}
