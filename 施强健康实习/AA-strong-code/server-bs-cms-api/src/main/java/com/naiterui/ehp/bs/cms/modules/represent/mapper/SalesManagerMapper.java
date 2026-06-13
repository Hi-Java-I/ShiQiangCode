package com.naiterui.ehp.bs.cms.modules.represent.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.drstrong.health.mybatis.crypt.EncryptField;
import com.naiterui.ehp.bs.cms.common.constants.DsName;
import com.naiterui.ehp.bs.cms.modules.represent.dto.RepresentBindDoctorDTO;
import com.naiterui.ehp.bs.cms.modules.represent.vo.OpenReservationHistoryDoctorVO;
import com.naiterui.ehp.bs.cms.modules.represent.vo.RepresentBindDoctorVO;
import com.naiterui.ehp.bs.cms.modules.represent.vo.RepresentLeaveVO;
import com.naiterui.ehp.bs.cms.modules.represent.vo.SearchRepresentInfoVO;
import com.naiterui.ehp.bs.cms.modules.template.vo.LabelDoctorBO;
import org.apache.ibatis.annotations.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * @Auther: liping
 * @Date: 2021/8/24
 * @Description:
 */
@DS(DsName.EHP)
public interface SalesManagerMapper {

    /**
     * 根据ERP编号获取茴茴id
     * @param erpId
     * @return
     */
    Long getBusinessIdByErpId(@Param("erpId") String erpId);

    /**
     * 根据茴茴id获取ERP编号
     * @param businessId
     * @return
     */
    String getErpIdByBusinessId(@Param("businessId") Long businessId);

    /**
     * 根据导入医生号码获取医生信息
     * @param phone
     * @return
     */
    RepresentBindDoctorDTO getDoctorInfoByPhone(@EncryptField @Param("phone") String phone);

    LabelDoctorBO getDoctorInfoById(@Param("doctorId") Long doctorId);


    /**
     * 导入信息插表
     * @param importList
     */
    void insertImportList(@Param("importList") List<RepresentBindDoctorVO> importList);

    /**
     * 获取导入信息
     * @param excelBatchId
     * @return
     */
    List<RepresentBindDoctorVO> getImportList(@Param("excelBatchId") String excelBatchId);

    /**
     * 获取导入结果信息
     * @param excelBatchId
     * @return
     */
    List<RepresentBindDoctorVO> getReturnList(@Param("excelBatchId") String excelBatchId);

    /**
     * 检查医生是否有绑定未离职代表
     * @param doctorId
     * @return
     */
    Integer checkRepresentDoctorRelation(@Param("doctorId") Long doctorId);

    /**
     * 绑定员工和医生
     * @param representBindDoctorVO
     */
    Integer insertRepresentDoctorRelation(@Param("representBindDoctorVO") RepresentBindDoctorVO representBindDoctorVO);

    /**
     * 修改导入结果
     * @param operateList
     */
    void updateImportResult(@Param("operateList") List<RepresentBindDoctorVO> operateList);

    /**
     * 获取离职员工信息
     * @param searchKey
     * @return
     */
    List<RepresentLeaveVO> getLeaveRepresentList(@Param("searchKey") String searchKey);

    /**
     * 姓名模糊搜索或者编号精确搜索代表
     * @param searchKey
     * @return
     */
    @Transactional(readOnly = true)
    List<SearchRepresentInfoVO> searchRepresentInfoList(@Param("searchKey") String searchKey);

    /**
     * 获取未打开预约开关或者未设置出诊时间的历史医生数据
     * @param consultationTime
     * @return
     */
    List<OpenReservationHistoryDoctorVO> getWaitDealHistoryDoctorData(@Param("consultationTime") String consultationTime);

}
