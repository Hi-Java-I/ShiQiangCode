package com.naiterui.ehp.bs.emr.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.naiterui.ehp.bs.emr.dto.ChecklistListDTO;
import com.naiterui.ehp.bs.emr.entity.mysql.Checklist;
import com.naiterui.ehp.bs.emr.vo.checklist.ChecklistCommonVO;
import com.naiterui.ehp.bs.emr.vo.checklist.ChecklistDetailVO;
import com.naiterui.ehp.bs.emr.vo.checklist.ChecklistListVO;
import com.naiterui.ehp.bs.emr.vo.healtharchives.HealthArchivesParam;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Set;

/**
 * <p>
 * 检查单主表 Mapper 接口
 * </p>
 *
 * @author cf
 * @since 2022-03-21
 */
@Mapper
public interface ChecklistMapper extends BaseMapper<Checklist> {

    /**
     * 表单初始化树
     *
     * @param set
     * @return
     */
    List<ChecklistDetailVO> checklistItemInit(@Param("checklistIds") Set<Integer> set);

    /**
     * //获取有录入的检查单id
     *
     * @param checklistId
     * @return
     */
    Set<Integer> getChecklistId(@Param("checklistId") Long checklistId);


    /**
     * 医助检查单列表
     * @param checklistListDTO
     * @return
     */
    List<ChecklistListVO> getChecklistListVO(ChecklistListDTO checklistListDTO);

    /**
     * 获取所有检查单类别
     * @return
     */
    Set<Integer> selectAllType();

    List<ChecklistCommonVO> getChecklistPage(@Param("healthArchivesParam") HealthArchivesParam healthArchivesParam);
}
