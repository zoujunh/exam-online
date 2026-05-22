package com.exam.service;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.exam.common.BusinessException;
import com.exam.dto.ImportResult;
import com.exam.dto.ImportUrlRequest;
import com.exam.dto.QuestionImportRequest;
import com.exam.dto.QuestionSaveRequest;
import com.exam.entity.Question;
import com.exam.mapper.QuestionMapper;
import com.exam.security.SecurityUtils;
import cn.hutool.http.HttpUtil;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class QuestionService {
    private final QuestionMapper questionMapper;

    public QuestionService(QuestionMapper questionMapper) {
        this.questionMapper = questionMapper;
    }

    public List<Question> list() {
        return questionMapper.selectList(new LambdaQueryWrapper<Question>().orderByDesc(Question::getCreatedAt));
    }

    public Long save(QuestionSaveRequest request) {
        Question question = request.getId() == null ? new Question() : questionMapper.selectById(request.getId());
        if (question == null) {
            throw new BusinessException("题目不存在");
        }
        question.setType(request.getType());
        question.setCategory(request.getCategory() == null ? null : String.valueOf(request.getCategory()));
        question.setContent(request.getContent());
        question.setOptionsJson(JSONUtil.toJsonStr(request.getOptions() == null ? List.of() : request.getOptions()));
        question.setAnswer(request.getAnswer());
        question.setScore(request.getScore());
        question.setAnalysis(request.getAnalysis());
        question.setCreatedBy(question.getCreatedBy() == null ? SecurityUtils.currentUser().getId() : question.getCreatedBy());
        if (question.getId() == null) {
            questionMapper.insert(question);
        } else {
            questionMapper.updateById(question);
        }
        return question.getId();
    }

    public void delete(Long id) {
        questionMapper.deleteById(id);
    }

    public void updateCategory(Long id, String category) {
        Question question = questionMapper.selectById(id);
        if (question == null) {
            throw new BusinessException("题目不存在");
        }
        question.setCategory(category == null || category.isBlank() ? null : category);
        questionMapper.updateById(question);
    }

    public ImportResult importQuestions(QuestionImportRequest request) {
        if (request.getQuestions() == null || request.getQuestions().isEmpty()) {
            throw new BusinessException("导入内容不能为空");
        }
        int success = 0;
        for (QuestionSaveRequest question : request.getQuestions()) {
            save(question);
            success++;
        }
        return new ImportResult(success);
    }

    public ImportResult importQuestionsFromUrl(ImportUrlRequest request) {
        if (request.getUrl() == null || request.getUrl().isBlank()) {
            throw new BusinessException("URL 不能为空");
        }
        String body = HttpUtil.get(request.getUrl(), 10000);
        return importQuestions(parseImport(body));
    }

    private QuestionImportRequest parseImport(String body) {
        if (body == null || body.isBlank()) {
            throw new BusinessException("远程导入内容为空");
        }
        String json = body.trim();
        if (json.startsWith("[")) {
            QuestionImportRequest request = new QuestionImportRequest();
            request.setQuestions(JSONUtil.parseArray(json).toList(QuestionSaveRequest.class));
            return request;
        }
        return JSONUtil.toBean(json, QuestionImportRequest.class);
    }
}
