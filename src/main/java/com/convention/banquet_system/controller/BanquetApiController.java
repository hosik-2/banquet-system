package com.convention.banquet_system.controller;

import com.convention.banquet_system.auth.CurrentMember;
import com.convention.banquet_system.auth.LoginMember;
import com.convention.banquet_system.dto.*;
import com.convention.banquet_system.query.BanquetDetail;
import com.convention.banquet_system.service.BanquetService;
import com.convention.banquet_system.service.result.BanquetUpdateResult;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.time.LocalDateTime;


@Slf4j
@RequiredArgsConstructor
@RestController
@RequestMapping("/api/banquets")
public class BanquetApiController {

    private final BanquetService banquetService;

    @PostMapping
    public ResponseEntity<BanquetCreateResponse> registerBanquet(@Valid @RequestBody BanquetCreateRequest dto,
                                                                 @CurrentMember LoginMember actor) {

        Long banquetId = banquetService.registerBanquet(dto, actor);
        BanquetCreateResponse response = new BanquetCreateResponse(LocalDateTime.now(), banquetId, "행사 생성 완료.");
        HttpHeaders headers = new HttpHeaders();
        headers.set("Location", "/api/banquets/" + response.getBanquetId());
        return new ResponseEntity<>(response, headers, HttpStatus.CREATED);

    }

    @GetMapping("/{banquetId}")
    public ResponseEntity<BanquetDetailResponse> getBanquetDetail(@PathVariable Long banquetId) {
        BanquetDetail banquetDetail = banquetService.getBanquetDetail(banquetId);
        BanquetDetailResponse response = BanquetDetailResponse.from(banquetDetail, "행사 조회 완료");
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @PutMapping("/{banquetId}")
    public ResponseEntity<BanquetUpdateResponse> modifyBanquet(@PathVariable Long banquetId,
                                                               @Valid @RequestBody BanquetUpdateRequest dto,
                                                               @CurrentMember LoginMember actor) {
        BanquetUpdateResult updateBanquet = banquetService.updateBanquet(banquetId, dto, actor);
        BanquetUpdateResponse response = new BanquetUpdateResponse(
                updateBanquet.getBanquetId(), updateBanquet.getVersion(), "행사 수정 완료.");
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @PutMapping("/{banquetId}/status")
    public ResponseEntity<Long> changeStatus(@PathVariable Long banquetId,
                                             @Valid @RequestBody ChangeStatusRequest dto,
                                             @CurrentMember LoginMember actor) {
        Long response = banquetService.updateBanquetStatus(banquetId, dto, actor);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }


}
