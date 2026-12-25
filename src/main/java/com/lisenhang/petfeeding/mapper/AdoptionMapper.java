package com.lisenhang.petfeeding.mapper;

import com.lisenhang.petfeeding.entity.Adoption;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface AdoptionMapper {

    List<Adoption> selectList(@Param("keyword") String keyword,
                              @Param("status") String status,
                              @Param("offset") int offset,
                              @Param("size") int size);

    long countList(@Param("keyword") String keyword, @Param("status") String status);

    Adoption selectById(@Param("id") Long id);

    int insert(Adoption adoption);

    int update(Adoption adoption);

    /** 只改状态：待领养 / 已领养 / 已下架 */
    int updateStatus(@Param("id") Long id, @Param("status") String status);

    int deleteById(@Param("id") Long id);

    /** 某只动物已发布过几条公告，用于删除动物档案前判断 */
    long countByAnimal(@Param("animalId") Long animalId);

    long countByStatus(@Param("status") String status);
}
