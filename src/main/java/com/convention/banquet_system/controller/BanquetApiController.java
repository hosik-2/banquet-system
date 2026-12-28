package com.convention.banquet_system.controller;

import com.convention.banquet_system.auth.CurrentMember;
import com.convention.banquet_system.auth.LoginMember;
import com.convention.banquet_system.dto.*;
import com.convention.banquet_system.exception.ErrorResponse;
import com.convention.banquet_system.query.BanquetDetail;
import com.convention.banquet_system.service.BanquetService;
import com.convention.banquet_system.service.result.BanquetUpdateResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.headers.Header;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.lang.reflect.Type;
import java.net.URI;
import java.time.LocalDateTime;


@Slf4j
@RequiredArgsConstructor
@RestController
@RequestMapping("/api/banquets")
public class BanquetApiController {

    private final BanquetService banquetService;

    @Operation(summary = "행사 등록")
    @ApiResponse(
            responseCode = "201",
            headers = @Header(name = "Location", description = "생성된 리소스 위치", schema = @Schema(type = "string")),
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = BanquetCreateResponse.class))
    )
    @ApiResponse(
            responseCode = "400",
            description = "요청 데이터 검증 실패 또는 잘못된 행사 시간 설정",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))
    )
    @ApiResponse(
            responseCode = "403",
            description = "사용자가 행사를 등록할 권한이 없음",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))
    )
    @ApiResponse(
            responseCode = "409",
            description = "등록하려는 행사 날짜, 시각, 장소에 이미 행사가 있음",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))
    )
    @Parameter(
            name = "X-Member-Id",
            in = ParameterIn.HEADER,
            description = "현재 사용자 ID",
            required = true,
            schema = @Schema(implementation = Long.class)
    )
    @PostMapping
    public ResponseEntity<BanquetCreateResponse> registerBanquet(@Valid @RequestBody BanquetCreateRequest dto,
                                                                 @CurrentMember @Parameter(hidden = true) LoginMember actor) {

        Long banquetId = banquetService.registerBanquet(dto, actor);
        BanquetCreateResponse response = new BanquetCreateResponse(LocalDateTime.now(), banquetId, "행사 생성 완료.");
        HttpHeaders headers = new HttpHeaders();
        headers.set("Location", "/api/banquets/" + response.getBanquetId());
        return new ResponseEntity<>(response, headers, HttpStatus.CREATED);

    }

    @Operation(summary = "행사 상세 조회")
    @ApiResponse(
            responseCode = "200",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = BanquetCreateResponse.class))
    )
    @ApiResponse(
            responseCode = "404",
            description = "조회하려는 행사 미존재",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))
    )
    @GetMapping("/{banquetId}")
    public ResponseEntity<BanquetDetailResponse> getBanquetDetail(@PathVariable Long banquetId) {
        BanquetDetail banquetDetail = banquetService.getBanquetDetail(banquetId);
        BanquetDetailResponse response = BanquetDetailResponse.from(banquetDetail, "행사 조회 완료");
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @Operation(summary = "행사 내용 수정")
    @ApiResponse(
            responseCode = "200",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = BanquetUpdateResponse.class))
    )
    @ApiResponse(
            responseCode = "400",
            description = "요청 데이터 검증 실패 또는 잘못된 행사 시간 설정",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))
    )
    @ApiResponse(
            responseCode = "403",
            description = "로그인 된 사용자가 행사를 수정할 권한이 없음",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))
    )
    @ApiResponse(
            responseCode = "404",
            description = "조회하려는 행사 미존재",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))
    )
    @ApiResponse(
            responseCode = "409",
            description = "수정 요청 행사가 이미 있는 행사와 겹치거나, 이전 수정이 먼저 이루어져 버전이 다름",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))
    )
    @Parameter(
            name = "X-Member-Id",
            in = ParameterIn.HEADER,
            description = "현재 사용자 ID",
            required = true,
            schema = @Schema(implementation = Long.class)
    )
    @PutMapping("/{banquetId}")
    public ResponseEntity<BanquetUpdateResponse> modifyBanquet(@PathVariable Long banquetId,
                                                               @Valid @RequestBody BanquetUpdateRequest dto,
                                                               @CurrentMember @Parameter(hidden = true) LoginMember actor) {
        BanquetUpdateResult updateBanquet = banquetService.updateBanquet(banquetId, dto, actor);
        BanquetUpdateResponse response = new BanquetUpdateResponse(
                updateBanquet.getBanquetId(), updateBanquet.getVersion(), "행사 수정 완료.");
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @Operation(summary = "행사 상태 수정")
    @ApiResponse(
            responseCode = "200",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = BanquetUpdateResponse.class))
    )
    @ApiResponse(
            responseCode = "400",
            description = "요청 데이터 검증 실패, 허용되지 않은 상태 전이, 완료 변경 시 현 시각이 행사 종료 시각을 지나지 않음",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))
    )
    @ApiResponse(
            responseCode = "403",
            description = "로그인 된 사용자가 행사를 수정할 권한이 없음",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))
    )
    @ApiResponse(
            responseCode = "404",
            description = "조회하려는 행사 미존재",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))
    )
    @ApiResponse(
            responseCode = "409",
            description = "이전 수정이 먼저 이루어져 버전이 다름",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))
    )
    @Parameter(
            name = "X-Member-Id",
            in = ParameterIn.HEADER,
            description = "현재 사용자 ID",
            required = true,
            schema = @Schema(implementation = Long.class)
    )
    @PutMapping("/{banquetId}/status")
    public ResponseEntity<Long> changeStatus(@PathVariable Long banquetId,
                                             @Valid @RequestBody ChangeStatusRequest dto,
                                             @CurrentMember @Parameter(hidden = true) LoginMember actor) {
        Long response = banquetService.updateBanquetStatus(banquetId, dto, actor);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }


}
