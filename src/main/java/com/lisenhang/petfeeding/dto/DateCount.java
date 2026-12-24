package com.lisenhang.petfeeding.dto;

import java.time.LocalDate;

/** 按天统计的投喂次数，用于 7 天趋势图。 */
public class DateCount {

    private LocalDate feedDate;
    private Integer cnt;

    public LocalDate getFeedDate() {
        return feedDate;
    }

    public void setFeedDate(LocalDate feedDate) {
        this.feedDate = feedDate;
    }

    public Integer getCnt() {
        return cnt;
    }

    public void setCnt(Integer cnt) {
        this.cnt = cnt;
    }
}
