package com.naiterui.ehp.bs.cms.modules.doctorLabel.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.drstrong.health.message.model.response.middleground.OrgResponse;
import com.naiterui.ehp.bs.cms.common.constants.DsName;
import com.naiterui.ehp.bs.cms.modules.doctorLabel.dto.LabelDetailDTO;
import com.naiterui.ehp.bs.cms.modules.doctorLabel.dto.LabelInfoDTO;
import com.naiterui.ehp.bs.cms.modules.doctorLabel.entity.DlLabelInfoEntity;
import com.naiterui.ehp.bs.cms.modules.doctorLabel.vo.LabelInfoVO;
import com.naiterui.ehp.bs.cms.modules.doctorLabel.vo.LabelVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
 * 标签表 Mapper 接口
 * </p>
 *
 * @author liping
 * @since 2022-01-13
 */
@DS(DsName.EHP)
public interface DlLabelInfoMapper extends BaseMapper<DlLabelInfoEntity> {

    Page<LabelVO> selectLabelByCondition(@Param("page") IPage<LabelVO> page, @Param("query") LabelInfoDTO query);

    void insertLabel(@Param("label") DlLabelInfoEntity dlLabelInfoEntity);

    LabelVO selectLabelVOByLabelId(@Param("query") LabelDetailDTO query);

    Integer selectLabelCountByName(@Param("labelName") String labelName);

    Integer selectLabelCountById(@Param("labelId") String labelId);

    Integer selectLabelCountByIdName(@Param("labelName") String labelName, @Param("labelId") String labelId);

    List<LabelInfoVO> getLabelList(Integer systemType, String labelName);

    List<OrgResponse> selectByIds(@Param("ids") List<Integer> ids);
}
