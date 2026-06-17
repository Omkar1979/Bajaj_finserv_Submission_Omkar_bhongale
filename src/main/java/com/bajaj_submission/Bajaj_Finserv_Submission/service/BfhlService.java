package com.bajaj_submission.Bajaj_Finserv_Submission.service;

import com.bajaj_submission.Bajaj_Finserv_Submission.dto.BfhlRequest;
import com.bajaj_submission.Bajaj_Finserv_Submission.dto.BfhlResponse;

public interface BfhlService {

    BfhlResponse process(BfhlRequest request, String requestId);
}
