package com.hanaro.service;

import com.hanaro.dto.ProductRequest;
import com.hanaro.entity.Product;
import com.hanaro.entity.ProductType;
import com.hanaro.repository.ProductRepository;
import com.hanaro.security.exception.CustomException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductAdminServiceTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private FileService fileService;

    @InjectMocks
    private ProductAdminService productAdminService;

    @Test
    void create_savesProduct() {
        ProductRequest request = new ProductRequest();
        request.setName("신규 상품");
        request.setProductType(ProductType.DEPOSIT);
        request.setDepositAmount(1000000L);
        request.setPeriod(12);
        request.setMaturityInterestRate(3.2);
        request.setCancelInterestRate(1.0);

        when(productRepository.save(any(Product.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Product saved = productAdminService.create(request);

        assertThat(saved.getName()).isEqualTo("신규 상품");
        verify(productRepository).save(any(Product.class));
    }

    @Test
    void create_withFile_usesUploadedImagePath() {
        ProductRequest request = new ProductRequest();
        request.setName("파일 상품");
        request.setProductType(ProductType.SAVING);
        request.setDepositAmount(300000L);
        request.setPaymentCycle("MONTH");
        request.setPeriod(12);
        request.setMaturityInterestRate(4.0);
        request.setCancelInterestRate(1.0);
        MockMultipartFile file = new MockMultipartFile("file", "a.png", "image/png", "x".getBytes());

        when(fileService.saveFile(any())).thenReturn("/upload/20260319/a.png");
        when(productRepository.save(any(Product.class))).thenAnswer(invocation -> invocation.getArgument(0));

        request.setFile(file);
        Product saved = productAdminService.create(request);

        assertThat(saved.getImageUrl()).isEqualTo("/upload/20260319/a.png");
    }

    @Test
    void update_changesProductFields() {
        Product product = Product.builder()
                .id(1L)
                .name("기존 상품")
                .productType(ProductType.DEPOSIT)
                .depositAmount(1000000L)
                .period(12)
                .maturityInterestRate(3.0)
                .cancelInterestRate(1.0)
                .build();

        ProductRequest request = new ProductRequest();
        request.setName("수정 상품");
        request.setProductType(ProductType.SAVING);
        request.setDepositAmount(200000L);
        request.setPaymentCycle("WEEK");
        request.setPeriod(6);
        request.setMaturityInterestRate(3.8);
        request.setCancelInterestRate(1.2);

        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(productRepository.save(any(Product.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Product updated = productAdminService.update(1L, request);

        assertThat(updated.getName()).isEqualTo("수정 상품");
        assertThat(updated.getProductType()).isEqualTo(ProductType.SAVING);
        assertThat(updated.getPaymentCycle()).isEqualTo("WEEK");
    }

    @Test
    void update_throwsWhenProductMissing() {
        when(productRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> productAdminService.update(1L, new ProductRequest()))
                .isInstanceOf(CustomException.class);
    }

    @Test
    void delete_callsRepositoryDelete() {
        productAdminService.delete(3L);
        verify(productRepository).deleteById(3L);
    }
}
