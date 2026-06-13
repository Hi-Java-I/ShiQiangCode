package com.naiterui.ehp.bs.doctor.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.common.dto.doctor.DrOutpatientInfoListDTO;
import com.naiterui.ehp.bs.doctor.domain.DrOutpatientInfo;
import com.naiterui.ehp.bs.doctor.dto.DrOutpatientInfoAddDTO;
import com.naiterui.ehp.bs.doctor.dto.DrOutpatientInfoCommonDTO;
import com.naiterui.ehp.bs.doctor.dto.DrOutpatientInfoDTO;
import com.naiterui.ehp.bs.doctor.dto.DrOutpatientInfoOperationRecordDTO;
import com.naiterui.ehp.bs.doctor.vo.DrOutpatientInfoOperationRecordVO;
import com.drstrong.health.common.vo.DrOutpatientInfoVO;

import java.util.Collection;
import java.util.List;

public interface DrOutpatientInfoService extends IService<DrOutpatientInfo> {

    /**
     * 添加医生坐诊机构
     *
     * @param request 请求参数
     */
    DrOutpatientInfoVO drOutpatientInfoAdd(DrOutpatientInfoAddDTO request);

    /**
     * 医生坐诊机构操作记录-查询列表
     *
     * @param request 查询参数
     * @return 操作记录结果列表
     */
    void drOutpatientInfoUpdate(List<DrOutpatientInfoDTO> request);

    /**
     * 删除医生坐诊机构
     *
     * @param request 删除参数
     */
    void drOutpatientInfoRemove(DrOutpatientInfoCommonDTO request);

    /**
     * 医生坐诊机构列表
     *
     * @param request 列表参数
     * @return 列表结果
     */
    List<DrOutpatientInfoVO> drOutpatientInfoList(DrOutpatientInfoCommonDTO request);

    /**
     * 医生坐诊机构详情
     *
     * @param request 详情参数
     * @return 详情结果
     */
    DrOutpatientInfoVO drOutpatientInfoDetail(DrOutpatientInfoCommonDTO request);

    /**
     * 医生坐诊机构操作记录-查询最新一条
     *
     * @param request 查询参数
     * @return 操作记录结果
     */
    DrOutpatientInfoOperationRecordVO drOutpatientInfoLatestOperationRecord(DrOutpatientInfoOperationRecordDTO request);

    /**
     * 根据医生ID查询坐诊机构
     * 非第一执业机构
     *
     * @param ucDoctorId
     * @return
     */
    List<DrOutpatientInfo> selectByUcDoctorId(Long ucDoctorId);


    /**
     * 根据ID删除
     * @param id
     * @return
     */
    int removeById(Long id);

    /**
     * 根据ID查询
     * @param dto
     * @return
     */
    List<DrOutpatientInfoVO> commonListOutpatientInfo(DrOutpatientInfoListDTO dto);

    /**
     * 根据医院ID查询
     *
     * @param hospitalIds
     * @return
     */
    List<DrOutpatientInfo> listByHospitalIds(Collection<Long> hospitalIds);
}