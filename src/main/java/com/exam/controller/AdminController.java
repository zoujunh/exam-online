package com.exam.controller;

import com.exam.common.ApiResponse;
import com.exam.dto.ExamSaveRequest;
import com.exam.dto.ExamImportRequest;
import com.exam.dto.AdminRecordView;
import com.exam.dto.GradeRecordRequest;
import com.exam.dto.ImportResult;
import com.exam.dto.ImportUrlRequest;
import com.exam.dto.MakeupExamResponse;
import com.exam.dto.QuestionImportRequest;
import com.exam.dto.QuestionSaveRequest;
import com.exam.dto.RecordDetailView;
import com.exam.dto.UserSaveRequest;
import com.exam.entity.Exam;
import com.exam.entity.Question;
import com.exam.entity.User;
import com.exam.service.ExamService;
import com.exam.service.QuestionService;
import com.exam.service.UserService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

@RestController
@RequestMapping("/api/admin")
public class AdminController {
    private final ExamService examService;
    private final QuestionService questionService;
    private final UserService userService;

    public AdminController(ExamService examService, QuestionService questionService, UserService userService) {
        this.examService = examService;
        this.questionService = questionService;
        this.userService = userService;
    }

    @GetMapping("/exams")
    public ApiResponse<List<Exam>> exams() {
        return ApiResponse.ok(examService.adminList());
    }

    @PostMapping("/exams")
    public ApiResponse<Void> saveExam(@RequestBody ExamSaveRequest request) {
        examService.saveExam(request);
        return ApiResponse.ok();
    }

    @PostMapping("/exams/import-json")
    public ApiResponse<ImportResult> importExams(@RequestBody ExamImportRequest request) {
        return ApiResponse.ok(examService.importExams(request));
    }

    @PostMapping("/exams/import-url")
    public ApiResponse<ImportResult> importExamsFromUrl(@RequestBody ImportUrlRequest request) {
        return ApiResponse.ok(examService.importExamsFromUrl(request));
    }

    @DeleteMapping("/exams/{id}")
    public ApiResponse<Void> deleteExam(@PathVariable Long id) {
        examService.deleteExam(id);
        return ApiResponse.ok();
    }

    @PostMapping("/exams/{id}/makeup")
    public ApiResponse<MakeupExamResponse> generateMakeup(@PathVariable Long id) {
        return ApiResponse.ok(examService.generateMakeupExam(id));
    }

    @GetMapping("/records")
    public ApiResponse<List<AdminRecordView>> records(@RequestParam(required = false) String status) {
        return ApiResponse.ok(examService.adminRecords(status));
    }

    @GetMapping("/records/export")
    public void exportRecords(@RequestParam(required = false) String status, HttpServletResponse response) throws IOException {
        String csv = examService.exportRecordsCsv(status);
        byte[] bytes = csv.getBytes(StandardCharsets.UTF_8);
        response.setContentType("text/csv; charset=UTF-8");
        response.setHeader("Content-Disposition", "attachment; filename=exam-records.csv");
        response.getOutputStream().write(new byte[]{(byte) 0xEF, (byte) 0xBB, (byte) 0xBF}); // BOM
        response.getOutputStream().write(bytes);
        response.getOutputStream().flush();
    }

    @GetMapping("/records/{id}")
    public ApiResponse<RecordDetailView> recordDetail(@PathVariable Long id) {
        return ApiResponse.ok(examService.adminRecordDetail(id));
    }

    @PostMapping("/records/{id}/grade")
    public ApiResponse<Void> gradeRecord(@PathVariable Long id, @RequestBody GradeRecordRequest request) {
        request.setRecordId(id);
        examService.gradeRecord(request);
        return ApiResponse.ok();
    }

    @GetMapping("/questions")
    public ApiResponse<List<Question>> questions() {
        return ApiResponse.ok(questionService.list());
    }

    @PostMapping("/questions")
    public ApiResponse<Void> saveQuestion(@RequestBody QuestionSaveRequest request) {
        questionService.save(request);
        return ApiResponse.ok();
    }

    @PostMapping("/questions/import-json")
    public ApiResponse<ImportResult> importQuestions(@RequestBody QuestionImportRequest request) {
        return ApiResponse.ok(questionService.importQuestions(request));
    }

    @PostMapping("/questions/import-url")
    public ApiResponse<ImportResult> importQuestionsFromUrl(@RequestBody ImportUrlRequest request) {
        return ApiResponse.ok(questionService.importQuestionsFromUrl(request));
    }

    @PostMapping("/questions/{id}/category")
    public ApiResponse<Void> updateQuestionCategory(@PathVariable Long id, @RequestBody java.util.Map<String, String> body) {
        questionService.updateCategory(id, body.get("category"));
        return ApiResponse.ok();
    }

    @DeleteMapping("/questions/{id}")
    public ApiResponse<Void> deleteQuestion(@PathVariable Long id) {
        questionService.delete(id);
        return ApiResponse.ok();
    }

    @GetMapping("/students")
    public ApiResponse<List<User>> students() {
        return ApiResponse.ok(userService.students());
    }

    @PostMapping("/students")
    public ApiResponse<Void> saveStudent(@RequestBody UserSaveRequest request) {
        userService.saveStudent(request);
        return ApiResponse.ok();
    }

    @DeleteMapping("/students/{id}")
    public ApiResponse<Void> deleteStudent(@PathVariable Long id) {
        userService.deleteStudent(id);
        return ApiResponse.ok();
    }
}
