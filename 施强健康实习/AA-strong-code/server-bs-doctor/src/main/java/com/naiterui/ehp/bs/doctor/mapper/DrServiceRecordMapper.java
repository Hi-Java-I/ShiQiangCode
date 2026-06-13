package com.naiterui.ehp.bs.doctor.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.drstrong.health.common.request.DoctorServiceRecordRequest;
import com.drstrong.health.common.vo.evaluation.DoctorServiceRecordVO;
import com.drstrong.health.common.vo.evaluation.SynthesisedEvaluationVO;
import com.naiterui.ehp.bs.doctor.domain.ServiceRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * <p>
 * 医生服务记录 Mapper 接口
 * </p>
 *
 * @author zhangzhenwu
 * @since 2023-10-16
 */
@Mapper
public interface DrServiceRecordMapper extends BaseMapper<ServiceRecord> {

    /**
     * 医生服务记录分页列表
     *
     * @param page
     * @param request
     * @return
     */
    Page<DoctorServiceRecordVO> getDoctorServiceRecordList(IPage<SynthesisedEvaluationVO> page,
                                                           @Param("request") DoctorServiceRecordRequest request);

    /**
     * 服务记录详情
     *
     * @param id
     * @return
     */
    DoctorServiceRecordVO getDetailById(Long id);
}
