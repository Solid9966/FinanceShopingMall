package com.hanaro.service;

import com.hanaro.dto.ProductRequest;
import com.hanaro.entity.Product;
import com.hanaro.repository.ProductRepository;
import com.hanaro.security.exception.CustomException;
import com.hanaro.security.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProductAdminService {

    private final ProductRepository productRepository;
    private final FileService fileService;

    // ✅ create 수정
    public Product create(ProductRequest request) {

        log.info("상품 등록 시도 - name={}", request.getName());
        String imageUrl = null;

        if (request.getFile() != null && !request.getFile().isEmpty()) {
            imageUrl = fileService.saveFile(request.getFile());
        }

        Product product = Product.builder()
                .name(request.getName())
                .productType(request.getProductType())
                .depositAmount(request.getDepositAmount())
                .paymentCycle(request.getPaymentCycle())
                .period(request.getPeriod())
                .maturityInterestRate(request.getMaturityInterestRate())
                .cancelInterestRate(request.getCancelInterestRate())
                .imageUrl(imageUrl)
                .build();

        Product saved = productRepository.save(product);

        log.info("상품 등록 완료 - id={}, name={}", saved.getId(), saved.getName());

        return saved;
    }

    // ✅ update도 같이 맞춰야 함 (중요🔥)
    public Product update(Long id, ProductRequest request) {

        log.info("상품 수정 시도 - id={}", id);
        Product p = productRepository.findById(id)
                .orElseThrow(() -> new CustomException(ErrorCode.PRODUCT_NOT_FOUND));

        p.setName(request.getName());
        p.setProductType(request.getProductType());
        p.setDepositAmount(request.getDepositAmount());
        p.setPaymentCycle(request.getPaymentCycle());
        p.setPeriod(request.getPeriod());
        p.setMaturityInterestRate(request.getMaturityInterestRate());
        p.setCancelInterestRate(request.getCancelInterestRate());

        // 👉 파일 있으면 업데이트
        if (request.getFile() != null && !request.getFile().isEmpty()) {
            String imageUrl = fileService.saveFile(request.getFile());
            p.setImageUrl(imageUrl);
        }

        Product updated = productRepository.save(p);

        log.info("상품 수정 완료 - id={}, name={}", updated.getId(), updated.getName());

        return updated;
    }

    public void delete(Long id) {

        log.info("상품 삭제 시도 - id={}", id);

        productRepository.deleteById(id);

        log.info("상품 삭제 완료 - id={}", id);
    }}
