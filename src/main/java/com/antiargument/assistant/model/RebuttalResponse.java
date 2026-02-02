package com.antiargument.assistant.model;

import lombok.Builder;
import lombok.Data;
import java.util.Map;

@Data
@Builder
public class RebuttalResponse {
    private String selfJustification; // 正方自证
    private String rebuttal;           // 反方拆解
    private String result;             // 完整文本 (兼容 V1)
    private Integer totalScore;        // 总分 (0-10)
    private Map<String, Integer> metrics; // 各维度评分
}