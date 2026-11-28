package jad.farmacy.Repository;

import jad.farmacy.Entity.Product;

import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface ProductRepository extends CrudRepository<Product, Long> {
    @Modifying
    @Transactional
    @Query(value = "INSERT INTO PRODUCTS (" +
            "    BUY_PRICE, COMERCIAL_NAME, DESCRIPTION, EXPIRATION_DATE, LOTE, " +
            "    PRESENTATION, PRODUCT_NAME, QR_CODE, QUANTITY, SELL_PRICE, " +
            "    STORE_ID, BILLS_PER_BLISTER, BLISTERS_PER_BOX, BRAND, " +
            "    PRICE_PER_BLISTER, PRICE_PER_PILL, IS_PILL_TYPE, " +
            "    SELL_BY_BLISTER, SELL_BY_BOX, SELL_BY_PILL, TYPE, " +
            "    SUPPLIER_ID, SHELF, WHOLESALE_PRICE, STATUS, IVA_EXCLUSION" +
            ") " +
            "SELECT " +
            "    p.BUY_PRICE, p.COMERCIAL_NAME, p.DESCRIPTION, NULL, NULL, " +
            "    p.PRESENTATION, p.PRODUCT_NAME, p.QR_CODE, 0, p.SELL_PRICE, " +
            "    s.STORE_ID, p.BILLS_PER_BLISTER, p.BLISTERS_PER_BOX, p.BRAND, " +
            "    p.PRICE_PER_BLISTER, p.PRICE_PER_PILL, p.IS_PILL_TYPE, " +
            "    p.SELL_BY_BLISTER, p.SELL_BY_BOX, p.SELL_BY_PILL, p.TYPE, " +
            "    p.SUPPLIER_ID, NULL, p.WHOLESALE_PRICE, p.STATUS, p.IVA_EXCLUSION " +
            "FROM PRODUCTS p " +
            "INNER JOIN STORES s ON s.STORE_ID <> 9 " +
            "WHERE p.PRODUCT_ID = :sourceProductId " +
            "  AND p.STORE_ID = 9 " +
            "  AND p.QR_CODE IS NOT NULL " +
            "  AND p.QR_CODE <> '' " +
            "  AND NOT EXISTS (" +
            "      SELECT 1 FROM PRODUCTS p2 " +
            "      WHERE p2.STORE_ID = s.STORE_ID " +
            "        AND p2.QR_CODE = p.QR_CODE" +
            "  )", nativeQuery = true)
    int replicateNewProductFromStore9(@Param("sourceProductId") Long sourceProductId);

    @Modifying
    @Transactional
    @Query(value = "UPDATE PRODUCTS dest " +
            "INNER JOIN PRODUCTS src ON src.QR_CODE = dest.QR_CODE " +
            "SET dest.PRODUCT_NAME = src.PRODUCT_NAME, " +
            "    dest.COMERCIAL_NAME = src.COMERCIAL_NAME, " +
            "    dest.DESCRIPTION = src.DESCRIPTION, " +
            "    dest.PRESENTATION = src.PRESENTATION, " +
            "    dest.BRAND = src.BRAND, " +
            "    dest.TYPE = src.TYPE, " +
            "    dest.SUPPLIER_ID = src.SUPPLIER_ID, " +
            "    dest.SELL_PRICE = src.SELL_PRICE, " +
            "    dest.BUY_PRICE = src.BUY_PRICE, " +
            "    dest.WHOLESALE_PRICE = src.WHOLESALE_PRICE, " +
            "    dest.PRICE_PER_BLISTER = src.PRICE_PER_BLISTER, " +
            "    dest.PRICE_PER_PILL = src.PRICE_PER_PILL, " +
            "    dest.BLISTERS_PER_BOX = src.BLISTERS_PER_BOX, " +
            "    dest.BILLS_PER_BLISTER = src.BILLS_PER_BLISTER, " +
            "    dest.SELL_BY_BOX = src.SELL_BY_BOX, " +
            "    dest.SELL_BY_BLISTER = src.SELL_BY_BLISTER, " +
            "    dest.SELL_BY_PILL = src.SELL_BY_PILL, " +
            "    dest.IS_PILL_TYPE = src.IS_PILL_TYPE, " +
            "    dest.IVA_EXCLUSION = src.IVA_EXCLUSION " +
            "WHERE src.PRODUCT_ID = :sourceProductId " +
            "  AND src.STORE_ID = 9 " +
            "  AND dest.PRODUCT_ID <> src.PRODUCT_ID " +
            "  AND src.QR_CODE IS NOT NULL " +
            "  AND src.QR_CODE <> ''", nativeQuery = true)
    int syncProductFromStore9(@Param("sourceProductId") Long sourceProductId);
    @Query(value = "SELECT * FROM PRODUCTS WHERE QR_CODE = :CODE AND STATUS = TRUE",nativeQuery = true)
    List<Product> findByBarcode(@Param("CODE") String code);

    @Query(value = "SELECT * FROM PRODUCTS WHERE STORE_ID = :id",nativeQuery = true)
    List<Product> findByBarcode(@Param("id") long id);
    @Query(value = "SELECT * FROM PRODUCTS LEFT JOIN STORES S on S.STORE_ID = PRODUCTS.STORE_ID LEFT JOIN SUPPLIERS S2 on S2.SUPPLIER_ID = PRODUCTS.SUPPLIER_ID WHERE S.STORE_ID=:STOREID",nativeQuery = true)
    List<Map<String,Object>> findAllByStore(@Param("STOREID") long storeID);

    @Query(value = "SELECT * FROM PRODUCTS LEFT JOIN STORES S on S.STORE_ID = PRODUCTS.STORE_ID LEFT JOIN SUPPLIERS S2 on S2.SUPPLIER_ID = PRODUCTS.SUPPLIER_ID WHERE STATUS=true",nativeQuery = true)
    List<Map<String,Object>> findAllProducts();

    @Query(value = "SELECT * FROM PRODUCTS LEFT JOIN STORES S on S.STORE_ID = PRODUCTS.STORE_ID LEFT JOIN SUPPLIERS S2 on S2.SUPPLIER_ID = PRODUCTS.SUPPLIER_ID WHERE QUANTITY <=200",nativeQuery = true)
    List<Map<String,Object>> findLowStock();

    @Query("SELECT p FROM Product p WHERE p.expirationDate BETWEEN :today AND :twoMonthsLater")
    List<Product> findProductsExpiringInNextTwoMonths(@Param("today") LocalDate today, @Param("twoMonthsLater") LocalDate twoMonthsLater);

}
