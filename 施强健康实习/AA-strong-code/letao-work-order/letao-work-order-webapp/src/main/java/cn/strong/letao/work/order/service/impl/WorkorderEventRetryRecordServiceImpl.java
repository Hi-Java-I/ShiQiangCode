package cn.strong.letao.work.order.service.impl;

import cn.strong.letao.work.order.model.WorkorderEventRetryRecord;
import cn.strong.letao.work.order.dao.mybatis.WorkorderEventRetryRecordMapper;
import cn.strong.letao.work.order.service.WorkorderEventRetryRecordService;
import cn.strong.mybatis.plus.extend.CustomServiceImpl;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 工单重试记录表 服务实现类
 * </p>
 *
 * @author mybatis plus generator
 * @since 2022-07-27
 */
@Service
public class WorkorderEventRetryRecordServiceImpl extends CustomServiceImpl<WorkorderEventRetryRecordMapper, WorkorderEventRetryRecord> implements WorkorderEventRetryRecordService {

    @Override
    public WorkorderEventRetryRecord selectByWorkorderIdAndEventType(Long workorderId, Integer eventType) {
        LambdaQueryWrapper<WorkorderEventRetryRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(WorkorderEventRetryRecord::getWorkorderId, workorderId);
        wrapper.eq(WorkorderEventRetryRecord::getEventType, eventType);
        wrapper.last(" limit 1");
        return this.getOne(wrapper);
    }
}
