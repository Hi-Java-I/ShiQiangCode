package com.drstrong.health.im.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.im.domain.entity.ImGroupNotice;
import com.drstrong.health.im.domain.entity.ImGroupOperateRecord;
import com.drstrong.health.imapi.domain.dto.GroupOperateRecordDTO;

/**
 * <p>
 * 群组操作记录 服务类
 * </p>
 *
 * @author lx
 * @since 2021-11-01
 */
public interface IImGroupOperateRecordService extends IService<ImGroupOperateRecord> {

    /**
     * 生成操作记录
     *
     * @param dto
     * @return {@link Long}
     * @author lx
     * @date 2021/11/3 20:47
     */
    Long generateOperateRecord(GroupOperateRecordDTO dto);


    /**
     * 处理申请入群时，生成操作记录
     *
     * @param groupNotice
     * @param result
     * @return {@link Long}
     * @author lx
     * @date 2021/11/5 11:48
     */
    Long generateOperateRecordWhenHandleApply(ImGroupNotice groupNotice, Integer result);
}
