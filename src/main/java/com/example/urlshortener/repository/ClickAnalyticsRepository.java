package com.example.urlshortener.repository;

import com.example.urlshortener.entity.ClickAnalytics;
import com.example.urlshortener.entity.UrlMapping;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ClickAnalyticsRepository extends JpaRepository<ClickAnalytics, Long> {
	long countByUrlMapping(UrlMapping urlMapping);
	List<ClickAnalytics> findByUrlMapping(UrlMapping urlMapping);
}