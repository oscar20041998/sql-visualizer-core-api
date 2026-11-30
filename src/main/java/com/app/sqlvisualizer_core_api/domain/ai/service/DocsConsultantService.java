package com.app.sqlvisualizer_core_api.domain.ai.service;

import com.app.sqlvisualizer_core_api.domain.ai.dto.DocsContextResponse;

public interface DocsConsultantService {

    DocsContextResponse getContext(String question);
}
