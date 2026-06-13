package com.drstrong.health.order.model.old;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.text.SimpleDateFormat;
import java.util.List;

/**
 * <p>
 * </p>
 *
 * @author xialiang
 * @since Created in 15:49 2021/12/23
 */
@Data
public class OldResponseVO<T> {

    private static final Logger LOGGER = LoggerFactory.getLogger(OldResponseVO.class);

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper().setDateFormat(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss"));

    /**
     * 状态码
     * 0：表示正常
     * 其余数值表示出现错误，该值对应ExceptionCode中定义的异常码
     */
    @ApiModelProperty("状态码，0表示正常")
    private int code;

    /**
     * 信息内容
     */
    @ApiModelProperty("错误信息")
    private String msg;

    /**
     * 数据信息
     */
    @ApiModelProperty("数据信息")
    private List<T> data;

}