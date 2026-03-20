package com.hanaro.service;

import com.hanaro.entity.Product;
import com.hanaro.entity.ProductType;
import com.hanaro.repository.ProductRepository;
import com.hanaro.security.exception.CustomException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private ProductService productService;

    @Test
    void findAll_returnsMappedResponses() {
        Product deposit = Product.builder()
                .id(1L)
                .name("예금 상품")
                .productType(ProductType.DEPOSIT)
                .depositAmount(1000000L)
                .period(12)
                .maturityInterestRate(3.5)
                .cancelInterestRate(1.0)
                .build();

        Product saving = Product.builder()
                .id(2L)
                .name("적금 상품")
                .productType(ProductType.SAVING)
                .depositAmount(300000L)
                .paymentCycle("MONTH")
                .period(6)
                .maturityInterestRate(4.0)
                .cancelInterestRate(1.2)
                .build();

        when(productRepository.findAll()).thenReturn(List.of(deposit, saving));

        assertThat(productService.findAll())
                .hasSize(2)
                .extracting("name")
                .containsExactly("예금 상품", "적금 상품");
    }

    @Test
    void findById_returnsMappedResponse() {
        Product product = Product.builder()
                .id(1L)
                .name("예금 상품")
                .productType(ProductType.DEPOSIT)
                .depositAmount(1000000L)
                .period(12)
                .maturityInterestRate(3.5)
                .cancelInterestRate(1.0)
                .build();

        when(productRepository.findById(1L)).thenReturn(Optional.of(product));

        assertThat(productService.findById(1L).getName()).isEqualTo("예금 상품");
    }

    @Test
    void findById_throwsWhenMissing() {
        when(productRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> productService.findById(999L))
                .isInstanceOf(CustomException.class);
    }
}
