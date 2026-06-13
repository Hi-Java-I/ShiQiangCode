package com.naiterui.ehp.bs.cms.modules.drugblacklist.mapper;


import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.naiterui.ehp.bs.cms.common.constants.DsName;
import com.naiterui.ehp.bs.cms.modules.drugblacklist.dto.PatientDrugBlacklistSearchDTO;
import com.naiterui.ehp.bs.cms.modules.drugblacklist.entity.PatientDrugBlacklist;
import com.naiterui.ehp.bs.cms.modules.drugblacklist.vo.PatientDrugBlacklistVO;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @author zws
 */
@Repository
@DS(DsName.EHP)
public interface PatientDrugBlacklistMapper extends BaseMapper<PatientDrugBlacklist> {
    IPage<PatientDrugBlacklistVO> patientDrugBlacklistPageList(Page<Long> pageParam, @Param("patientDrugBlacklistSearchDTO") PatientDrugBlacklistSearchDTO patientDrugBlacklistSearchDTO);

    /**
     * 获取在患者药品黑名单中的药品
     */
    List<Long> getInDrugBlacklistByUcPatientIdAndSkuIds(@Param("ucPatientId") Long ucPatientId,
                                                        @Param("productIdList") List<Long> productIdList);
}