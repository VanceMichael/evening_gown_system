package com.dress.rental.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dress.rental.common.Constants;
import com.dress.rental.dto.ReviewDTO;
import com.dress.rental.entity.Dress;
import com.dress.rental.entity.Order;
import com.dress.rental.entity.Review;
import com.dress.rental.exception.BusinessException;
import com.dress.rental.mapper.DressMapper;
import com.dress.rental.mapper.OrderMapper;
import com.dress.rental.mapper.ReviewMapper;
import com.dress.rental.service.ReviewService;
import com.dress.rental.util.UserContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 评价服务实现
 */
@Slf4j
@Service
public class ReviewServiceImpl extends ServiceImpl<ReviewMapper, Review> implements ReviewService {

    @Resource
    private ReviewMapper reviewMapper;

    @Resource
    private OrderMapper orderMapper;

    @Resource
    private DressMapper dressMapper;

    @Override
    public IPage<Review> pageReviews(Integer pageNum, Integer pageSize, Long dressId, Integer status) {
        return reviewMapper.selectReviewPage(new Page<>(pageNum, pageSize), dressId, status);
    }

    @Override
    public IPage<Review> getDressReviews(Integer pageNum, Integer pageSize, Long dressId) {
        return reviewMapper.selectDressReviews(new Page<>(pageNum, pageSize), dressId);
    }

    @Override
    public void createReview(ReviewDTO dto) {
        Long userId = UserContext.getUserId();

        // 验证订单
        Order order = orderMapper.selectById(dto.getOrderId());
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        if (!order.getUserId().equals(userId)) {
            throw new BusinessException("无权评价此订单");
        }
        if (order.getStatus() != Constants.OrderStatus.COMPLETED &&
            order.getStatus() != Constants.OrderStatus.RECEIVED) {
            throw new BusinessException("订单未完成，无法评价");
        }

        // 检查是否已评价
        Long count = count(new LambdaQueryWrapper<Review>()
                .eq(Review::getOrderId, dto.getOrderId())
                .eq(Review::getDressId, dto.getDressId())
                .eq(Review::getUserId, userId));
        if (count > 0) {
            throw new BusinessException("已评价过此商品");
        }

        Review review = new Review();
        review.setUserId(userId);
        review.setDressId(dto.getDressId());
        review.setOrderId(dto.getOrderId());
        review.setRating(dto.getRating());
        review.setContent(dto.getContent());
        review.setImages(dto.getImages());
        review.setStatus(Constants.ReviewStatus.PENDING);

        save(review);

        // 更新礼服评分
        updateDressRating(dto.getDressId());

        log.info("创建评价成功: reviewId={}, userId={}", review.getId(), userId);
    }

    @Override
    public void auditReview(Long id, Integer status, String reply) {
        Review review = getById(id);
        if (review == null) {
            throw new BusinessException("评价不存在");
        }

        review.setStatus(status);
        if (reply != null && !reply.isEmpty()) {
            review.setAdminReply(reply);
            review.setReplyTime(LocalDateTime.now());
        }
        updateById(review);

        // 如果审核通过，更新礼服评分
        if (status == Constants.ReviewStatus.APPROVED) {
            updateDressRating(review.getDressId());
        }

        log.info("审核评价: reviewId={}, status={}", id, status);
    }

    @Override
    public void deleteReview(Long id) {
        Review review = getById(id);
        if (review == null) {
            throw new BusinessException("评价不存在");
        }

        Long userId = UserContext.getUserId();
        Integer role = UserContext.getRole();

        // 检查权限
        if (role < Constants.UserRole.ADMIN && !review.getUserId().equals(userId)) {
            throw new BusinessException("无权删除此评价");
        }

        removeById(id);
        updateDressRating(review.getDressId());

        log.info("删除评价: reviewId={}", id);
    }

    private void updateDressRating(Long dressId) {
        List<Review> reviews = list(new LambdaQueryWrapper<Review>()
                .eq(Review::getDressId, dressId)
                .eq(Review::getStatus, Constants.ReviewStatus.APPROVED));

        if (!reviews.isEmpty()) {
            double avgRating = reviews.stream()
                    .mapToInt(Review::getRating)
                    .average()
                    .orElse(5.0);

            Dress dress = dressMapper.selectById(dressId);
            if (dress != null) {
                dress.setRating(BigDecimal.valueOf(avgRating).setScale(1, RoundingMode.HALF_UP));
                dressMapper.updateById(dress);
            }
        }
    }
}
