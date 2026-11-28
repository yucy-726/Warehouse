package com.coop.service.impl;

import com.coop.common.BizException;
import com.coop.mapper.InventoryMapper;
import com.coop.mapper.ProductMapper;
import com.coop.mapper.WarehouseOrderMapper;
import com.coop.pojo.Product;
import com.coop.service.CacheService;
import com.coop.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 产品服务：热点查询走 Redis 缓存（Cache Aside 模式）
 * - 命中直接返回；未命中回源数据库并回填缓存
 * - 空值缓存防穿透：不存在的产品也缓存短时间空标记
 * - 更新/删除先改 DB 再删缓存，保证一致性
 */
@Service
public class ProductServiceImpl implements ProductService {

    /** 产品详情缓存 key 前缀 */
    private static final String CACHE_KEY_PREFIX = "coop:product:";
    /** 空值标记：防止缓存穿透 */
    private static final String EMPTY_MARKER = "";
    /** 产品详情缓存 30 分钟 */
    private static final long CACHE_TTL = 1800L;
    /** 空值缓存 5 分钟 */
    private static final long EMPTY_TTL = 300L;

    @Autowired
    private ProductMapper productMapper;

    @Autowired
    private WarehouseOrderMapper warehouseOrderMapper;

    @Autowired
    private InventoryMapper inventoryMapper;

    @Autowired
    private CacheService cacheService;

    @Override
    public Product findById(Integer id) {
        String key = CACHE_KEY_PREFIX + id;
        Object cached = cacheService.get(key);
        if (cached instanceof Product) {
            return (Product) cached;
        }
        if (EMPTY_MARKER.equals(cached)) {
            // 空值缓存命中：防穿透，不再查库
            throw new BizException("产品不存在");
        }
        Product product = productMapper.findById(id);
        if (product == null) {
            cacheService.set(key, EMPTY_MARKER, EMPTY_TTL);
            throw new BizException("产品不存在");
        }
        cacheService.set(key, product, CACHE_TTL);
        return product;
    }

    @Override
    public List<Product> findAll() {
        return productMapper.findAll();
    }

    @Override
    @Transactional
    public void insert(Product product) {
        productMapper.insert(product);
    }

    @Override
    @Transactional
    public void update(Product product) {
        if (product.getId() == null) throw new BizException("产品ID不能为空");
        findById(product.getId());
        productMapper.update(product);
        // 先更新数据库，再删除缓存（Cache Aside）
        cacheService.delete(CACHE_KEY_PREFIX + product.getId());
    }

    @Override
    @Transactional
    public void delete(Integer id) {
        if (id == null) throw new BizException("产品ID不能为空");
        findById(id);
        if (warehouseOrderMapper.countByProduct(id) > 0) {
            throw new BizException("该产品已存在出入库单据，无法删除");
        }
        if (inventoryMapper.countByProduct(id) > 0) {
            throw new BizException("该产品仍有库存记录，无法删除");
        }
        productMapper.delete(id);
        cacheService.delete(CACHE_KEY_PREFIX + id);
    }
}
