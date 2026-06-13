package cn.strong.letao.work.order.service;

import cn.strong.letao.work.order.model.WorkorderEventRetryRecord;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * <p>
 * 工单重试记录表 服务类
 * </p>
 *
 * @author mybatis plus generator
 * @since 2022-07-27
 */
public interface WorkorderEventRetryRecordService extends IService<WorkorderEventRetryRecord> {
    WorkorderEventRetryRecord selectByWorkorderIdAndEventType(Long workorderId,Integer eventType);
}
