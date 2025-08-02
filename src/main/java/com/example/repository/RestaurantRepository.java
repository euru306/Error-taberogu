package com.example.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query; // ★忘れずにインポート★

import com.example.entity.Restaurant;

public interface RestaurantRepository extends JpaRepository<Restaurant, Integer> {

    public Page<Restaurant> findByNameLike(String keyword, Pageable pageable);

    // name または address で検索し、作成日時でソート
    public Page<Restaurant> findByNameLikeOrAddressLikeOrderByCreatedAtDesc(String nameKeyword, String addressKeyword, Pageable pageable);

    // ★追加・修正: name または address で検索し、price_rangeを数値として昇順ソート★
    // MySQLを想定したJPQL
    @Query("SELECT r FROM Restaurant r WHERE r.name LIKE :nameKeyword OR r.address LIKE :addressKeyword ORDER BY CAST(SUBSTRING_INDEX(r.priceRange, '円', 1) AS int) ASC")
    public Page<Restaurant> findByNameLikeOrAddressLikeOrderByPriceRangeNumericAsc(String nameKeyword, String addressKeyword, Pageable pageable);

    // ★追加・修正: name または address で検索し、price_rangeを数値として降順ソート★
    @Query("SELECT r FROM Restaurant r WHERE r.name LIKE :nameKeyword OR r.address LIKE :addressKeyword ORDER BY CAST(SUBSTRING_INDEX(r.priceRange, '円', 1) AS int) DESC")
    public Page<Restaurant> findByNameLikeOrAddressLikeOrderByPriceRangeNumericDesc(String nameKeyword, String addressKeyword, Pageable pageable);


    public Page<Restaurant> findByAddressLikeOrderByCreatedAtDesc(String area, Pageable pageable);

    // ★追加・修正: address で検索し、price_rangeを数値として昇順ソート★
    @Query("SELECT r FROM Restaurant r WHERE r.address LIKE :area ORDER BY CAST(SUBSTRING_INDEX(r.priceRange, '円', 1) AS int) ASC")
    public Page<Restaurant> findByAddressLikeOrderByPriceRangeNumericAsc(String area, Pageable pageable);

    // ★追加・修正: address で検索し、price_rangeを数値として降順ソート★
    @Query("SELECT r FROM Restaurant r WHERE r.address LIKE :area ORDER BY CAST(SUBSTRING_INDEX(r.priceRange, '円', 1) AS int) DESC")
    public Page<Restaurant> findByAddressLikeOrderByPriceRangeNumericDesc(String area, Pageable pageable);


    // ★追加: price_rangeを数値として指定価格以下のレストランを検索し、作成日時でソート★
    @Query("SELECT r FROM Restaurant r WHERE CAST(SUBSTRING_INDEX(r.priceRange, '円', 1) AS int) <= :maxPrice ORDER BY r.createdAt DESC")
    public Page<Restaurant> findByPriceRangeNumericLessThanEqualOrderByCreatedAtDesc(int maxPrice, Pageable pageable);

    // ★追加: price_rangeを数値として指定価格以下のレストランを検索し、価格で昇順ソート★
    @Query("SELECT r FROM Restaurant r WHERE CAST(SUBSTRING_INDEX(r.priceRange, '円', 1) AS int) <= :maxPrice ORDER BY CAST(SUBSTRING_INDEX(r.priceRange, '円', 1) AS int) ASC")
    public Page<Restaurant> findByPriceRangeNumericLessThanEqualOrderByPriceRangeNumericAsc(int maxPrice, Pageable pageable);


    public Page<Restaurant> findAllByOrderByCreatedAtDesc(Pageable pageable);

    // ★追加・修正: 全件をprice_rangeを数値として昇順ソート★
    @Query("SELECT r FROM Restaurant r ORDER BY CAST(SUBSTRING_INDEX(r.priceRange, '円', 1) AS int) ASC")
    public Page<Restaurant> findAllByOrderByPriceRangeNumericAsc(Pageable pageable);

    // ★追加・修正: 全件をprice_rangeを数値として降順ソート★
    @Query("SELECT r FROM Restaurant r ORDER BY CAST(SUBSTRING_INDEX(r.priceRange, '円', 1) AS int) DESC")
    public Page<Restaurant> findAllByOrderByPriceRangeNumericDesc(Pageable pageable);


    public List<Restaurant> findTop10ByOrderByCreatedAtDesc();

    // ★（オプション）price_rangeの文字列で単純にLike検索したい場合★
    public Page<Restaurant> findByPriceRangeLike(String priceRangeKeyword, Pageable pageable);

    Page<Restaurant> findByNameContaining(String keyword, Pageable pageable);

}