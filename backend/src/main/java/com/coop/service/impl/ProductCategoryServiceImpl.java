package com.coop.service.impl;

import com.coop.common.BizException;
import com.coop.mapper.ProductCategoryMapper;
import com.coop.pojo.ProductCategory;
import com.coop.service.ProductCategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProductCategoryServiceImpl implements ProductCategoryService {

    @Autowired
    private ProductCategoryMapper categoryMapper;

    @Override
    public ProductCategory findById(Integer id) {
        ProductCategory category = categoryMapper.findById(id);
        if (category == null) throw new BizException("分类不存在");
        return category;
    }

    @Override
    public List<ProductCategory> findAll() {
        return categoryMapper.findAll();
    }

    @Override
    @Transactional
    public void insert(ProductCategory category) {
        categoryMapper.insert(category);
    }

    @Override
    @Transactional
    public void update(ProductCategory category) {
        if (category.getId() == null) throw new BizException("分类ID不能为空");
        findById(category.getId());
        categoryMapper.update(category);
    }

    @Override
    @Transactional
    public void delete(Integer id) {
        findById(id);
        if (categoryMapper.countByCategory(id) > 0) {
            throw new BizException("该分类下有产品，无法删除");
        }
        categoryMapper.delete(id);
    }
}
