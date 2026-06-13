package com.naiterui.ehp.bs.cms.modules.app.service.impl;

import cn.hutool.core.util.StrUtil;
import com.alibaba.excel.EasyExcel;
import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.drstrong.health.user.enums.ActivityEnum;
import com.naiterui.ehp.bp.domain.Feedback;
import com.naiterui.ehp.bs.cms.common.constants.DsName;
import com.naiterui.ehp.bs.cms.common.enums.FeedbackEnum;
import com.naiterui.ehp.bs.cms.common.enums.SourceEnum;
import com.naiterui.ehp.bs.cms.common.utils.DateUtils;
import com.naiterui.ehp.bs.cms.common.vo.PageParamsVO;
import com.naiterui.ehp.bs.cms.modules.app.mapper.FeedbackManagerMapper;
import com.naiterui.ehp.bs.cms.modules.app.service.FeedbackManagerService;
import com.naiterui.ehp.bs.cms.modules.app.vo.FeedbackVO;

import com.naiterui.ehp.bs.cms.modules.dataCenter.dto.EmployDailyExcelDTO;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Service;


import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;


@Service
@DS(DsName.EHP)
public class FeedbackManagerServiceImpl implements FeedbackManagerService {
    @Resource
    private FeedbackManagerMapper feedbackManagerMapper;



    /**
     * 条件查询
     *
     * @param feedbackVO
     * @return
     */
    @Override
    public Page<FeedbackVO> findByCondition(FeedbackVO feedbackVO) {
        //处理分页数据
        PageParamsVO pageParamsVO = new PageParamsVO();
        pageParamsVO.setPageNo(feedbackVO.getPageNo());
        pageParamsVO.setPageSize(feedbackVO.getPageSize());
        //条件参数构建
        QueryWrapper<FeedbackVO> ew = buildRepresentInfoWrapper(feedbackVO);
        ew.orderByDesc("id");
        Page<FeedbackVO> byCondition = feedbackManagerMapper.findByCondition(pageParamsVO.getPage(), ew);
        List<FeedbackVO> records = byCondition.getRecords();
        VOHanding(records);

        return byCondition;
    }



    /**
     * 反馈导出
     *
     * @param feedbackVO
     * @param response
     */
    @Override
    public void export(FeedbackVO feedbackVO, HttpServletResponse response) throws IOException {
        //条件参数构建
        QueryWrapper<FeedbackVO> ew = buildRepresentInfoWrapper(feedbackVO);
        List<FeedbackVO> list = feedbackManagerMapper.findByCondition(ew);
        //枚举替换
        VOHanding(list);
        response.setContentType("application/vnd.ms-excel");
        response.setCharacterEncoding("utf-8");
        //可以防止中文乱码
        String fileName = URLEncoder.encode("意见反馈列表", "UTF-8");
        response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".xlsx");
        EasyExcel.write(response.getOutputStream(), FeedbackVO.class).sheet("意见反馈列表").doWrite(list);

    }

    /**
     * 反馈详情
     *
     * @param id
     * @return
     */
    @Override
    public FeedbackVO detail(Long id) {
        Feedback feedback = feedbackManagerMapper.selectById(id);
        FeedbackVO feedbackVO = new FeedbackVO();
        BeanUtils.copyProperties(feedback,feedbackVO);
        //特殊字段处理，DBA改字段
        feedbackVO.setLogs(feedback.getFeedbackLogs());
        feedbackVO.setSource(feedback.getFeedbackSource());
        feedbackVO.setCreatedAt(DateUtils.parseDateToString(feedback.getCreatedAt(),DateUtils.DATE_TIME_FORMAT));
        //功能建议枚举
        feedbackVO.setFeedbackTypeString(FeedbackEnum.getTitleEnumByCode(feedback.getFeedbackType()).getMsg());
        //来源枚举
        feedbackVO.setSourceString(SourceEnum.getTitleEnumByCode(feedback.getFeedbackSource()).getMsg());
        //切割图片
        if(StringUtils.isNotBlank(feedbackVO.getPicUrls())){
            String picUrls = feedbackVO.getPicUrls();
            List<String> strings = Arrays.asList(picUrls.split(","));
            feedbackVO.setPicUrl(strings);
        }
        return feedbackVO;
    }

    /**
     * 条件参数构建
     *
     * @param feedbackVO
     * @return
     */
    private QueryWrapper<FeedbackVO> buildRepresentInfoWrapper(FeedbackVO feedbackVO) {
        QueryWrapper<FeedbackVO> entityWrapper = new QueryWrapper<>();
        entityWrapper.like(StringUtils.isNotBlank(feedbackVO.getFeedbackDetail()), "feedback_detail", feedbackVO.getFeedbackDetail());
        entityWrapper.eq(null != feedbackVO.getFeedbackType(), "feedback_type", feedbackVO.getFeedbackType());
        entityWrapper.eq(null != feedbackVO.getSource(), "feedback_source", feedbackVO.getSource());
        entityWrapper.eq(null != feedbackVO.getFeedbackSubSource(),"feedback_sub_source", feedbackVO.getFeedbackSubSource());
        if (null != feedbackVO.getDateGte()) {
            entityWrapper.between("created_at", feedbackVO.getDateGte() + " 00:00:00", feedbackVO.getDateLte() + " 23:59:59");
        }

        return entityWrapper;
    }

    /**
     * 返回参数处理
     * @param records
     */
    private void VOHanding(List<FeedbackVO> records) {
        if (CollectionUtils.isNotEmpty(records)) {
            records.forEach(e -> {
                //功能建议枚举
                e.setFeedbackTypeString(FeedbackEnum.getTitleEnumByCode(e.getFeedbackType()).getMsg());
                String extString = "";
                if (e.getFeedbackSubSource() == 1 && StrUtil.isNotBlank(e.getProjectCode())) {
                    extString = "-项目看板-" + ActivityEnum.getByCode(e.getProjectCode()).getName();
                }
                //来源枚举
                e.setSourceString(SourceEnum.getTitleEnumByCode(e.getSource()).getMsg() + extString);
                //Date转string多两位，截掉
                e.setCreatedAt(e.getCreatedAt().substring(0,e.getCreatedAt().length()-2));
            });
        }
    }
}
