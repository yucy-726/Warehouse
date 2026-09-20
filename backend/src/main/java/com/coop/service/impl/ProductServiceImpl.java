package com.coop.service.impl;

import com.coop.common.BizException;
import com.coop.mapper.InventoryMapper;
import com.coop.mapper.ProductMapper;
import com.coop.mapper.WarehouseOrderMapper;
import com.coop.pojo.Product;
import com.coop.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductServiceImpl implements ProductService {

    @Autowired
    private ProductMapper productMapper;

    @Autowired
    private WarehouseOrderMapper warehouseOrderMapper;

    @Autowired
    private InventoryMapper inventoryMapper;

    @Override
    public Product findById(Integer id) {
        Product product = productMapper.findById(id);
        if (product == null) throw new BizException("产品不存在");
        return product;
    }

    @Override
    public List<Product> findAll() {
        return productMapper.findAll();
    }

    @Override
    public void insert(Product product) {
        productMapper.insert(product);
    }

    @Override
    public void update(Product product) {
        if (product.getId() == null) throw new BizException("产品ID不能为空");
        findById(product.getId());
        productMapper.update(product);
    }

    @Override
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
    }
}
