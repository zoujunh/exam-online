package com.exam.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.exam.common.BusinessException;
import com.exam.entity.Question;
import com.exam.entity.QuestionCategory;
import com.exam.mapper.QuestionCategoryMapper;
import com.exam.mapper.QuestionMapper;
import com.exam.security.SecurityUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class QuestionCategoryService {
    private final QuestionCategoryMapper categoryMapper;
    private final QuestionMapper questionMapper;

    public QuestionCategoryService(QuestionCategoryMapper categoryMapper, QuestionMapper questionMapper) {
        this.categoryMapper = categoryMapper;
        this.questionMapper = questionMapper;
    }

    public List<QuestionCategory> list() {
        return categoryMapper.selectList(new LambdaQueryWrapper<QuestionCategory>()
                .orderByAsc(QuestionCategory::getSortNo)
                .orderByDesc(QuestionCategory::getCreatedAt));
    }

    @Transactional
    public Long save(QuestionCategory category) {
        if (category.getId() == null) {
            Long count = categoryMapper.selectCount(null);
            category.setSortNo(count.intValue());
        }
        if (category.getId() == null) {
            categoryMapper.insert(category);
        } else {
            categoryMapper.updateById(category);
        }
        return category.getId();
    }

    @Transactional
    public void delete(Long id) {
        long count = questionMapper.selectCount(new LambdaQueryWrapper<Question>()
                .eq(Question::getCategory, String.valueOf(id)));
        if (count > 0) {
            throw new BusinessException("该分类下还有 " + count + " 道题目，请先删除或移动题目");
        }
        categoryMapper.deleteById(id);
    }
}