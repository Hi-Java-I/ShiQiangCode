package com.drstrong.health.message.tccc.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.enums.DelFlagEnum;
import com.drstrong.health.message.tccc.dto.CreateSeatDTO;
import com.drstrong.health.message.tccc.entity.TccUserSeatLog;
import com.drstrong.health.message.tccc.entity.TcccSeat;
import com.drstrong.health.message.tccc.enums.TcccOperateTypeEnum;
import com.drstrong.health.message.tccc.service.ITccUserSeatLogService;
import com.drstrong.health.message.tccc.mapper.TccUserSeatLogMapper;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;

/**
 * @author chengliangliang
 * &#064;description  针对表【tcc_user_seat_log(注册坐席记录日志表)】的数据库操作Service实现
 * @createDate 2024-09-09 15:39:55
 */
@Service
public class TccUserSeatLogServiceImpl extends ServiceImpl<TccUserSeatLogMapper, TccUserSeatLog> implements ITccUserSeatLogService {
    /**
     * 保存删除虚拟坐席时的日志记录
     *
     * @param tcccSeatList 虚拟坐席列表
     * @param isExecuteOk 是否执行成功
     */
    @Override
    public void saveDeleteUserSeatLog(List<TcccSeat> tcccSeatList, boolean isExecuteOk) {
        if (CollectionUtils.isEmpty(tcccSeatList)) {
            return;
        }

        List<TccUserSeatLog> tccUserSeatLogList = new ArrayList<>();
        tcccSeatList.forEach(tcccSeat -> {
            TccUserSeatLog tccUserSeatLog = new TccUserSeatLog();
            BeanUtil.copyProperties(tcccSeat, tccUserSeatLog);

            tccUserSeatLog.setCreatedBy(0L);
            tccUserSeatLog.setChangedBy(0L);
            tccUserSeatLog.setUcUserId(tcccSeat.getSeatUcUserId());
            tccUserSeatLog.setMobile(tcccSeat.getSeatPhone());
            tccUserSeatLog.setIsDeleted(DelFlagEnum.NO.getValue());
            tccUserSeatLog.setOperateType(TcccOperateTypeEnum.DELETE_SEAT.getCode());
            tccUserSeatLog.setIsSuccess(isExecuteOk ? 1 : 0);
            tccUserSeatLog.setResMessage(isExecuteOk ? "虚拟坐席删除成功" : "虚拟坐席删除失败");
            tccUserSeatLog.setUserName(tcccSeat.getSeatName());
            tccUserSeatLogList.add(tccUserSeatLog);
        });
        this.saveBatch(tccUserSeatLogList);
    }

    /**
     * 保存注册日志信息
     * @param createSeatDTO
     * @param message 用户id
     * @param tcccOperateTypeEnum 操作类型
     */
    @Override
    public void saveRegisterTccUserSeatLog(CreateSeatDTO createSeatDTO, String message, TcccOperateTypeEnum tcccOperateTypeEnum){
        TccUserSeatLog tccUserSeatLog = new TccUserSeatLog();
        tccUserSeatLog.setMobile(createSeatDTO.getPhone());
        tccUserSeatLog.setCreatedBy(createSeatDTO.getUcUserId());
        tccUserSeatLog.setChangedBy(createSeatDTO.getUcUserId());
        tccUserSeatLog.setSeatErpId(createSeatDTO.getStaffNumber());
        tccUserSeatLog.setSeatType(createSeatDTO.getUserRole());
        tccUserSeatLog.setUcUserId(createSeatDTO.getUcUserId());
        tccUserSeatLog.setSeatEmail(createSeatDTO.getEmail());
        tccUserSeatLog.setUserName(createSeatDTO.getName());
        tccUserSeatLog.setOperateType(tcccOperateTypeEnum.getCode());
        tccUserSeatLog.setResMessage(message);
        tccUserSeatLog.setIsSuccess(message.contains("成功")?1:0);
        this.save(tccUserSeatLog);
    }
}




