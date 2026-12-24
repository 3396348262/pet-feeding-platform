package com.lisenhang.petfeeding.mapper;

import com.lisenhang.petfeeding.entity.Station;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDate;
import java.util.List;

@Mapper
public interface StationMapper {

    List<Station> selectList(@Param("keyword") String keyword, @Param("unfedOnly") boolean unfedOnly);

    Station selectById(@Param("id") Long id);

    Station selectByName(@Param("name") String name);

    int insert(Station station);

    int update(Station station);

    int deleteById(@Param("id") Long id);

    /** 跨天时把三餐状态复位，并把 state_date 推到今天 */
    int resetStateBefore(@Param("today") LocalDate today);

    /** 更新某餐的投喂状态与最后投喂时间 */
    int updateFeedState(Station station);

    int countAll();
}
