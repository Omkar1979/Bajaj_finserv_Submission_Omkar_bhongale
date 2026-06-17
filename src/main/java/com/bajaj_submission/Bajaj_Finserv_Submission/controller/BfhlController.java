package com.bajaj_submission.Bajaj_Finserv_Submission.controller;

import com.bajaj_submission.Bajaj_Finserv_Submission.dto.BfhlRequest;
import com.bajaj_submission.Bajaj_Finserv_Submission.dto.BfhlResponse;
import com.bajaj_submission.Bajaj_Finserv_Submission.service.BfhlService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@Slf4j
@RestController
@RequiredArgsConstructor
public class BfhlController {

    public static final String REQUEST_ID_HEADER = "X-Request-Id";

    private final BfhlService bfhlService;

    @PostMapping("/bfhl")
    public ResponseEntity<BfhlResponse> processBfhl(
            @RequestHeader(REQUEST_ID_HEADER) String requestId,
            @Valid @RequestBody BfhlRequest request) {
        log.info("Received POST /bfhl request with requestId={}", requestId);
        BfhlResponse response = bfhlService.process(request, requestId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        return ResponseEntity.ok(Map.of("status", "UP"));
    }
}
