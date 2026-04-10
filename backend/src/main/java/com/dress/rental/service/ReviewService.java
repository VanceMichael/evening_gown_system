package com.dress.rental.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.dress.rental.dto.ReviewDTO;
import com.dress.rental.entity.Review;

/**
 * 评价服务接口
 */
public interface ReviewService extends IService<Review> {

    /**
     * 分页查询评价
     */
    IPage<Review> pageReviews(Integer pageNum, Integer pageSize, Long dressId, Integer status);

    /**
     * 获取礼服评价
     */
    IPage<Review> getDressReviews(Integer pageNum, Integer pageSize, Long dressId);

    /**
     * 创建评价
     */
    void createReview(ReviewDTO dto);

    /**
     * 审核评价
     */
    void auditReview(Long id, Integer status, String reply);

    /**
     * 删除评价
     */
    void deleteReview(Long id);
}
