package com.example.retroonsenmemo.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.example.retroonsenmemo.model.OnsenMemo;
import com.example.retroonsenmemo.repository.OnsenRepository;

@Service
public class OnsenService {

    private final OnsenRepository repository;

    public OnsenService(OnsenRepository repository) {
        this.repository = repository;
    }

    /**
     * 現在地から半径50km以内の温泉を検索
     */
    public List<OnsenMemo> findNearby(double lat, double lon) {
        double delta = 0.5; // 約50kmの緯度経度範囲（ざっくり）

        // 緯度経度でざっくり絞り込み（DB側で処理）
        List<OnsenMemo> candidates = repository.findByLatitudeBetweenAndLongitudeBetween(
            lat - delta, lat + delta,
            lon - delta, lon + delta
        );

        // Java側で厳密な距離計算（haversine）をして50km以内に絞る
        return candidates.stream()
            .filter(o -> {
                if (o.getLatitude() == null || o.getLongitude() == null) return false;
                double distance = haversine(lat, lon, o.getLatitude(), o.getLongitude());
                return distance <= 50.0;
            })
            .collect(Collectors.toList());
    }

    /**
     * 2地点間の球面距離を計算（km単位）
     */
    private double haversine(double lat1, double lon1, double lat2, double lon2) {
        double R = 6371; // 地球の半径(km)
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                 + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                 * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return R * c;
    }
}