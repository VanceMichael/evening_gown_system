package com.dress.rental.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dress.rental.entity.Review;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 评价 Mapper
 */
@Mapper
public interface ReviewMapper extends BaseMapper<Review> {

    /**
     * 分页查询评价
     */
    IPage<Review> selectReviewPage(Page<Review> page, @Param("dressId") Long dressId,
                                    @Param("status") Integer status);

    /**
     * 查询礼服评价
     */
    IPage<Review> selectDressReviews(Page<Review> page, @Param("dressId") Long dressId);
}
