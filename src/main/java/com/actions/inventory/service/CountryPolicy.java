package com.actions.inventory.service;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class CountryPolicy {

     private static final String COUNTRY_CODE_HEADER = "X-Country-Code";

     private final Set<String> restrictedCountries;

     public CountryPolicy(@Value("${app.restricted-countries}") String restrictedCountriesConfig) {
          this.restrictedCountries = parseRestrictedCountries(restrictedCountriesConfig);
     }

     public void validate(HttpServletRequest request) {
          String countryCode = getCountryCode(request);

          if (countryCode.isBlank()) {
            throw new IllegalArgumentException(
                    "Country could not be verified. Provide a trusted country signal.");
          }

          if (restrictedCountries.contains(countryCode)) {
            throw new IllegalArgumentException(
                    "Registration is unavailable from this country.");
          }
     }

     private String getCountryCode(HttpServletRequest request) {
         return Optional.ofNullable(request.getHeader(COUNTRY_CODE_HEADER))
                 .map(String::trim)
                 .map(country -> country.toUpperCase(Locale.ROOT))
                 .orElse("");
     }

     private Set<String> parseRestrictedCountries(String countries) {
         return Arrays.stream(countries.split(","))
                 .map(String::trim)
                 .filter(country -> !country.isBlank())
                 .map(country -> country.toUpperCase(Locale.ROOT))
                 .collect(Collectors.toUnmodifiableSet());
     }


}