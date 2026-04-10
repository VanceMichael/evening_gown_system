package com.dress.rental.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dress.rental.entity.Dress;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 礼服 Mapper
 */
@Mapper
public interface DressMapper extends BaseMapper<Dress> {

    /**
     * 分页查询礼服（含分类名称）
     */
    IPage<Dress> selectDressPage(Page<Dress> page, @Param("categoryId") Long categoryId,
                                  @Param("keyword") String keyword, @Param("status") Integer status);

    /**
     * 查询礼服详情
     */
    Dress selectDressDetail(@Param("id") Long id);

    /**
     * 查询热门礼服
     */
    List<Dress> selectHotDress(@Param("limit") Integer limit);

    /**
     * 查询新品礼服
     */
    List<Dress> selectNewDress(@Param("limit") Integer limit);

    /**
     * 根据分类查询礼服
     */
    List<Dress> selectByCategoryId(@Param("categoryId") Long categoryId, @Param("limit") Integer limit);
}
