package com.example.retroonsenmemo.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.retroonsenmemo.model.OnsenMemo;

@Repository
public interface OnsenRepository extends JpaRepository<OnsenMemo, Long> {

    Optional<OnsenMemo> findByName(String name); // 重複チェック用

    @Query("SELECT o FROM OnsenMemo o WHERE " +
           "LOWER(o.name) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(o.location) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(o.mountain) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<OnsenMemo> findByKeyword(@Param("keyword") String keyword); // 検索用
    
    
    //現在位置からの検索
    List<OnsenMemo> findByLatitudeBetweenAndLongitudeBetween(
    	    double minLat, double maxLat,
    	    double minLon, double maxLon
    	);
    
}