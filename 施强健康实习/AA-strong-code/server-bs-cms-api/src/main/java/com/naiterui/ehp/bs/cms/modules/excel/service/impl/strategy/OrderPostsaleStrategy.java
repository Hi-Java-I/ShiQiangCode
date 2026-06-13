package com.naiterui.ehp.bs.cms.modules.excel.service.impl.strategy;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.excel.EasyExcel;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.order.model.vo.CmsOrderInfoVO;
import com.drstrong.health.postsale.model.request.CMSPostsaleRequest;
import com.drstrong.health.postsale.model.response.CMSExportPostsaleInfoVO;
import com.drstrong.health.postsale.model.response.CMSPostsaleInfoVO;
import com.drstrong.health.postsale.model.result.ResultVO;
import com.drstrong.health.postsale.remote.api.PostsaleManageFacade;
import com.naiterui.ehp.bs.cms.modules.excel.dto.ExportInfoDTO;
import com.naiterui.ehp.bs.cms.modules.excel.enums.ExcelBusinessEnum;
import com.naiterui.ehp.bs.cms.modules.excel.service.ExportStrategy;
import com.naiterui.ehp.bs.cms.modules.file.service.FileService;
import com.naiterui.ehp.bs.cms.modules.healthmall.model.CMSPostsaleInfoExcel;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StopWatch;

import javax.annotation.Resource;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * @Author: liuyi
 * @CreateTime: 2024-09-02
 * @Description: 订单管理-售后订单
 * @Version: 1.0
 */
@Service
@Slf4j
public class OrderPostsaleStrategy implements ExportStrategy {

    @Resource
    private PostsaleManageFacade postsaleManage;

    @Resource
    private FileService fileService;

    @Value("${cms.export.max.limit:100000}")
    private Integer maxQueryLimit;

    @Value("${cms.export.one.limit:10000}")
    private Integer oneQueryLimit;


    @Override
    public ExportInfoDTO executeQueryAndConvert(Object request) {
        log.info("OrderPostsaleStrategy executeQueryAndConvert 入参:{}", JSONObject.toJSONString(request));
        StopWatch stopWatch = new StopWatch();
        stopWatch.start("query");
        String businessName = ExcelBusinessEnum.ORDER_POSTSALE_DETAIL.getBusinessName();
        Date date = DateUtil.date();
        businessName = businessName + "导出" + (DateUtil.month(date) + 1) + "月" + DateUtil.dayOfMonth(date) + "日";
        CMSPostsaleRequest requestResult = JSON.parseObject((String) request, CMSPostsaleRequest.class);
        requestResult.setPageSize(oneQueryLimit);
        ResultVO<PageResult<CMSExportPostsaleInfoVO>> listResultVO = postsaleManage.queryPostsaleList(requestResult);
        ExportInfoDTO fail = verifyExportInfoDTO(listResultVO);
        if (fail != null) {
            return fail;
        }
        log.info("OrderPostsaleStrategy executeQueryAndConvert 查询总量:{}", listResultVO.getData().getTotalCount());
        int totalPage = listResultVO.getData().getTotalPage();
        List<CMSExportPostsaleInfoVO> allList = new ArrayList<>(listResultVO.getData().getList());
        for (int i = 2; i <= totalPage; i++) {
            requestResult.setPageNo(i);
            listResultVO = postsaleManage.queryPostsaleList(requestResult);
            fail = verifyExportInfoDTO(listResultVO);
            if (fail != null) {
                return fail;
            }
            allList.addAll(listResultVO.getData().getList());
        }
        List<CMSPostsaleInfoExcel> excelVOList = BeanUtil.copyToList(allList, CMSPostsaleInfoExcel.class);
        try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            EasyExcel.write(outputStream, CMSPostsaleInfoExcel.class).sheet(businessName).doWrite(excelVOList);
            ByteArrayInputStream inputStream = new ByteArrayInputStream(outputStream.toByteArray());
            //上传excel
            ExportInfoDTO exportInfoDTO = fileService.uploadExcel(inputStream, businessName);
            stopWatch.stop();
            log.info("OrderPostsaleStrategy executeQueryAndConvert 整体耗时:{}",stopWatch.getLastTaskTimeMillis());
            if (exportInfoDTO.getCode() != 0) {
                return ExportInfoDTO.fail(exportInfoDTO.getErrorMsg());
            }
            return ExportInfoDTO.success(exportInfoDTO.getUrl());
        } catch (IOException e) {
            log.error("uploadExcel failed,caused by:", e);
            return ExportInfoDTO.fail("文件转化错误");
        }
    }

    private ExportInfoDTO verifyExportInfoDTO(ResultVO<PageResult<CMSExportPostsaleInfoVO>> listResultVO) {
        if (Objects.isNull(listResultVO)){
            return ExportInfoDTO.fail("导出失败，查询列表接口异常");
        }
        if (StrUtil.isNotBlank(listResultVO.getMsg())) {
            return ExportInfoDTO.fail(listResultVO.getMsg());
        }
        if (Objects.isNull(listResultVO.getData()) || CollectionUtil.isEmpty(listResultVO.getData().getList())){
            return ExportInfoDTO.fail("导出失败，导出过程中查询列表为空");
        }
        if (listResultVO.getData().getTotalCount() > maxQueryLimit) {
            return ExportInfoDTO.fail("导出数据量大于" + maxQueryLimit + "条，不可导出");
        }
        return null;
    }
}
