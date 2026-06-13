package com.naiterui.ehp.bs.doctor.facade.cooperation.hospital;

import com.naiterui.ehp.bs.doctor.bo.cooperation.hospital.databoard.DoctorInfoDataConfigVO;

import java.util.List;

/**
 * Created by IntelliJ IDEA
 * User: Administrator
 * Date: 2024/7/4
 * Time: 15:56
 * @author Administrator
 */
public interface CooperationDoctorDataConfigFacade {

    /**
     * 获取医生数据配置列表
     * @param ucUserId 乐桃用户id
     * @param doctorName 搜索医生名称
     * @return List<DoctorInfoDataConfigVO>
     */
    List<DoctorInfoDataConfigVO> getDoctorDataConfigList(Long ucUserId,String doctorName);

    /**
     * 获取医生数据配置列表
     * @param ucUserId 乐桃用户id
     * @param doctorName 搜索医生名称
     * @return List<DoctorInfoDataConfigVO>
     */
    List<DoctorInfoDataConfigVO> getDoctorOpenRecordList(Long ucUserId,String doctorName);
}
