package com.naiterui.ehp.bs.cms.modules.settlement.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import com.alibaba.excel.EasyExcel;
import com.drstrong.health.common.enums.YesNoEnum;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.finance.model.request.SettlementAccountRequest;
import com.drstrong.health.finance.model.response.SettlementAccountExportResponse;
import com.drstrong.health.finance.remote.api.SettlementApi;
import com.naiterui.ehp.bs.cms.modules.settlement.response.SettlementAccountExportVO;
import com.naiterui.ehp.bs.cms.modules.settlement.service.ISettlementService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.net.URLEncoder;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2022/10/17
 */
@Slf4j
@Service
public class SettlementServiceImpl implements ISettlementService {

    @Resource
    SettlementApi settlementApi;

    @Override
    public void accountExport(SettlementAccountRequest settlementAccountRequest, HttpServletRequest request, HttpServletResponse response) throws Exception {
        log.info("结算账户导出,入参：{}", settlementAccountRequest);
        settlementAccountRequest.setExportFlag(YesNoEnum.YES.getValue());
        List<SettlementAccountExportResponse> responseList = settlementApi.accountExport(settlementAccountRequest).getData();
        List<SettlementAccountExportVO> exportResponses = responseList.stream().map(x -> BeanUtil.toBean(x, SettlementAccountExportVO.class)).collect(Collectors.toList());
        if (CollectionUtil.isEmpty(exportResponses)) {
            throw new BusinessException("下载失败，文件不存在");
        }
        //枚举替换
        response.setContentType("application/vnd.ms-excel");
        response.setCharacterEncoding("utf-8");
        //可以防止中文乱码
        String fileName = URLEncoder.encode("结算账户列表", "UTF-8");
        response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".xlsx");
        EasyExcel.write(response.getOutputStream(), SettlementAccountExportVO.class).sheet("结算账户列表").doWrite(exportResponses);
    }
}
