package com.hanaro.controller;

import com.hanaro.dto.ProductRequest;
import com.hanaro.dto.ProductResponse;
import com.hanaro.service.ProductService;
import com.hanaro.service.ProductAdminService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.MediaType;

@Tag(name = "ADMIN API", description = "상품 관리 (등록/수정/삭제)")
@RestController
@RequestMapping("/api/admin/products")
@RequiredArgsConstructor
@Validated
@PreAuthorize("hasRole('ADMIN')")
public class AdminProductController {

    private final ProductAdminService productAdminService;
    private final ProductService productService;

    @Operation(
            summary = "예적금 상품 목록 조회",
            description = "관리자가 등록된 전체 예금/적금 상품 목록을 조회합니다. 상품명, 종류, 금리, 기간, 대표 이미지와 예상 가입 일정을 확인할 수 있습니다."
    )
    @GetMapping
    public java.util.List<ProductResponse> getProducts() {
        return productService.findAll();
    }

    @Operation(
            summary = "예적금 상품 상세 조회",
            description = "관리자가 상품 ID로 특정 예금/적금 상품의 상세 정보를 조회합니다."
    )
    @GetMapping("/{id}")
    public ProductResponse getProduct(
            @PathVariable @Positive(message = "상품 ID는 0보다 커야 합니다") Long id
    ) {
        return productService.findById(id);
    }

    // 상품 등록
    @Operation(
            summary = "예적금 상품 등록",
            description = "관리자가 예금 또는 적금 상품을 등록합니다. 상품명, 상품 종류, 납입 금액, 적금 납입 주기, 가입 기간, 만기/해지 수익률과 대표 이미지를 함께 등록할 수 있습니다."
    )
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ProductResponse create(
            @ModelAttribute @Valid ProductRequest request
    ) {
        return ProductResponse.from(
                productAdminService.create(request)
        );
    }

    // 상품 수정
    @Operation(
            summary = "예적금 상품 수정",
            description = "기존 상품 정보를 수정합니다. 대표 이미지는 새 파일을 첨부하면 교체되고, 첨부하지 않으면 기존 이미지가 유지됩니다."
    )
    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ProductResponse update(
            @PathVariable @Positive(message = "상품 ID는 0보다 커야 합니다") Long id,
            @ModelAttribute @Valid ProductRequest request
    ) {
        return ProductResponse.from(
                productAdminService.update(id, request)
        );
    }

    // 상품 삭제
    @Operation(
            summary = "예적금 상품 삭제",
            description = "관리자가 상품 ID를 기준으로 예금/적금 상품을 삭제합니다."
    )
    @DeleteMapping("/{id}")
    public void delete(@PathVariable @Positive(message = "상품 ID는 0보다 커야 합니다") Long id) {
        productAdminService.delete(id);
    }
}
