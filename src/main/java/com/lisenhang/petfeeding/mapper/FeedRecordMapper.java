package com.lisenhang.petfeeding.mapper;

import com.lisenhang.petfeeding.dto.DateCount;
import com.lisenhang.petfeeding.dto.FedDayStat;
import com.lisenhang.petfeeding.dto.FeedRecordVO;
import com.lisenhang.petfeeding.entity.FeedRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDate;
import java.util.List;

@Mapper
public interface FeedRecordMapper {

    int insert(FeedRecord record);

    /** 撤销打卡：删除某站台某天某餐的记录 */
    int deleteOne(@Param("stationId") Long stationId,
                  @Param("feedDate") LocalDate feedDate,
                  @Param("period") String period);

    /** 最近 N 条投喂动向 */
    List<FeedRecordVO> selectRecent(@Param("limit") int limit);

    /** 指定日期之后每天的投喂次数 */
    List<DateCount> countByDateSince(@Param("startDate") LocalDate startDate);

    /** 指定日期之后每个站台的投喂天数 */
    List<FedDayStat> fedDaysSince(@Param("startDate") LocalDate startDate);

    int deleteByStation(@Param("stationId") Long stationId);
}
