package com.flyqy.outdoorllm.controller;

import com.flyqy.outdoorllm.dto.ApiResponse;
import com.flyqy.outdoorllm.entity.IndustryTerm;
import com.flyqy.outdoorllm.repository.IndustryTermRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/terms")
@RequiredArgsConstructor
public class TermController {

    private final IndustryTermRepository termRepository;

    @GetMapping("/list")
    public ApiResponse<List<IndustryTerm>> list(@RequestParam(required = false) String category) {
        List<IndustryTerm> list = category != null
                ? termRepository.findByCategory(category)
                : termRepository.findAll();
        return ApiResponse.success(list);
    }

    @PostMapping("/add")
    public ApiResponse<IndustryTerm> add(@RequestBody IndustryTerm term) {
        return ApiResponse.success(termRepository.save(term));
    }

    @GetMapping("/search")
    public ApiResponse<List<IndustryTerm>> search(@RequestParam String keyword) {
        return ApiResponse.success(termRepository.searchByKeyword(keyword));
    }
}
