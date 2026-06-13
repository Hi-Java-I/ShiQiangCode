package com.drstrong.health.im.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.im.constants.Constant;
import com.drstrong.health.im.domain.entity.ImGroupNotice;
import com.drstrong.health.im.domain.entity.ImGroupOperateRecord;
import com.drstrong.health.im.mapper.ImGroupOperateRecordMapper;
import com.drstrong.health.im.service.IImGroupNoticeService;
import com.drstrong.health.im.service.IImGroupOperateRecordService;
import com.drstrong.health.imapi.domain.dto.GroupOperateRecordDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 群组操作记录 服务实现类
 * </p>
 *
 * @author lx
 * @since 2021-11-01
 */
@Slf4j
@Service
public class ImGroupOperateRecordServiceImpl extends ServiceImpl<ImGroupOperateRecordMapper, ImGroupOperateRecord> implements IImGroupOperateRecordService {

    @Autowired
    IImGroupNoticeService iImGroupNoticeService;


    @Override
    public Long generateOperateRecord(GroupOperateRecordDTO dto) {
        ImGroupOperateRecord operateRecord = new ImGroupOperateRecord();
        BeanUtils.copyProperties(dto,operateRecord);
        operateRecord.setChangedBy(dto.getCreatedBy());
        boolean flag = Constant.GROUP_EVENT_TYPE.CREATE.equals(dto.getEventType()) ||
                Constant.GROUP_EVENT_TYPE.APPLY.equals(dto.getEventType()) ||
                Constant.GROUP_EVENT_TYPE.DISMISS.equals(dto.getEventType()) ||
                Constant.GROUP_EVENT_TYPE.EXIT_GROUP.equals(dto.getEventType());
        if(flag){
            // 不需要被处理人信息
            operateRecord.setTargetUcUserId(null);
            operateRecord.setTargetUserId(null);
            operateRecord.setTargetUsername("");
            operateRecord.setTargetUserType(null);
        }
        this.save(operateRecord);
        return operateRecord.getId();
    }

    @Override
    public Long generateOperateRecordWhenHandleApply(ImGroupNotice groupNotice, Integer result) {
        Integer eventType = -1;
        if (Constant.GROUP_NOTICE_STATUS.AGREED.equals(result)) {
            eventType = Constant.GROUP_EVENT_TYPE.AGREE;
        }else {
            eventType = Constant.GROUP_EVENT_TYPE.REFUSE;
        }
        ImGroupOperateRecord operateRecord = new ImGroupOperateRecord();
        operateRecord.setGroupId(groupNotice.getGroupId());
        operateRecord.setEventType(eventType);

        operateRecord.setCreatedUserId(groupNotice.getToId());
        operateRecord.setCreatedBy(groupNotice.getToUcId());
        operateRecord.setCreatedUserType(groupNotice.getToType());
        operateRecord.setCreatedUsername(groupNotice.getToName());

        operateRecord.setTargetUserId(groupNotice.getFromId());
        operateRecord.setTargetUcUserId(groupNotice.getFromUcId());
        operateRecord.setTargetUserType(groupNotice.getFromType());
        operateRecord.setTargetUsername(groupNotice.getFromName());

        operateRecord.setChangedBy(groupNotice.getToUcId());

        this.save(operateRecord);
        return operateRecord.getId();
    }
}
