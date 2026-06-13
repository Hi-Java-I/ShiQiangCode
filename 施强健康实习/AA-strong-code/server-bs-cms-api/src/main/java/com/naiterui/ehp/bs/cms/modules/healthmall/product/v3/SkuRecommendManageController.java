package com.naiterui.ehp.bs.cms.modules.healthmall.product.v3;

import cn.hutool.json.JSONUtil;
import com.alibaba.excel.EasyExcel;
import com.drstrong.health.common.utils.DateUtil;
import com.drstrong.health.product.model.dto.product.SkuBaseDTO;
import com.drstrong.health.product.model.request.sku.recommend.PageSkuRecommendRequest;
import com.drstrong.health.product.model.request.sku.recommend.SaveRecommendRequest;
import com.drstrong.health.product.model.response.PageVO;
import com.drstrong.health.product.model.response.product.v3.recommend.SkuRecommendManageResponse;
import com.drstrong.health.product.model.response.result.ResultVO;
import com.drstrong.health.product.remote.api.product.SkuRecommendManageRemoteApi;
import com.google.common.collect.Lists;
import com.naiterui.ehp.bs.cms.modules.healthmall.model.sku.SkuRecommendResponseExcel;
import com.naiterui.ehp.bs.cms.modules.security.security.JwtUser;
import com.naiterui.ehp.bs.cms.modules.security.utils.UserUtils;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.net.URLEncoder;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Objects;

/**
 * @author liuqiuyi
 * @date 2023/7/14 17:27
 */
@RestController
@RequestMapping("/auth/sku/recommend")
@Slf4j
public class SkuRecommendManageController {
    @Resource
    SkuRecommendManageRemoteApi skuRecommendManageRemoteApi;

    @ApiOperation("新增/编辑推荐药品")
    @PostMapping({"/save-or-update"})
    @PreAuthorize("hasPermission(authenticated,'sku:recommend:saveOrUpdate')")
    public ResultVO<Void> saveOrUpdateRecommend(@RequestBody @Valid SaveRecommendRequest saveRecommendRequest) {
        JwtUser user = UserUtils.getUser();
        saveRecommendRequest.setOperatorId(user.getId());
        saveRecommendRequest.setOperatorName(user.getUsername());
        return skuRecommendManageRemoteApi.saveOrUpdateRecommend(saveRecommendRequest);
    }

    @ApiOperation("删除推荐药品")
    @PostMapping({"/delete-by-skuCode"})
    @PreAuthorize("hasPermission(authenticated,'sku:recommend:deleteBySkucode')")
    public ResultVO<Void> deleteBySkuCode(@RequestBody SkuBaseDTO skuBaseDTO) {
        JwtUser user = UserUtils.getUser();
        skuBaseDTO.setOperatorId(user.getId());
        skuBaseDTO.setOperatorName(user.getUsername());
        return skuRecommendManageRemoteApi.deleteBySkuCode(skuBaseDTO);
    }

    @ApiOperation("分页查询推荐药品")
    @PostMapping({"/page/query"})
    @PreAuthorize("hasPermission(authenticated,'sku:recommend:page:query')")
    public ResultVO<PageVO<SkuRecommendManageResponse>> pageQuery(@RequestBody PageSkuRecommendRequest pageSkuRecommendRequest) {
        return skuRecommendManageRemoteApi.pageQuery(pageSkuRecommendRequest);
    }

    @ApiOperation("按条件查询推荐药品并导出")
    @PostMapping({"/list/query/export"})
    @PreAuthorize("hasPermission(authenticated,'sku:recommend:list:export')")
    public void listQuery(@RequestBody PageSkuRecommendRequest pageSkuRecommendRequest, HttpServletResponse response) throws Exception {
        ResultVO<List<SkuRecommendManageResponse>> listResultVO = skuRecommendManageRemoteApi.listQuery(pageSkuRecommendRequest);
        if (Objects.isNull(listResultVO) || CollectionUtils.isEmpty(listResultVO.getData())) {
            log.info("要导出的数据为空,请求的入参为:{}", JSONUtil.toJsonStr(pageSkuRecommendRequest));
            throw new RuntimeException("未查询到需要导出的数据");
        }
        List<SkuRecommendManageResponse> skuRecommendManageResponseList = listResultVO.getData();
        List<SkuRecommendResponseExcel> skuRecommendResponseExcels = Lists.newArrayListWithCapacity(skuRecommendManageResponseList.size());
        skuRecommendManageResponseList.forEach(skuRecommendManageResponse -> {
            SkuRecommendResponseExcel skuRecommendResponseExcel = new SkuRecommendResponseExcel();
            BeanUtils.copyProperties(skuRecommendManageResponse, skuRecommendResponseExcel);
            if (!CollectionUtils.isEmpty(skuRecommendManageResponse.getKeywordList())) {
                skuRecommendResponseExcel.setKeywordStr(String.join(",", skuRecommendManageResponse.getKeywordList()));
            } else {
                skuRecommendResponseExcel.setKeywordStr("");
            }
            skuRecommendResponseExcel.setCreateTime(skuRecommendManageResponse.getCreateTime().format(DateTimeFormatter.ofPattern(DateUtil.DATE_TIME_FORMAT)));
            skuRecommendResponseExcels.add(skuRecommendResponseExcel);
        });
        response.setContentType("application/vnd.ms-excel");
        response.setCharacterEncoding("utf-8");
        //可以防止中文乱码
        String fileName = URLEncoder.encode("药品推荐库导出明细", "UTF-8");
        response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".xlsx");
        EasyExcel.write(response.getOutputStream(), SkuRecommendResponseExcel.class).sheet("药品推荐库导出明细").doWrite(skuRecommendResponseExcels);
    }
}
