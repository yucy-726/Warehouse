package com.coop.mapper;

import java.util.List;
import java.util.Map;

public interface QualityInspectionMapper {
    List<Map<String, Object>> findAll();
    Map<String, Object> findById(Integer id);
    void insert(Map<String, Object> record);
    void update(Map<String, Object> record);
    void delete(Integer id);
}
