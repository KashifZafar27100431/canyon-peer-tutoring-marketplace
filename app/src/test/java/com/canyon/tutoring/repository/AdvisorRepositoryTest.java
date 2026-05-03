package com.canyon.tutoring.repository;

import static com.google.common.truth.Truth.assertThat;

import org.junit.Test;

public class AdvisorRepositoryTest {

    @Test
    public void isValidAdvisorEmail_lumsDomain_returnsTrue() {
        assertThat(AdvisorRepository.isValidAdvisorEmail("professor@lums.edu.pk")).isTrue();
    }

    @Test
    public void isValidAdvisorEmail_nonLumsDomain_returnsFalse() {
        assertThat(AdvisorRepository.isValidAdvisorEmail("professor@gmail.com")).isFalse();
    }

    @Test
    public void isValidAdvisorEmail_subdomainOrSuffixSpoof_returnsFalse() {
        assertThat(AdvisorRepository.isValidAdvisorEmail("professor@lums.edu.pk.fake")).isFalse();
    }
}
