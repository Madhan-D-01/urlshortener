package com.example.urlshortener.repository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

@DataJpaTest
public class UrlRepositoryTest {

    @Autowired
    private UrlMappingRepository repository;

}
