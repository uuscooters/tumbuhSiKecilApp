package com.tumbuhsikecil.tumbuih_si_kecil_backend.application.usecase;

import com.tumbuhsikecil.tumbuih_si_kecil_backend.application.dto.ChildResponse;
import com.tumbuhsikecil.tumbuih_si_kecil_backend.domain.Child;
import com.tumbuhsikecil.tumbuih_si_kecil_backend.domain.repository.ChildRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

public class GetChildrenByUseCase {
    private final ChildRepository childRepository;

    public GetChildrenByUseCase(ChildRepository childRepository) {
        this.childRepository = childRepository;
    }

    @Transactional(readOnly = true)
    public List<ChildResponse> execute(UUID userid){
        List<Child> byUserId = childRepository.findByUserId(userid);
        return  byUserId.stream().map(ChildResponse::fromDomain).toList();
    }
}
