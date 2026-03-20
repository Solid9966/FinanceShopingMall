package com.hanaro.repository;

import com.hanaro.entity.Product;
import com.hanaro.entity.ProductType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Transactional
class ProductRepositoryTest {

    @Autowired
    private ProductRepository repository;

    @Test
    void save_persistsProduct() {
        Product product = Product.builder()
                .name("저장 테스트 상품")
                .productType(ProductType.DEPOSIT)
                .depositAmount(1000000L)
                .period(12)
                .maturityInterestRate(3.5)
                .cancelInterestRate(1.0)
                .build();

        Product saved = repository.save(product);

        assertThat(saved.getId()).isNotNull();
        assertThat(repository.findById(saved.getId())).isPresent();
    }

    @Test
    void findAll_returnsSeedProducts() {
        assertThat(repository.findAll())
                .isNotEmpty()
                .extracting(Product::getName)
                .contains("하나 정기예금 6개월", "하나 자유적금 월납");
        assertThat(repository.countByProductType(ProductType.DEPOSIT)).isGreaterThan(0);
        assertThat(repository.countByProductType(ProductType.SAVING)).isGreaterThan(0);
    }

    @Test
    void update_changesPersistedState() {
        Product product = repository.findById(1L).orElseThrow();

        product.setName("변경된 상품");
        product.setDepositAmount(999999L);

        Product updated = repository.save(product);

        assertThat(updated.getName()).isEqualTo("변경된 상품");
        assertThat(updated.getDepositAmount()).isEqualTo(999999L);
    }

    @Test
    void findById_returnsEmptyWhenProductMissing() {
        assertThat(repository.findById(99999L)).isEmpty();
        assertThat(repository.hasProduct(99999L)).isFalse();
    }

    @Test
    void deleteById_removesSavedProduct() {
        Product product = repository.save(Product.builder()
                .name("삭제 테스트 상품")
                .productType(ProductType.SAVING)
                .depositAmount(300000L)
                .paymentCycle("MONTH")
                .period(6)
                .maturityInterestRate(3.1)
                .cancelInterestRate(1.0)
                .build());

        repository.deleteById(product.getId());

        assertThat(repository.findById(product.getId())).isEmpty();
    }

    @Test
    void findAll_containsBothDepositAndSavingProducts() {
        assertThat(repository.findAll())
                .extracting(Product::getProductType)
                .contains(ProductType.DEPOSIT, ProductType.SAVING);
        assertThat(repository.hasProduct(1L)).isTrue();
    }
}
