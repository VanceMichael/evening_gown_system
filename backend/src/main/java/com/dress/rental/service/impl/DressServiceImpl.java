package com.dress.rental.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dress.rental.common.Constants;
import com.dress.rental.dto.DressDTO;
import com.dress.rental.entity.*;
import com.dress.rental.exception.BusinessException;
import com.dress.rental.mapper.*;
import com.dress.rental.service.DressService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.Resource;
import org.springframework.data.redis.core.Cursor;
import org.springframework.data.redis.core.ScanOptions;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 礼服服务实现
 */
@Slf4j
@Service
public class DressServiceImpl extends ServiceImpl<DressMapper, Dress> implements DressService {

    @Resource
    private DressMapper dressMapper;

    @Resource
    private DressImageMapper dressImageMapper;

    @Resource
    private DressSizeMapper dressSizeMapper;

    @Resource
    private FavoriteMapper favoriteMapper;

    @Resource
    private OrderItemMapper orderItemMapper;

    @Resource
    private OrderMapper orderMapper;

    @Resource
    private RedisTemplate<String, Object> redisTemplate;

    @Override
    public IPage<Dress> pageDress(Integer pageNum, Integer pageSize, Long categoryId, String keyword, Integer status) {
        return dressMapper.selectDressPage(new Page<>(pageNum, pageSize), categoryId, keyword, status);
    }

    @Override
    public Dress getDetail(Long id) {
        Dress dress = dressMapper.selectDressDetail(id);
        if (dress == null) {
            throw new BusinessException("礼服不存在");
        }

        // 查询图片
        List<DressImage> images = dressImageMapper.selectList(new LambdaQueryWrapper<DressImage>()
                .eq(DressImage::getDressId, id)
                .orderByAsc(DressImage::getSortOrder));
        dress.setImages(images);

        // 查询尺码
        List<DressSize> sizes = dressSizeMapper.selectList(new LambdaQueryWrapper<DressSize>()
                .eq(DressSize::getDressId, id));
        dress.setSizes(sizes);

        // 记录浏览量（用于推荐），Redis 不可用时不影响主功能
        try {
            String key = Constants.RedisKey.DRESS_VIEW + id;
            redisTemplate.opsForValue().increment(key);
            redisTemplate.expire(key, 7, TimeUnit.DAYS);
        } catch (Exception e) {
            log.warn("Redis 不可用，跳过浏览量记录: {}", e.getMessage());
        }

        return dress;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void createDress(DressDTO dto) {
        // 校验租赁价格不能超过购买价格
        validatePrice(dto);
        
        Dress dress = new Dress();
        copyProperties(dto, dress);
        dress.setSales(0);
        dress.setRating(new java.math.BigDecimal("5.0"));
        save(dress);

        // 保存图片
        saveImages(dress.getId(), dto.getImages());

        // 保存尺码
        saveSizes(dress.getId(), dto.getSizes());

        log.info("创建礼服成功: {}", dress.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateDress(DressDTO dto) {
        if (dto.getId() == null) {
            throw new BusinessException("礼服ID不能为空");
        }

        Dress dress = getById(dto.getId());
        if (dress == null) {
            throw new BusinessException("礼服不存在");
        }

        // 校验租赁价格不能超过购买价格
        validatePrice(dto);

        copyProperties(dto, dress);
        updateById(dress);

        // 删除旧图片
        dressImageMapper.delete(new LambdaQueryWrapper<DressImage>()
                .eq(DressImage::getDressId, dto.getId()));
        // 保存新图片
        saveImages(dto.getId(), dto.getImages());

        // 删除旧尺码
        dressSizeMapper.delete(new LambdaQueryWrapper<DressSize>()
                .eq(DressSize::getDressId, dto.getId()));
        // 保存新尺码
        saveSizes(dto.getId(), dto.getSizes());

        log.info("更新礼服成功: {}", dto.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteDress(Long id) {
        Dress dress = getById(id);
        if (dress == null) {
            throw new BusinessException("礼服不存在");
        }

        removeById(id);

        // 删除图片
        dressImageMapper.delete(new LambdaQueryWrapper<DressImage>()
                .eq(DressImage::getDressId, id));

        // 删除尺码
        dressSizeMapper.delete(new LambdaQueryWrapper<DressSize>()
                .eq(DressSize::getDressId, id));

        log.info("删除礼服成功: {}", id);
    }

    @Override
    public void updateStatus(Long id, Integer status) {
        Dress dress = getById(id);
        if (dress == null) {
            throw new BusinessException("礼服不存在");
        }
        dress.setStatus(status);
        updateById(dress);
        log.info("更新礼服状态: dressId={}, status={}", id, status);
    }

    @Override
    public List<Dress> getHotDress(Integer limit) {
        return dressMapper.selectHotDress(limit != null ? limit : 10);
    }

    @Override
    public List<Dress> getNewDress(Integer limit) {
        return dressMapper.selectNewDress(limit != null ? limit : 10);
    }

    @Override
    public List<Dress> getRecommend(Long userId, Integer limit) {
        int finalLimit = limit != null ? limit : 10;

        if (userId == null) {
            // 未登录用户，返回热门礼服
            return getHotDress(finalLimit);
        }

        // 基于多维度用户行为的智能推荐算法
        Set<Long> categoryIds = new LinkedHashSet<>();
        Set<Long> excludeDressIds = new HashSet<>();

        // 维度1：用户收藏偏好（权重最高）
        List<Favorite> favorites = favoriteMapper.selectList(new LambdaQueryWrapper<Favorite>()
                .eq(Favorite::getUserId, userId)
                .orderByDesc(Favorite::getCreateTime)
                .last("LIMIT 20"));
        if (!favorites.isEmpty()) {
            List<Long> favDressIds = favorites.stream()
                    .map(Favorite::getDressId)
                    .collect(Collectors.toList());
            excludeDressIds.addAll(favDressIds);
            List<Dress> favDresses = listByIds(favDressIds);
            favDresses.stream()
                    .map(Dress::getCategoryId)
                    .filter(Objects::nonNull)
                    .forEach(categoryIds::add);
        }

        // 维度2：用户购买历史
        List<Long> userOrderIds = orderMapper.selectList(
                new LambdaQueryWrapper<Order>()
                        .select(Order::getId)
                        .eq(Order::getUserId, userId)
                        .in(Order::getStatus, Arrays.asList(1, 2, 3, 4))
        ).stream().map(Order::getId).collect(Collectors.toList());
        List<OrderItem> purchasedItems = userOrderIds.isEmpty() ? Collections.emptyList() :
                orderItemMapper.selectList(
                        new LambdaQueryWrapper<OrderItem>()
                                .in(OrderItem::getOrderId, userOrderIds)
                                .last("LIMIT 20"));
        if (!purchasedItems.isEmpty()) {
            List<Long> purchasedDressIds = purchasedItems.stream()
                    .map(OrderItem::getDressId)
                    .collect(Collectors.toList());
            excludeDressIds.addAll(purchasedDressIds);
            List<Dress> purchasedDresses = listByIds(purchasedDressIds);
            purchasedDresses.stream()
                    .map(Dress::getCategoryId)
                    .filter(Objects::nonNull)
                    .forEach(categoryIds::add);
        }

        // 维度3：浏览历史（Redis 中记录的浏览量，使用 SCAN 替代 KEYS 避免阻塞）
        try {
            Map<Long, Long> viewCounts = new HashMap<>();
            ScanOptions scanOptions = ScanOptions.scanOptions()
                    .match(Constants.RedisKey.DRESS_VIEW + "*")
                    .count(100)
                    .build();
            try (Cursor<String> cursor = redisTemplate.scan(scanOptions)) {
                while (cursor.hasNext()) {
                    String key = cursor.next();
                    Object val = redisTemplate.opsForValue().get(key);
                    if (val != null) {
                        Long dressId = Long.parseLong(key.replace(Constants.RedisKey.DRESS_VIEW, ""));
                        viewCounts.put(dressId, Long.parseLong(val.toString()));
                    }
                }
            }
            if (!viewCounts.isEmpty()) {
                List<Long> topViewedIds = viewCounts.entrySet().stream()
                        .sorted(Map.Entry.<Long, Long>comparingByValue().reversed())
                        .limit(10)
                        .map(Map.Entry::getKey)
                        .collect(Collectors.toList());
                if (!topViewedIds.isEmpty()) {
                    List<Dress> viewedDresses = listByIds(topViewedIds);
                    viewedDresses.stream()
                            .map(Dress::getCategoryId)
                            .filter(Objects::nonNull)
                            .forEach(categoryIds::add);
                }
            }
        } catch (Exception e) {
            log.warn("Redis 不可用，跳过浏览历史推荐: {}", e.getMessage());
        }

        // 根据收集到的分类偏好进行推荐
        if (!categoryIds.isEmpty()) {
            List<Dress> recommended = new ArrayList<>();
            for (Long categoryId : categoryIds) {
                List<Dress> dresses = dressMapper.selectByCategoryId(categoryId, finalLimit);
                for (Dress d : dresses) {
                    // 排除已购买/已收藏的礼服，推荐新内容
                    if (!excludeDressIds.contains(d.getId())) {
                        recommended.add(d);
                    }
                }
                if (recommended.size() >= finalLimit) {
                    break;
                }
            }
            if (!recommended.isEmpty()) {
                return recommended.stream()
                        .distinct()
                        .limit(finalLimit)
                        .collect(Collectors.toList());
            }
        }

        // 兜底策略：没有足够数据时返回热门礼服
        return getHotDress(finalLimit);
    }

    private void copyProperties(DressDTO dto, Dress dress) {
        dress.setCategoryId(dto.getCategoryId());
        dress.setName(dto.getName());
        dress.setDescription(dto.getDescription());
        dress.setPrice(dto.getPrice());
        dress.setRentalPrice(dto.getRentalPrice());
        dress.setBrand(dto.getBrand());
        dress.setColor(dto.getColor());
        dress.setMaterial(dto.getMaterial());
        dress.setMainImage(dto.getMainImage());
        dress.setStock(dto.getStock() != null ? dto.getStock() : 0);
        dress.setStatus(dto.getStatus() != null ? dto.getStatus() : Constants.Status.ENABLED);
    }

    private void saveImages(Long dressId, List<String> images) {
        if (images != null && !images.isEmpty()) {
            for (int i = 0; i < images.size(); i++) {
                DressImage image = new DressImage();
                image.setDressId(dressId);
                image.setUrl(images.get(i));
                image.setSortOrder(i);
                image.setIsMain(i == 0 ? 1 : 0);
                dressImageMapper.insert(image);
            }
        }
    }

    private void saveSizes(Long dressId, List<DressDTO.SizeDTO> sizes) {
        if (sizes != null && !sizes.isEmpty()) {
            for (DressDTO.SizeDTO sizeDTO : sizes) {
                DressSize size = new DressSize();
                size.setDressId(dressId);
                size.setSize(sizeDTO.getSize());
                size.setStock(sizeDTO.getStock() != null ? sizeDTO.getStock() : 0);
                dressSizeMapper.insert(size);
            }
        }
    }

    /**
     * 校验价格
     */
    private void validatePrice(DressDTO dto) {
        if (dto.getRentalPrice() != null && dto.getPrice() != null) {
            if (dto.getRentalPrice().compareTo(dto.getPrice()) > 0) {
                throw new BusinessException("租赁价格不能超过购买价格");
            }
        }
    }
}
