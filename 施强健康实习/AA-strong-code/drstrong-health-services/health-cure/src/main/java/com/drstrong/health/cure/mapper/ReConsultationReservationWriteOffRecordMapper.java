package com.drstrong.health.cure.mapper;


import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.drstrong.health.cure.entity.ReConsultationReservationWriteOffRecord;
import com.drstrong.health.cure.entity.servicepack.CureReserveOrder;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author gujiadi@cnstrong.cn
 * @date 2022/4/2
 */
public interface ReConsultationReservationWriteOffRecordMapper extends BaseMapper<ReConsultationReservationWriteOffRecord> {

    void saveReserveInfo(ReConsultationReservationWriteOffRecord reConsultationReservationWriteOffRecord);

    void saveReserveListInfo(@Param("list") List<ReConsultationReservationWriteOffRecord> writeOffRecordList);
}
