package com.exam.service;

import cn.hutool.http.HttpUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.exam.common.BusinessException;
import com.exam.dto.AdminRecordView;
import com.exam.dto.AutoGenerateConfig;
import com.exam.dto.ExamImportItem;
import com.exam.dto.ExamImportRequest;
import com.exam.dto.ExamPaperView;
import com.exam.dto.ExamSaveRequest;
import com.exam.dto.GradeQuestionRequest;
import com.exam.dto.GradeRecordRequest;
import com.exam.dto.ImportResult;
import com.exam.dto.ImportUrlRequest;
import com.exam.dto.MakeupExamResponse;
import com.exam.dto.QuestionReviewResult;
import com.exam.dto.QuestionReviewView;
import com.exam.dto.QuestionView;
import com.exam.dto.RecordDetailView;
import com.exam.dto.SubmitExamRequest;
import com.exam.dto.SubmitExamResponse;
import com.exam.entity.Exam;
import com.exam.entity.ExamQuestion;
import com.exam.entity.ExamRecord;
import com.exam.entity.Question;
import com.exam.entity.User;
import com.exam.mapper.ExamMapper;
import com.exam.mapper.ExamQuestionMapper;
import com.exam.mapper.ExamRecordMapper;
import com.exam.mapper.QuestionMapper;
import com.exam.mapper.UserMapper;
import com.exam.security.CurrentUser;
import com.exam.security.SecurityUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class ExamService {
    private static final String STATUS_DOING = "DOING";
    private static final String STATUS_SUBMITTED = "SUBMITTED";
    private static final String STATUS_PENDING_REVIEW = "PENDING_REVIEW";
    private static final String TYPE_SUBJECTIVE = "SUBJECTIVE";

    private final ExamMapper examMapper;
    private final QuestionMapper questionMapper;
    private final ExamQuestionMapper examQuestionMapper;
    private final ExamRecordMapper examRecordMapper;
    private final QuestionService questionService;
    private final UserMapper userMapper;
    private final MessageService messageService;

    public ExamService(ExamMapper examMapper, QuestionMapper questionMapper,
                       ExamQuestionMapper examQuestionMapper, ExamRecordMapper examRecordMapper,
                       QuestionService questionService, UserMapper userMapper, MessageService messageService) {
        this.examMapper = examMapper;
        this.questionMapper = questionMapper;
        this.examQuestionMapper = examQuestionMapper;
        this.examRecordMapper = examRecordMapper;
        this.questionService = questionService;
        this.userMapper = userMapper;
        this.messageService = messageService;
    }

    public List<Exam> listAvailable(Long userId, LocalDateTime registeredAfter) {
        LambdaQueryWrapper<Exam> wrapper = new LambdaQueryWrapper<Exam>()
                .eq(Exam::getStatus, 1)
                .orderByDesc(Exam::getCreatedAt);
        if (registeredAfter != null) {
            wrapper.ge(Exam::getCreatedAt, registeredAfter);
        }
        List<Exam> allExams = examMapper.selectList(wrapper);

        List<Long> failedOrigIds = examRecordMapper.selectList(new LambdaQueryWrapper<ExamRecord>()
                .eq(ExamRecord::getUserId, userId)
                .eq(ExamRecord::getFailFlag, 1)
                .eq(ExamRecord::getStatus, STATUS_SUBMITTED)
                .select(ExamRecord::getExamId))
                .stream().map(ExamRecord::getExamId).distinct().collect(Collectors.toList());

        return allExams.stream().filter(exam ->
                exam.getMakeupOfExamId() == null || failedOrigIds.contains(exam.getMakeupOfExamId())
        ).collect(Collectors.toList());
    }

    @Transactional
    public ExamPaperView start(Long examId) {
        CurrentUser user = SecurityUtils.currentUser();
        Exam exam = examMapper.selectById(examId);
        validateAvailable(exam);

        ExamRecord record = examRecordMapper.selectOne(new LambdaQueryWrapper<ExamRecord>()
                .eq(ExamRecord::getExamId, examId)
                .eq(ExamRecord::getUserId, user.getId())
                .eq(ExamRecord::getStatus, STATUS_DOING)
                .last("limit 1"));
        if (record == null) {
            Long existingCount = examRecordMapper.selectCount(new LambdaQueryWrapper<ExamRecord>()
                    .eq(ExamRecord::getExamId, examId)
                    .eq(ExamRecord::getUserId, user.getId())
                    .in(ExamRecord::getStatus, STATUS_SUBMITTED, STATUS_PENDING_REVIEW));
            if (existingCount > 0) {
                throw new BusinessException("你已经参加过这场考试，无需重复参加");
            }
            record = new ExamRecord();
            record.setExamId(examId);
            record.setUserId(user.getId());
            record.setStartTime(LocalDateTime.now());
            record.setStatus(STATUS_DOING);
            record.setScore(0);
            record.setFailFlag(0);
            examRecordMapper.insert(record);
        }

        ExamPaperView view = new ExamPaperView();
        view.setExam(exam);
        view.setRecordId(record.getId());
        view.setDeadline(record.getStartTime().plusMinutes(exam.getDurationMinutes()));
        view.setQuestions(loadQuestionViews(examId));
        return view;
    }

    @Transactional
    public SubmitExamResponse submit(Long examId, SubmitExamRequest request) {
        CurrentUser user = SecurityUtils.currentUser();
        Exam exam = examMapper.selectById(examId);
        validateAvailable(exam);
        ExamRecord record = examRecordMapper.selectById(request.getRecordId());
        if (record == null || !Objects.equals(record.getExamId(), examId) || !Objects.equals(record.getUserId(), user.getId())) {
            throw new BusinessException("考试记录不存在");
        }
        if (STATUS_SUBMITTED.equals(record.getStatus()) || STATUS_PENDING_REVIEW.equals(record.getStatus())) {
            throw new BusinessException("该试卷已经提交");
        }

        List<Question> questions = loadQuestions(examId);
        Map<String, String> answers = toAnswerMap(request.getAnswers());
        Map<String, QuestionReviewResult> reviewMap = new LinkedHashMap<>();
        int score = 0;
        boolean hasSubjective = false;

        for (Question question : questions) {
            String key = String.valueOf(question.getId());
            String userAnswer = answers.get(key);
            QuestionReviewResult result = new QuestionReviewResult();
            result.setComment("");

            if (isSubjective(question)) {
                hasSubjective = true;
                result.setEarnedScore(0);
                result.setCorrect(null);
                result.setReviewed(false);
            } else {
                boolean correct = userAnswer != null && userAnswer.trim().equalsIgnoreCase(nullToEmpty(question.getAnswer()).trim());
                int earned = correct ? nullToZero(question.getScore()) : 0;
                result.setEarnedScore(earned);
                result.setCorrect(correct);
                result.setReviewed(true);
                score += earned;
            }
            reviewMap.put(key, result);
        }

        record.setScore(score);
        record.setAnswersJson(JSONUtil.toJsonStr(answers));
        record.setReviewJson(JSONUtil.toJsonStr(reviewMap));
        record.setSubmitTime(LocalDateTime.now());
        record.setStatus(hasSubjective ? STATUS_PENDING_REVIEW : STATUS_SUBMITTED);
        record.setFailFlag(hasSubjective ? 0 : calculateFailFlag(exam, score));
        examRecordMapper.updateById(record);
        return new SubmitExamResponse(record.getId(), score, exam.getTotalScore());
    }

    public List<ExamRecord> myRecords() {
        CurrentUser user = SecurityUtils.currentUser();
        return examRecordMapper.selectList(new LambdaQueryWrapper<ExamRecord>()
                .eq(ExamRecord::getUserId, user.getId())
                .orderByDesc(ExamRecord::getStartTime));
    }

    public RecordDetailView myRecordDetail(Long recordId) {
        CurrentUser user = SecurityUtils.currentUser();
        ExamRecord record = examRecordMapper.selectById(recordId);
        if (record == null || !Objects.equals(record.getUserId(), user.getId())) {
            throw new BusinessException("考试记录不存在");
        }
        return buildRecordDetail(record, false);
    }

    public List<Exam> adminList() {
        return examMapper.selectList(new LambdaQueryWrapper<Exam>().orderByDesc(Exam::getCreatedAt));
    }

    public List<AdminRecordView> adminRecords(String status) {
        LambdaQueryWrapper<ExamRecord> wrapper = new LambdaQueryWrapper<ExamRecord>().orderByDesc(ExamRecord::getSubmitTime);
        if (status != null && !status.isBlank()) {
            wrapper.eq(ExamRecord::getStatus, status);
        }
        List<AdminRecordView> views = new ArrayList<>();
        for (ExamRecord record : examRecordMapper.selectList(wrapper)) {
            views.add(toAdminRecordView(record));
        }
        return views;
    }

    public String exportRecordsCsv(String status) {
        List<AdminRecordView> records = adminRecords(status);
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        StringBuilder sb = new StringBuilder();
        sb.append("考试名称,学生姓名,账号,得分,总分,及格线,结果,状态,提交时间\n");
        for (AdminRecordView r : records) {
            sb.append(escapeCsv(r.getExamTitle())).append(',')
              .append(escapeCsv(r.getStudentName())).append(',')
              .append(escapeCsv(r.getUsername())).append(',')
              .append(r.getScore()).append(',')
              .append(r.getTotalScore()).append(',')
              .append(r.getPassScore()).append(',')
              .append(r.getFailFlag() == 1 ? "不及格" : "及格").append(',')
              .append(formatStatus(r.getStatus())).append(',')
              .append(r.getSubmitTime() != null ? r.getSubmitTime().format(dtf) : "").append('\n');
        }
        return sb.toString();
    }

    private String escapeCsv(String value) {
        if (value == null) return "";
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }

    private String formatStatus(String status) {
        if ("PENDING_REVIEW".equals(status)) return "待阅卷";
        if ("SUBMITTED".equals(status)) return "已完成";
        return status;
    }

    public RecordDetailView adminRecordDetail(Long recordId) {
        ExamRecord record = examRecordMapper.selectById(recordId);
        if (record == null) {
            throw new BusinessException("考试记录不存在");
        }
        return buildRecordDetail(record, true);
    }

    @Transactional
    public void gradeRecord(GradeRecordRequest request) {
        ExamRecord record = examRecordMapper.selectById(request.getRecordId());
        if (record == null) {
            throw new BusinessException("考试记录不存在");
        }
        Exam exam = examMapper.selectById(record.getExamId());
        Map<String, QuestionReviewResult> reviewMap = parseReviewMap(record.getReviewJson());
        Map<String, GradeQuestionRequest> gradeMap = new HashMap<>();
        if (request.getGrades() != null) {
            for (GradeQuestionRequest grade : request.getGrades()) {
                gradeMap.put(String.valueOf(grade.getQuestionId()), grade);
            }
        }

        int total = 0;
        for (Question question : loadQuestions(record.getExamId())) {
            String key = String.valueOf(question.getId());
            QuestionReviewResult result = reviewMap.computeIfAbsent(key, ignored -> new QuestionReviewResult());
            if (isSubjective(question)) {
                GradeQuestionRequest grade = gradeMap.get(key);
                if (grade == null) {
                    throw new BusinessException("请完成所有主观题评分");
                }
                int earned = Math.max(0, Math.min(nullToZero(question.getScore()), nullToZero(grade.getScore())));
                result.setEarnedScore(earned);
                result.setComment(grade.getComment());
                result.setCorrect(null);
                result.setReviewed(true);
            }
            total += nullToZero(result.getEarnedScore());
        }

        record.setScore(total);
        record.setReviewJson(JSONUtil.toJsonStr(reviewMap));
        record.setStatus(STATUS_SUBMITTED);
        record.setFailFlag(calculateFailFlag(exam, total));
        examRecordMapper.updateById(record);
    }

    @Transactional
    public void saveExam(ExamSaveRequest request) {
        CurrentUser user = SecurityUtils.currentUser();
        Exam exam = request.getId() == null ? new Exam() : examMapper.selectById(request.getId());
        if (exam == null) {
            throw new BusinessException("考试不存在");
        }
        exam.setTitle(request.getTitle());
        exam.setDescription(request.getDescription());
        exam.setDurationMinutes(request.getDurationMinutes());
        exam.setStartTime(request.getStartTime());
        exam.setEndTime(request.getEndTime());
        exam.setStatus(request.getStatus() == null ? 0 : request.getStatus());
        exam.setCreatedBy(exam.getCreatedBy() == null ? user.getId() : exam.getCreatedBy());

        List<Long> questionIds = request.getQuestionIds();
        if ("AUTO".equals(request.getMode()) && request.getCategoryQuestions() != null) {
            questionIds = autoGenerateQuestions(request.getCategoryQuestions());
        }
        if (questionIds == null) {
            questionIds = new ArrayList<>();
        }
        exam.setTotalScore(calculateTotalScore(questionIds));
        exam.setPassScore(resolvePassScore(request.getPassScore(), exam.getTotalScore()));
        if (exam.getId() == null) {
            examMapper.insert(exam);
        } else {
            examMapper.updateById(exam);
            examQuestionMapper.delete(new LambdaQueryWrapper<ExamQuestion>().eq(ExamQuestion::getExamId, exam.getId()));
        }
        saveExamQuestions(exam.getId(), questionIds);
    }

    private List<Long> autoGenerateQuestions(List<AutoGenerateConfig.CategoryQuestionCount> configs) {
        List<Long> result = new ArrayList<>();
        for (AutoGenerateConfig.CategoryQuestionCount config : configs) {
            String categoryId = String.valueOf(config.getCategoryId());
            if (config.getSingleCount() != null && config.getSingleCount() > 0) {
                result.addAll(randomPickQuestions(categoryId, "SINGLE", config.getSingleCount()));
            }
            if (config.getSubjectiveCount() != null && config.getSubjectiveCount() > 0) {
                result.addAll(randomPickQuestions(categoryId, "SUBJECTIVE", config.getSubjectiveCount()));
            }
        }
        return result;
    }

    private List<Long> randomPickQuestions(String category, String type, int count) {
        LambdaQueryWrapper<Question> wrapper = new LambdaQueryWrapper<Question>()
                .eq(Question::getCategory, category)
                .eq(Question::getType, type);
        List<Question> all = questionMapper.selectList(wrapper);
        if (all.isEmpty()) {
            throw new BusinessException("分类 [" + category + "] 下没有足够的 " + ("SINGLE".equals(type) ? "选择题" : "主观题") + "，请先去题库添加");
        }
        if (all.size() <= count) {
            List<Long> ids = all.stream().map(Question::getId).toList();
            return ids;
        }
        List<Question> shuffled = new ArrayList<>(all);
        java.util.Collections.shuffle(shuffled);
        return shuffled.subList(0, count).stream().map(Question::getId).toList();
    }

    public void deleteExam(Long id) {
        examMapper.deleteById(id);
    }

    @Transactional
    public ImportResult importExams(ExamImportRequest request) {
        if (request.getExams() == null || request.getExams().isEmpty()) {
            throw new BusinessException("导入内容不能为空");
        }
        int success = 0;
        for (ExamImportItem item : request.getExams()) {
            ExamSaveRequest saveRequest = new ExamSaveRequest();
            saveRequest.setTitle(item.getTitle());
            saveRequest.setDescription(item.getDescription());
            saveRequest.setDurationMinutes(item.getDurationMinutes());
            saveRequest.setPassScore(item.getPassScore());
            saveRequest.setStartTime(item.getStartTime());
            saveRequest.setEndTime(item.getEndTime());
            saveRequest.setStatus(item.getStatus() == null ? 0 : item.getStatus());
            List<Long> questionIds = new ArrayList<>();
            if (item.getQuestionIds() != null) {
                questionIds.addAll(item.getQuestionIds());
            }
            if (item.getQuestions() != null) {
                for (var question : item.getQuestions()) {
                    questionIds.add(questionService.save(question));
                }
            }
            saveRequest.setQuestionIds(questionIds);
            saveExam(saveRequest);
            success++;
        }
        return new ImportResult(success);
    }

    public ImportResult importExamsFromUrl(ImportUrlRequest request) {
        if (request.getUrl() == null || request.getUrl().isBlank()) {
            throw new BusinessException("URL 不能为空");
        }
        String body = HttpUtil.get(request.getUrl(), 10000);
        return importExams(parseImport(body));
    }

    @Transactional
    public MakeupExamResponse generateMakeupExam(Long examId) {
        Exam source = examMapper.selectById(examId);
        if (source == null) {
            throw new BusinessException("原考试不存在");
        }
        List<ExamRecord> failedRecords = examRecordMapper.selectList(new LambdaQueryWrapper<ExamRecord>()
                .eq(ExamRecord::getExamId, examId)
                .eq(ExamRecord::getStatus, STATUS_SUBMITTED)
                .eq(ExamRecord::getFailFlag, 1));
        if (failedRecords.isEmpty()) {
            throw new BusinessException("当前没有需要补考的学生");
        }

        Exam makeup = new Exam();
        makeup.setTitle(source.getTitle() + " - 补考");
        makeup.setDescription("系统根据不及格名单自动生成的补考试卷。");
        makeup.setDurationMinutes(source.getDurationMinutes());
        makeup.setTotalScore(source.getTotalScore());
        makeup.setPassScore(source.getPassScore());
        makeup.setMakeupOfExamId(source.getId());
        makeup.setStatus(1);
        makeup.setCreatedBy(SecurityUtils.currentUser().getId());
        makeup.setStartTime(LocalDateTime.now());
        makeup.setEndTime(LocalDateTime.now().plusDays(14));
        examMapper.insert(makeup);

        List<ExamQuestion> relations = examQuestionMapper.selectList(new LambdaQueryWrapper<ExamQuestion>()
                .eq(ExamQuestion::getExamId, examId)
                .orderByAsc(ExamQuestion::getSortNo));
        for (ExamQuestion relation : relations) {
            ExamQuestion copy = new ExamQuestion();
            copy.setExamId(makeup.getId());
            copy.setQuestionId(relation.getQuestionId());
            copy.setSortNo(relation.getSortNo());
            examQuestionMapper.insert(copy);
        }

        int notified = 0;
        for (ExamRecord record : failedRecords) {
            messageService.send(
                    record.getUserId(),
                    "补考通知",
                    "你在《" + source.getTitle() + "》中未达到及格线，系统已为你生成补考试卷《" + makeup.getTitle() + "》，请及时参加。"
            );
            notified++;
        }
        return new MakeupExamResponse(makeup.getId(), notified);
    }

    private RecordDetailView buildRecordDetail(ExamRecord record, boolean showAnswers) {
        Exam exam = examMapper.selectById(record.getExamId());
        Map<String, String> answers = parseAnswers(record.getAnswersJson());
        Map<String, QuestionReviewResult> reviewMap = parseReviewMap(record.getReviewJson());
        List<QuestionReviewView> questionViews = new ArrayList<>();
        int objectiveScore = 0;
        int subjectiveScore = 0;

        for (Question question : loadQuestions(record.getExamId())) {
            String key = String.valueOf(question.getId());
            QuestionReviewResult review = reviewMap.getOrDefault(key, new QuestionReviewResult());
            QuestionReviewView view = new QuestionReviewView();
            view.setId(question.getId());
            view.setType(question.getType());
            view.setContent(question.getContent());
            view.setOptions(parseOptions(question.getOptionsJson()));
            view.setUserAnswer(answers.get(key));
            view.setCorrectAnswer(showAnswers || !isSubjective(question) ? question.getAnswer() : null);
            view.setScore(question.getScore());
            view.setEarnedScore(nullToZero(review.getEarnedScore()));
            view.setCorrect(review.getCorrect());
            view.setPendingReview(isSubjective(question) && !Boolean.TRUE.equals(review.getReviewed()));
            view.setAnalysis(showAnswers ? question.getAnalysis() : null);
            view.setComment(showAnswers ? review.getComment() : null);
            questionViews.add(view);

            if (isSubjective(question)) {
                subjectiveScore += nullToZero(review.getEarnedScore());
            } else {
                objectiveScore += nullToZero(review.getEarnedScore());
            }
        }

        RecordDetailView detail = new RecordDetailView();
        detail.setExam(exam);
        detail.setRecord(record);
        detail.setQuestions(questionViews);
        detail.setObjectiveScore(objectiveScore);
        detail.setSubjectiveScore(subjectiveScore);
        detail.setFailed(record.getFailFlag() != null && record.getFailFlag() == 1);
        return detail;
    }

    private AdminRecordView toAdminRecordView(ExamRecord record) {
        Exam exam = examMapper.selectById(record.getExamId());
        User user = userMapper.selectById(record.getUserId());
        AdminRecordView view = new AdminRecordView();
        view.setId(record.getId());
        view.setExamId(record.getExamId());
        view.setExamTitle(exam == null ? "" : exam.getTitle());
        view.setUserId(record.getUserId());
        view.setStudentName(user == null ? "" : user.getRealName());
        view.setUsername(user == null ? "" : user.getUsername());
        view.setSubmitTime(record.getSubmitTime());
        view.setScore(record.getScore());
        view.setTotalScore(exam == null ? 0 : exam.getTotalScore());
        view.setPassScore(exam == null ? 0 : exam.getPassScore());
        view.setFailFlag(record.getFailFlag());
        view.setStatus(record.getStatus());
        return view;
    }

    private void validateAvailable(Exam exam) {
        if (exam == null || exam.getStatus() == null || exam.getStatus() != 1) {
            throw new BusinessException("考试未发布或不存在");
        }
        LocalDateTime now = LocalDateTime.now();
        if (exam.getStartTime() != null && now.isBefore(exam.getStartTime())) {
            throw new BusinessException("考试尚未开始");
        }
        if (exam.getEndTime() != null && now.isAfter(exam.getEndTime())) {
            throw new BusinessException("考试已结束");
        }
    }

    private List<QuestionView> loadQuestionViews(Long examId) {
        List<QuestionView> views = new ArrayList<>();
        for (Question question : loadQuestions(examId)) {
            QuestionView view = new QuestionView();
            view.setId(question.getId());
            view.setType(question.getType());
            view.setContent(question.getContent());
            view.setScore(question.getScore());
            view.setOptions(parseOptions(question.getOptionsJson()));
            views.add(view);
        }
        return views;
    }

    private List<Question> loadQuestions(Long examId) {
        List<ExamQuestion> relations = examQuestionMapper.selectList(new LambdaQueryWrapper<ExamQuestion>()
                .eq(ExamQuestion::getExamId, examId)
                .orderByAsc(ExamQuestion::getSortNo));
        List<Question> questions = new ArrayList<>();
        for (ExamQuestion relation : relations) {
            Question question = questionMapper.selectById(relation.getQuestionId());
            if (question != null) {
                questions.add(question);
            }
        }
        return questions;
    }

    private ExamImportRequest parseImport(String body) {
        if (body == null || body.isBlank()) {
            throw new BusinessException("远程导入内容为空");
        }
        String json = body.trim();
        if (json.startsWith("[")) {
            ExamImportRequest request = new ExamImportRequest();
            request.setExams(JSONUtil.parseArray(json).toList(ExamImportItem.class));
            return request;
        }
        return JSONUtil.toBean(json, ExamImportRequest.class);
    }

    private Integer calculateTotalScore(List<Long> questionIds) {
        if (questionIds == null || questionIds.isEmpty()) {
            return 0;
        }
        int total = 0;
        for (Long questionId : questionIds) {
            Question question = questionMapper.selectById(questionId);
            if (question != null) {
                total += nullToZero(question.getScore());
            }
        }
        return total;
    }

    private void saveExamQuestions(Long examId, List<Long> questionIds) {
        if (questionIds == null) {
            return;
        }
        for (int i = 0; i < questionIds.size(); i++) {
            ExamQuestion relation = new ExamQuestion();
            relation.setExamId(examId);
            relation.setQuestionId(questionIds.get(i));
            relation.setSortNo(i + 1);
            examQuestionMapper.insert(relation);
        }
    }

    private boolean isSubjective(Question question) {
        return TYPE_SUBJECTIVE.equalsIgnoreCase(question.getType());
    }

    private int calculateFailFlag(Exam exam, int score) {
        return score < resolvePassScore(exam == null ? null : exam.getPassScore(), exam == null ? 0 : exam.getTotalScore()) ? 1 : 0;
    }

    private int resolvePassScore(Integer passScore, Integer totalScore) {
        if (passScore != null && passScore > 0) {
            return passScore;
        }
        return (int) Math.ceil(nullToZero(totalScore) * 0.6);
    }

    private int nullToZero(Integer value) {
        return value == null ? 0 : value;
    }

    private String nullToEmpty(String value) {
        return value == null ? "" : value;
    }

    private Map<String, String> toAnswerMap(Map<Long, String> answers) {
        Map<String, String> result = new LinkedHashMap<>();
        if (answers == null) {
            return result;
        }
        for (Map.Entry<Long, String> entry : answers.entrySet()) {
            result.put(String.valueOf(entry.getKey()), entry.getValue());
        }
        return result;
    }

    private Map<String, String> parseAnswers(String json) {
        Map<String, String> map = new HashMap<>();
        if (json == null || json.isBlank()) {
            return map;
        }
        JSONObject object = JSONUtil.parseObj(json);
        for (String key : object.keySet()) {
            map.put(key, object.getStr(key));
        }
        return map;
    }

    private Map<String, QuestionReviewResult> parseReviewMap(String json) {
        Map<String, QuestionReviewResult> map = new LinkedHashMap<>();
        if (json == null || json.isBlank()) {
            return map;
        }
        JSONObject object = JSONUtil.parseObj(json);
        for (String key : object.keySet()) {
            map.put(key, object.getJSONObject(key).toBean(QuestionReviewResult.class));
        }
        return map;
    }

    private List<String> parseOptions(String optionsJson) {
        if (optionsJson == null || optionsJson.isBlank()) {
            return List.of();
        }
        return JSONUtil.parseArray(optionsJson).toList(String.class);
    }
}
