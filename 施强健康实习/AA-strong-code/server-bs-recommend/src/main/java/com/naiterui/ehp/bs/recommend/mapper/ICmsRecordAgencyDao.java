package com.naiterui.ehp.bs.recommend.mapper;

import com.naiterui.ehp.bp.domain.record.DrRecordRelation;
import com.naiterui.ehp.bp.domain.record.RecordAgency;
import org.apache.ibatis.annotations.Mapper;

/**
 * @Auther: lw
 * @Date: 2020/8/2
 * @Description:
 */
@Mapper
public interface ICmsRecordAgencyDao {
    /**
     * 查询备案医院
     * @param id
     * @return
     */
    RecordAgency selectRecordAgencyById(Integer id);

    /**
     * 查询医生备案医院
     */
   DrRecordRelation selectRecordAgencyByDoctorId(Long doctorId);
}
