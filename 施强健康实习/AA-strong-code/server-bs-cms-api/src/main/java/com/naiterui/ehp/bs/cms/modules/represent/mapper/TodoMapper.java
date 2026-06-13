package com.naiterui.ehp.bs.cms.modules.represent.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.naiterui.ehp.bs.cms.common.constants.DsName;
import com.naiterui.ehp.bs.cms.modules.dataCenter.vo.ProductSalesHistoryQueryVO;
import com.naiterui.ehp.bs.cms.modules.represent.dto.RepresentInfoDTO;
import org.apache.ibatis.annotations.Param;
import org.springframework.transaction.annotation.Transactional;

/**
 * @Auther: lw
 * @Date: 2020/11/10
 * @Description:
 */
@DS(DsName.EHP)
public interface TodoMapper {
    /**
     * 获取未有部门的员工
     * @param page
     * @return
     */
    @Transactional(readOnly = true)
    Page<RepresentInfoDTO> selectTodoRepresentListPage(@Param("page") IPage<ProductSalesHistoryQueryVO> page,@Param("representId") Long representId,@Param("searchKey") String searchKey);

    /**
     * 查询指定代表是否未添加架构
     * @param representId
     * @return
     */
    @Transactional(readOnly = true)
    Long selectTodoRepresentListById(@Param("representId") Long representId);

}