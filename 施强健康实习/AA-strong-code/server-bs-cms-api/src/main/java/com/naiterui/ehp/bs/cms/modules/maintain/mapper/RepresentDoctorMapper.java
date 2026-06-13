package com.naiterui.ehp.bs.cms.modules.maintain.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.drstrong.health.mybatis.crypt.EncryptField;
import com.naiterui.ehp.bs.cms.common.constants.DsName;
import com.naiterui.ehp.bs.cms.modules.maintain.po.ExcelBsPO;
import com.naiterui.ehp.bs.cms.modules.maintain.po.ExcelDoctorPO;
import com.naiterui.ehp.bs.cms.modules.maintain.po.ExcelRepresentDeptPO;
import com.naiterui.ehp.bs.cms.modules.maintain.vo.ReDoctorExcelVO;
import org.apache.ibatis.annotations.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * @Auther: lw
 * @Date: 2020/5/19
 * @Description:
 */
@DS(DsName.EHP)
public interface RepresentDoctorMapper {
    /**
     * 医药代表部门
     * @return
     */
    @Transactional(readOnly = true)
    List<ExcelRepresentDeptPO> selectRepresentDept();

    /**
     * 已经存在的医药代表信息
     * @param busErpList
     * @return
     */
    @Transactional(readOnly = true)
    List<ExcelBsPO> selectBusInfo(@Param("busErpList") List<String> busErpList);
    
    /**
     * 已经存在的医药代表信息
     * @param excelExistList
     * @return
     */
    void updateBusInfo(@Param("list") List<ReDoctorExcelVO> excelExistList,@Param("userId")Long userId);

    /**
     * 查询医生id
     * @param docPhoneList
     * @return
     */
    @Transactional(readOnly = true)
    List<ExcelDoctorPO> selectDocInfo(@EncryptField @Param("docPhoneList") List<String> docPhoneList);

    /**
     * 插入新的医药代表
     * @param noExistReList
     * @param userId
     * @return
     */
    void insertRepresent(@Param("noExistReList")List<ReDoctorExcelVO> noExistReList, @Param("userId") Long userId);

    /**
     * 解绑医生所对应的代表
     * @param docIdList
     * @param userId
     */
    void updateDocRe(@Param("docIdList")List<Long> docIdList, @Param("userId") Long userId);
    
    /**
     * 绑定医药代表和医生
     * @param list
     * @param userId
     */
    void insertRepDoctor(@Param("list")List<ReDoctorExcelVO> list, @Param("userId") Long userId);

}