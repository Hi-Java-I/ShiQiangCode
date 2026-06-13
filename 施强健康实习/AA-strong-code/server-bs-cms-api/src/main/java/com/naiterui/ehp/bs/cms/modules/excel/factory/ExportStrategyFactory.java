package com.naiterui.ehp.bs.cms.modules.excel.factory;

import com.naiterui.ehp.bs.cms.modules.excel.enums.ExcelBusinessEnum;
import com.naiterui.ehp.bs.cms.modules.excel.service.ExportStrategy;
import com.naiterui.ehp.bs.cms.modules.excel.service.impl.strategy.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.Map;

/**
 * @Author: liuyi
 * @CreateTime: 2024-09-02
 * @Description: 选择业务工厂类
 * @Version: 1.0
 */
@Component
@Slf4j
public class ExportStrategyFactory {


    @Resource
    private ApplicationContext context;

    public ExportStrategy getStrategy(Integer businessType) {
        Class<? extends ExportStrategy> strategyClassByType = ExcelBusinessEnum.getStrategyClassByType(businessType);
        if (strategyClassByType == null) {
            log.error("ExportStrategyFactory getStrategy 无效数据导出类型 businessType:{}", businessType);
            throw new IllegalArgumentException("无效的导出类型: " + businessType);
        }
        return context.getBean(strategyClassByType);
    }

}
