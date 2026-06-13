package com.naiterui.ehp.bs.patient.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.naiterui.ehp.bp.domain.DrMessageConsultOrder;
import com.naiterui.ehp.bs.patient.vo.inquiry.MessageConsultOrderVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

/**
 * @author: zkp
 * @Date: 2021/6/28
 */
@Mapper
public interface MessageConsultOrderMapper extends BaseMapper<DrMessageConsultOrder> {



    List<MessageConsultOrderVO> getList(@Param("patientId") Long patientId, @Param("start") Integer start, @Param("num") Integer num, @Param("before") Date before);

    int getListCount(@Param("patientId") Long patientId, @Param("before") Date before);

    MessageConsultOrderVO getMessageConsultOrder(@Param("id") Long id);

    void updateMessageConsultOrderStatus(@Param("id") Long id, @Param("status") Integer status);


    List<MessageConsultOrderVO> getMessageConsultOrderStatus(@Param("patientId") Long patientId, @Param("doctorIds")List<Long> doctorIds);


    DrMessageConsultOrder getConsultOrder(@Param("patientId") Long patientId, @Param("doctorId")Long doctorId, @Param("status") Integer status);

    List<DrMessageConsultOrder> findByStatusAndChangeAtBefore(@Param("status")Integer status, @Param("changedAt")Date changedAt);

}
