package com.dress.rental.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.dress.rental.dto.DressDTO;
import com.dress.rental.entity.Dress;

import java.util.List;

/**
 * 礼服服务接口
 */
public interface DressService extends IService<Dress> {

    /**
     * 分页查询礼服
     */
    IPage<Dress> pageDress(Integer pageNum, Integer pageSize, Long categoryId, String keyword, Integer status);

    /**
     * 获取礼服详情
     */
    Dress getDetail(Long id);

    /**
     * 创建礼服
     */
    void createDress(DressDTO dto);

    /**
     * 更新礼服
     */
    void updateDress(DressDTO dto);

    /**
     * 删除礼服
     */
    void deleteDress(Long id);

    /**
     * 更新礼服状态
     */
    void updateStatus(Long id, Integer status);

    /**
     * 获取热门礼服
     */
    List<Dress> getHotDress(Integer limit);

    /**
     * 获取新品礼服
     */
    List<Dress> getNewDress(Integer limit);

    /**
     * 智能推荐
     */
    List<Dress> getRecommend(Long userId, Integer limit);
}
