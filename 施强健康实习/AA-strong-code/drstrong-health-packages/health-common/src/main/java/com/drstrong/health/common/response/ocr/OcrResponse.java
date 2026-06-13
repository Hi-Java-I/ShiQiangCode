package com.drstrong.health.common.response.ocr;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

/**
 * 夸克ocr返回结果
 */
@Data
public class OcrResponse {

    private String status;
    private String apiInvokeId;
    private OcrData data;
    private String subErrCode;
    private String subErrMessage;
    private String errCode;
    private String errMessage;
    private String startTime;
    private String endTime;

    @Data
    public static class OcrData {
        @JsonProperty("OcrInfo")
        private List<OcrInfo> ocrInfo;

    }

    @Data
    public static class OcrInfo {
        @JsonProperty("Text")
        private String text;
        @JsonProperty("Detail")
        private List<Detail> detail;

    }

    @Data
    public static class Detail {
        @JsonProperty("Type")
        private String type;
        @JsonProperty("Value")
        private String value;
        @JsonProperty("Confidence")
        private Float confidence;
        @JsonProperty("InGraph")
        private Boolean inGraph;
        @JsonProperty("ColumnIndex")
        private Integer columnIndex;
        @JsonProperty("RowIndex")
        private Integer rowIndex;
        @JsonProperty("ColumnSpan")
        private Integer columnSpan;
        @JsonProperty("RowSpan")
        private Integer rowSpan;
    }
}
