package cn.strong.letao.work.order.facade;

import cn.strong.letao.work.order.model.WorkorderStatTimeSectionConfig;
import cn.strong.letao.work.order.service.WorkorderStatTimeSectionConfigService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author: dongzhengbei
 * @since: 2022.07.22 11:35
 */
@Component
public class WorkorderStatTimeSectionConfigFacade {

    @Resource
    private WorkorderStatTimeSectionConfigService statTimeSectionConfigService;

    public List<WorkorderStatTimeSectionConfig> findBusinessSectionConfig(Integer businessId) {
        LambdaQueryWrapper<WorkorderStatTimeSectionConfig> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(WorkorderStatTimeSectionConfig::getBusinessId, businessId);
        queryWrapper.eq(WorkorderStatTimeSectionConfig::getIsDeleted, false);
        return statTimeSectionConfigService.list(queryWrapper);
    }
}
