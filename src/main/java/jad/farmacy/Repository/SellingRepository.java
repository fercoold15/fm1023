package jad.farmacy.Repository;

import jad.farmacy.Entity.Selling;
import jad.farmacy.Repository.Proyections.ITotalSellings;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public interface SellingRepository extends CrudRepository<Selling, Long> {
    List<Selling> findAllByUser_Store_Id(long storeID);

    @Query(value = "SELECT " +
            "    s.SELLING_ID AS sellingId, " +
            "    DATE_FORMAT(s.SELLING_DATE, '%Y-%m-%d %H:%i:%s') AS sellingDate, " +
            "    s.SELLING_TOTAL AS sellingTotal, " +
            "    COALESCE(s.XML, '') AS xml, " +
            "    COALESCE(u.fullName, '') AS userName, " +
            "    COALESCE(MAX(st.STORE_ID), u.STORE_ID) AS storeId, " +
            "    COALESCE(MAX(st.STORE_NAME), st_u.STORE_NAME, 'Sin tienda') AS storeName, " +
            "    COUNT(sd.SELLING_DETAIL_ID) AS itemsCount, " +
            "    COALESCE(SUM(sd.QUANTITY), 0) AS totalUnits, " +
            "    COALESCE(GROUP_CONCAT( " +
            "        CONCAT( " +
            "            sd.QUANTITY, 'x ', p.PRODUCT_NAME, " +
            "            ' (', " +
            "            CASE " +
            "                WHEN sd.SELLING_UNIT = 'box' THEN 'Caja' " +
            "                WHEN sd.SELLING_UNIT = 'blister' THEN 'Blister/Indiv.' " +
            "                WHEN sd.SELLING_UNIT = 'pill' THEN 'Pastilla' " +
            "                ELSE COALESCE(sd.SELLING_UNIT, 'Unidad') " +
            "            END, " +
            "            ')' " +
            "        ) SEPARATOR ', ' " +
            "    ), '') AS productsSummary " +
            "FROM SELLINGS s " +
            "LEFT JOIN USERS u ON u.id = s.USER_ID " +
            "LEFT JOIN STORES st_u ON st_u.STORE_ID = u.STORE_ID " +
            "LEFT JOIN SELLING_DETAILS sd ON sd.SELLING_ID = s.SELLING_ID " +
            "LEFT JOIN PRODUCTS p ON p.PRODUCT_ID = sd.PRODUCT_ID " +
            "LEFT JOIN STORES st ON st.STORE_ID = p.STORE_ID " +
            "WHERE s.SELLING_DATE BETWEEN :startOfDay AND :endOfDay " +
            "  AND (:storeId = 0 OR COALESCE(p.STORE_ID, u.STORE_ID) = :storeId) " +
            "GROUP BY s.SELLING_ID, s.SELLING_DATE, s.SELLING_TOTAL, s.XML, u.fullName, u.STORE_ID, st_u.STORE_NAME " +
            "ORDER BY s.SELLING_DATE DESC", nativeQuery = true)
    List<Map<String, Object>> getSalesReportByDateRange(
            @Param("startOfDay") String startOfDay,
            @Param("endOfDay") String endOfDay,
            @Param("storeId") long storeId
    );

    @Query(value ="SELECT SUM(TOTAL) AS totalSellings\n" +
            "FROM SELLING_DETAILS\n" +
            "JOIN SELLINGS S ON S.SELLING_ID = SELLING_DETAILS.SELLING_ID\n" +
            "JOIN PRODUCTS P ON P.PRODUCT_ID = SELLING_DETAILS.PRODUCT_ID\n" +
            "JOIN STORES S2 ON S2.STORE_ID = P.STORE_ID\n" +
            "WHERE S.SELLING_DATE BETWEEN :startOfDay AND :endOfDay\n" +
            "AND S2.STORE_ID = :store\n",nativeQuery = true)
    ITotalSellings totalSellings(@Param("startOfDay") String startOfDay,@Param("endOfDay") String endOfDay, @Param("store") long storeID);


    @Query(value ="SELECT *\n" +
            "FROM SELLINGS\n" +
            "WHERE SELLING_DATE BETWEEN :startOfDay AND :endOfDay\n"
           ,nativeQuery = true)
    List<Selling> getSellings(@Param("startOfDay") String startOfDay,@Param("endOfDay") String endOfDay);


    @Query(value ="SELECT SUM(TOTAL) AS totalSellings\n" +
            "FROM SELLING_DETAILS\n" +
            "JOIN SELLINGS S ON S.SELLING_ID = SELLING_DETAILS.SELLING_ID\n" +
            "JOIN PRODUCTS P ON P.PRODUCT_ID = SELLING_DETAILS.PRODUCT_ID\n" +
            "JOIN STORES S2 ON S2.STORE_ID = P.STORE_ID\n" +
            "WHERE S.SELLING_DATE BETWEEN :startOfDay AND :endOfDay\n" +
            "AND S2.STORE_ID = :store\n",nativeQuery = true)
    List<Selling> getSellingsByStore(@Param("startOfDay") String startOfDay,@Param("endOfDay") String endOfDay, @Param("store") long storeID);
}
