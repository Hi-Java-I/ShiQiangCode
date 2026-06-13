package com.naiterui.ehp.bs.doctor.dao;

import com.drstrong.health.cooperation.hospital.model.request.doctor.DoctorListRequest;
import com.drstrong.health.cooperation.hospital.model.response.PageVO;
import com.drstrong.health.cooperation.hospital.model.response.doctor.DoctorListResponse;
import com.naiterui.common.repository.hibernate.IEntityDao;
import com.naiterui.common.repository.page.Page;
import com.naiterui.ehp.bp.bo.doctor.AuthorizeAssistentBO;
import com.naiterui.ehp.bp.domain.Doctor;
import com.naiterui.ehp.bs.doctor.dto.DoctorInfoDTO;
import com.naiterui.ehp.bs.doctor.dto.DoctorReserveDTO;
import com.naiterui.ehp.bs.doctor.vo.DoctorCityVO;
import com.naiterui.ehp.bs.doctor.vo.EasemobDoctorVO;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.math.BigInteger;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Set;

public interface IDoctorDao extends IEntityDao<Doctor, Long> {

    /**
     * 根据医生id查询医生
     * @param doctorId
     * @return
     */
    Doctor getDoctorById(Long doctorId);

    /**
     * <根据手机号查记录>
     * @param phone
     * @return Doctor <返回值描述>
     * @Throws 异常信息
     * @History 2015-8-31 下午2:55:47 by guoyongxiang
     */
    Doctor getDoctorByPhone(String phone);

    Doctor getDoctorByUserId(Long doctorId);

    /**
     * 按照指定时间获取，该时间之前的未登陆的医生信息
     * IDoctorDao.findUnLoginByTime()
     * @Author chenlin
     * @Date 2016年3月28日
     * @since 1.0.0
     * @param start
     * @param end
     * @param pageNo
     * @param pageSize
     * @return
     */
    Page<Doctor> findUnLoginByTime(Date start, Date end, int pageNo, int pageSize);

    /**
     * 获取医生map(id,实体)
     * IDoctorDao.getDoctorMap()

     * @Date 2016年3月29日
     * @since 2.2.1
     * @param doctorIds
     * @return
     */
    Map<Long, Doctor> getDoctorMap(Set<Long> doctorIds);

    /**
     * 获取环信医生资料信息
     * DoctorDaoImpl.getEasemobDoctorInfo()
     * @Author guoyongxiang
     * @Date 2017年2月16日
     * @since 1.0.0
     * @return
     */
    @Deprecated
    EasemobDoctorVO getEasemobDoctorInfo(String phone);

    /**
     * 环信获取客户信息
     * DoctorDaoImpl.getEasemobDoctorInfo()
     * @Author guoyongxiang
     * @Date 2017年2月20日
     * @since 1.0.0
     * @param doctorId
     * @return
     */
    EasemobDoctorVO getEasemobDoctorInfoById(Long doctorId);

    /**
     * 返回指定标签类型的所有医生ID
     * IDoctorDao.getDoctorListForLabelType()
     * @Author fangguanhong
     * @Date 2017年6月28日
     * @since 1.0.0
     * @param type
     * @return
     */
    List<BigInteger> getDoctorListForLabelType(Integer type);

    /**
     * 根据id集合获取医生医院的城市信息
     * @Author fanjd
     * @Date 2017年9月14日
     * @since 1.0.0
     * @param ids
     * @return
     */
    List<DoctorCityVO> getDoctorCity(Set<Long> ids);

    /**
     * 获取患者的私人医生
     * @param ucPatientId 用户中心的id
     * @param accountStatus
     * @return
     */
    List<Doctor> getPersonalDoctors(Long ucPatientId, int accountStatus);

    /**
     * 根据医生ID信息获取特殊价格显示医生城市信息(城市信息为ODC端配置的特殊城市ID)
     * IDoctorDao.getDrSpecialCity()
     * @Author fangguanhong
     * @Date 2017年11月14日
     * @since 1.0.0
     * @param drIds
     * @return
     */
    Map<Long, Integer> getDrSpecialCity(String drIds);

    /**
     * 查询指定医生列表
     * IDoctorDao.getDoctors()
     * @Author Amber
     * @Date 2018年1月16日
     * @since 1.0.0
     * @param doctorIds
     * @return
     */
    List<Doctor> getDoctors(Set<Long> doctorIds);

    List<DoctorReserveDTO> getDoctorByIds(Set<Long> doctorIds);

    List<DoctorInfoDTO> getDoctorInfoByIds(Set<Long> doctorIds);

    /**
     * 更新医生状态
     * @param doctorId
     * @param recordStatus 备案通过 2
     * @param operator 更新操作人
     */
    void updateDoctorRecordStatus(Long doctorId,Integer recordStatus,String operator);

    /**
     * 更新医生授权医助状态
     * @param authorizeAssistentBO
     */
    void updateDoctorAuthorizeAssistent(AuthorizeAssistentBO authorizeAssistentBO);

    /**
     * 根据ucId查询doctor
     * @param doctorUcId
     * @return
     */
    Doctor getDoctorByUcId(Long doctorUcId);

    List<Doctor> getDoctorByUcIds(List<Long> ucDoctorIds);

    List<Doctor> getDoctorInfoByName(String name);

}