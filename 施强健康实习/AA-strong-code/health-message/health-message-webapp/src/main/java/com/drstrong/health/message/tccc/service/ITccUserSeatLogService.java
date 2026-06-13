package com.drstrong.health.message.tccc.service;

import com.drstrong.health.message.tccc.dto.CreateSeatDTO;
import com.drstrong.health.message.tccc.entity.TccUserSeatLog;
import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.message.tccc.entity.TcccSeat;
import com.drstrong.health.message.tccc.enums.TcccOperateTypeEnum;
import java.util.List;

/**
* @author aliangstory
* @description 针对表【tcc_user_seat_log(注册坐席记录日志表)】的数据库操作Service
* @createDate 2024-09-09 15:39:55
*/
public interface ITccUserSeatLogService extends IService<TccUserSeatLog> {

    /**
     * 删除虚拟坐席的保存日志数据
     * @param tcccSeatList 虚拟坐席列表数据
     * @param isExecuteOk 是否执行成功
     */
   void saveDeleteUserSeatLog(List<TcccSeat> tcccSeatList, boolean isExecuteOk);

    /**
     * 新增虚拟坐席的保存日志数据
     * @param createSeatDTO 创建虚拟坐席对象
     * @param message 消息名称
     * @param tcccOperateTypeEnum 操作类型
     */
   void saveRegisterTccUserSeatLog(CreateSeatDTO createSeatDTO, String message, TcccOperateTypeEnum tcccOperateTypeEnum);
}
