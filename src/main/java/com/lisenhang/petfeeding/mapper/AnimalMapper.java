package com.lisenhang.petfeeding.mapper;

import com.lisenhang.petfeeding.entity.Animal;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface AnimalMapper {

    /** 分页查询，keyword 同时匹配昵称与种类 */
    List<Animal> selectList(@Param("keyword") String keyword,
                            @Param("stationId") Long stationId,
                            @Param("adoptable") boolean adoptable,
                            @Param("offset") int offset,
                            @Param("size") int size);

    long countList(@Param("keyword") String keyword,
                   @Param("stationId") Long stationId,
                   @Param("adoptable") boolean adoptable);

    /** 不分页，供领养公告选择动物、看板统计用 */
    List<Animal> selectAll(@Param("stationId") Long stationId);

    Animal selectById(@Param("id") Long id);

    int insert(Animal animal);

    int update(Animal animal);

    int deleteById(@Param("id") Long id);

    long countAll();

    long countAdoptable();

    long countByStation(@Param("stationId") Long stationId);
}
