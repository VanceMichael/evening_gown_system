package com.dress.rental.config;

import cn.hutool.crypto.digest.BCrypt;
import cn.hutool.crypto.digest.DigestUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.dress.rental.entity.Dress;
import com.dress.rental.entity.DressImage;
import com.dress.rental.entity.DressSize;
import com.dress.rental.entity.User;
import com.dress.rental.mapper.DressImageMapper;
import com.dress.rental.mapper.DressMapper;
import com.dress.rental.mapper.DressSizeMapper;
import com.dress.rental.mapper.UserMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import jakarta.annotation.Resource;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

/**
 * 数据初始化配置
 * 应用启动时检查并初始化默认账户密码和示例礼服数据
 */
@Slf4j
@Component
public class DataInitConfig implements CommandLineRunner {

    @Resource
    private UserMapper userMapper;

    @Resource
    private DressMapper dressMapper;

    @Resource
    private DressImageMapper dressImageMapper;

    @Resource
    private DressSizeMapper dressSizeMapper;

    @Override
    public void run(String... args) {
        initDefaultUsers();
        initDressData();
    }

    /**
     * 初始化默认用户密码
     * 密码存储格式：BCrypt(SHA256(原始密码))
     */
    private void initDefaultUsers() {
        updateUserPassword("admin", "admin123");
        updateUserPassword("user1", "admin123");
        log.info("默认用户密码初始化完成");
    }

    private void updateUserPassword(String username, String rawPassword) {
        User user = userMapper.selectOne(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, username));
        if (user != null) {
            String sha256Password = DigestUtil.sha256Hex(rawPassword);
            String bcryptPassword = BCrypt.hashpw(sha256Password);
            user.setPassword(bcryptPassword);
            userMapper.updateById(user);
            log.info("用户 {} 密码已更新", username);
        }
    }

    /**
     * 初始化礼服示例数据（仅在数据库为空时插入）
     */
    private void initDressData() {
        Long count = dressMapper.selectCount(null);
        if (count > 0) {
            log.info("礼服数据已存在，跳过初始化");
            return;
        }

        Dress dress = new Dress();
        dress.setCategoryId(1L);
        dress.setName("梦幻星光婚纱");
        dress.setDescription("奢华手工钉珠婚纱，A字版型，拖尾设计，浪漫星光刺绣点缀整件裙身，尽显新娘优雅气质");
        dress.setPrice(new BigDecimal("12999.00"));
        dress.setRentalPrice(new BigDecimal("899.00"));
        dress.setBrand("VERA WANG");
        dress.setColor("象牙白");
        dress.setMaterial("真丝欧根纱+蕾丝");
        dress.setMainImage("https://images.unsplash.com/photo-1710090411838-5f846e289b2e?w=800&h=1200&fit=crop");
        dress.setStock(5);
        dress.setSales(0);
        dress.setRating(new BigDecimal("4.9"));
        dress.setStatus(1);
        dressMapper.insert(dress);

        DressImage image = new DressImage();
        image.setDressId(dress.getId());
        image.setUrl(dress.getMainImage());
        image.setSortOrder(0);
        image.setIsMain(1);
        dressImageMapper.insert(image);

        List<String> sizes = Arrays.asList("S", "M", "L");
        List<Integer> stocks = Arrays.asList(1, 2, 2);
        for (int i = 0; i < sizes.size(); i++) {
            DressSize size = new DressSize();
            size.setDressId(dress.getId());
            size.setSize(sizes.get(i));
            size.setStock(stocks.get(i));
            dressSizeMapper.insert(size);
        }

        log.info("礼服示例数据初始化完成，共 1 条");
    }
}
