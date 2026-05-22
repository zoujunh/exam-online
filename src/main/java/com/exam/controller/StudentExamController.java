package com.exam.controller;

import com.exam.common.ApiResponse;
import com.exam.dto.ExamPaperView;
import com.exam.dto.RecordDetailView;
import com.exam.dto.SubmitExamRequest;
import com.exam.dto.SubmitExamResponse;
import com.exam.entity.Exam;
import com.exam.entity.ExamRecord;
import com.exam.entity.Message;
import com.exam.entity.User;
import com.exam.mapper.UserMapper;
import com.exam.security.SecurityUtils;
import com.exam.service.ExamService;
import com.exam.service.MessageService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/student")
public class StudentExamController {
    private final ExamService examService;
    private final MessageService messageService;
    private final UserMapper userMapper;

    public StudentExamController(ExamService examService, MessageService messageService, UserMapper userMapper) {
        this.examService = examService;
        this.messageService = messageService;
        this.userMapper = userMapper;
    }

    @GetMapping("/exams")
    public ApiResponse<List<Exam>> exams() {
        Long userId = SecurityUtils.currentUser().getId();
        User user = userMapper.selectById(userId);
        LocalDateTime registeredAfter = user != null ? user.getCreatedAt() : null;
        return ApiResponse.ok(examService.listAvailable(userId, registeredAfter));
    }

    @PostMapping("/exams/{examId}/start")
    public ApiResponse<ExamPaperView> start(@PathVariable Long examId) {
        return ApiResponse.ok(examService.start(examId));
    }

    @PostMapping("/exams/{examId}/submit")
    public ApiResponse<SubmitExamResponse> submit(@PathVariable Long examId, @RequestBody SubmitExamRequest request) {
        return ApiResponse.ok(examService.submit(examId, request));
    }

    @GetMapping("/records")
    public ApiResponse<List<ExamRecord>> records() {
        return ApiResponse.ok(examService.myRecords());
    }

    @GetMapping("/records/{recordId}")
    public ApiResponse<RecordDetailView> recordDetail(@PathVariable Long recordId) {
        return ApiResponse.ok(examService.myRecordDetail(recordId));
    }

    @GetMapping("/messages")
    public ApiResponse<List<Message>> messages() {
        return ApiResponse.ok(messageService.myMessages());
    }

    @PostMapping("/messages/{id}/read")
    public ApiResponse<Void> readMessage(@PathVariable Long id) {
        messageService.markRead(id);
        return ApiResponse.ok();
    }
}
