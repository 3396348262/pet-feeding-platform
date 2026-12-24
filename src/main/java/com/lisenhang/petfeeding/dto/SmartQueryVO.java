package com.lisenhang.petfeeding.dto;

import java.util.List;

/**
 * 智能检索结果：把一句中文查询解析成结构化条件，再按条件查询。
 * 解析规则见 SmartQueryService，不依赖外部大模型，离线可用且结果可解释。
 */
public class SmartQueryVO {

    private final String query;
    private final String explanation;
    private final Boolean understood;
    private final List<StationVO> list;

    public SmartQueryVO(String query, String explanation, Boolean understood, List<StationVO> list) {
        this.query = query;
        this.explanation = explanation;
        this.understood = understood;
        this.list = list;
    }

    public String getQuery() {
        return query;
    }

    public String getExplanation() {
        return explanation;
    }

    public Boolean getUnderstood() {
        return understood;
    }

    public List<StationVO> getList() {
        return list;
    }
}
