// 상품조회
package com.hanaro.controller;

import com.hanaro.dto.ProductResponse;
import com.hanaro.entity.Product;
import com.hanaro.repository.ProductRepository;
import com.hanaro.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "USER API", description = "상품 조회")
@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
@Validated
@PreAuthorize("isAuthenticated()")
public class ProductController {

    private final ProductService productService;

    // 상품 목록 조회
    @Operation(
            summary = "상품 목록 조회",
            description = "사용자가 가입 가능한 예금/적금 상품 목록을 조회합니다. 상품 종류, 가입 기간, 금리, 대표 이미지 정보를 확인할 수 있습니다."
    )
    @GetMapping
    public List<ProductResponse> getProducts() {
        return productService.findAll();
    }

    // 상품 상세 조회
    @Operation(
            summary = "상품 상세 조회",
            description = "상품 ID로 특정 예금/적금 상품의 상세 정보를 조회합니다. 가입 전 금리와 납입 조건을 확인할 때 사용합니다."
    )
    @GetMapping("/{id}")
    public ProductResponse getProduct(@PathVariable @Positive(message = "상품 ID는 0보다 커야 합니다") Long id) {
        return productService.findById(id);
    }
}
